package com.example.allyeojusyong.network

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import com.example.allyeojusyong.ui.state.Attachment
import java.io.ByteArrayOutputStream

/**
 * 공유·갤러리·카메라 사진을 AI로 보내기 좋은 JPEG로 바꾼다.
 * 긴 변을 1600px 이하로 줄여서 보통 200~500KB가 된다. (글자 읽기에는 충분, 서버 용량 제한 안쪽)
 */
object ImageUtil {
    private const val MAX_SIDE = 1600
    private const val MAX_PDF_BYTES = 3 * 1024 * 1024 // 서버 요청 크기 제한 안쪽

    /**
     * 공유·사진 선택·카메라·파일 선택으로 받은 uri를 첨부로 만든다.
     * 실패하면 사용자에게 보여 줄 오류 문구를 돌려준다.
     */
    fun loadAttachment(context: Context, uri: Uri, mimeHint: String? = null): Result<Attachment> {
        val mime = mimeHint ?: context.contentResolver.getType(uri) ?: "image/*"
        val name = runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
                if (it.moveToFirst()) it.getString(0) else null
            }
        }.getOrNull() ?: if (mime == PDF) "공지.pdf" else "사진.jpg"

        if (mime == PDF) {
            val bytes = runCatching { context.contentResolver.openInputStream(uri)?.use { it.readBytes() } }.getOrNull()
                ?: return Result.failure(Exception("파일을 열지 못했어요."))
            if (bytes.size > MAX_PDF_BYTES) return Result.failure(Exception("PDF는 3MB 이하만 올릴 수 있어요."))
            return Result.success(Attachment(bytes, PDF, name))
        }
        if (!mime.startsWith("image/")) return Result.failure(Exception("사진이나 PDF만 올릴 수 있어요."))
        val jpeg = loadCompressedJpeg(context, uri) ?: return Result.failure(Exception("사진을 불러오지 못했어요."))
        return Result.success(Attachment(jpeg, "image/jpeg", name))
    }

    const val PDF = "application/pdf"

    fun loadCompressedJpeg(context: Context, uri: Uri): ByteArray? = runCatching {
        val bitmap = if (Build.VERSION.SDK_INT >= 28) {
            // ImageDecoder는 카메라 사진의 회전(EXIF)도 알아서 바로 세워 준다
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
                val w = info.size.width
                val h = info.size.height
                val scale = minOf(1f, MAX_SIDE.toFloat() / maxOf(w, h))
                decoder.setTargetSize((w * scale).toInt(), (h * scale).toInt())
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_SIDE) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
                ?: return null
        }
        ByteArrayOutputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
            out.toByteArray()
        }
    }.getOrNull()
}
