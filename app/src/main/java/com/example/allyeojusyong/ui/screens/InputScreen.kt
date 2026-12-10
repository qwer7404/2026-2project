package com.example.allyeojusyong.ui.screens

import android.content.ClipboardManager
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.allyeojusyong.network.ImageUtil
import com.example.allyeojusyong.ui.state.AppStore
import com.example.allyeojusyong.ui.state.Attachment
import com.example.allyeojusyong.ui.theme.AppColors
import java.io.File

@Composable
fun InputScreen(onBack: () -> Unit, onExtract: () -> Unit, onManual: () -> Unit) {
    val context = LocalContext.current
    val files = AppStore.attachments
    val hasFiles = files.isNotEmpty()
    var menuOpen by remember { mutableStateOf(false) }

    fun add(uri: Uri, mime: String? = null) {
        ImageUtil.loadAttachment(context, uri, mime)
            .onSuccess {
                if (!AppStore.addAttachment(it)) {
                    Toast.makeText(context, "최대 ${AppStore.MAX_ATTACHMENTS}개까지 올릴 수 있어요.", Toast.LENGTH_SHORT).show()
                }
            }
            .onFailure { Toast.makeText(context, it.message, Toast.LENGTH_SHORT).show() }
    }

    // 사진 보관함 (Android 사진 선택기라 권한 필요 없음, 한 번에 여러 장)
    val pickPhotos = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(AppStore.MAX_ATTACHMENTS)
    ) { uris -> uris.forEach { add(it) } }

    // 사진 찍기: 카메라 앱이 우리 앱 캐시 폴더의 파일에 저장한다 (CAMERA 권한 불필요)
    val cameraUri = remember {
        val file = File(context.cacheDir, "camera/notice.jpg").apply { parentFile?.mkdirs() }
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
    val takePhoto = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) add(cameraUri, "image/jpeg")
    }

    // 파일 선택 (PDF)
    val pickPdf = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) add(uri, ImageUtil.PDF)
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        ScreenTopBar("마감 추가", onBack)

        Column(
            Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ── 입력 상자: 첨부 썸네일 → 코멘트(글) → + 버튼 ──
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(1.dp, AppColors.CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp)) {
                    if (hasFiles) {
                        Row(
                            Modifier.horizontalScroll(rememberScrollState()).padding(top = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            files.forEach { f -> AttachmentThumb(f, onRemove = { files.remove(f) }) }
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    BasicTextField(
                        value = AppStore.inputText,
                        onValueChange = { AppStore.inputText = it },
                        textStyle = TextStyle(fontSize = 16.sp, color = AppColors.Ink),
                        cursorBrush = SolidColor(AppColors.Ink),
                        modifier = Modifier.fillMaxWidth().heightIn(min = if (hasFiles) 48.dp else 160.dp),
                        decorationBox = { inner ->
                            if (AppStore.inputText.isEmpty()) {
                                Text(
                                    if (hasFiles) "코멘트를 남겨 주세요 (선택)\n예: 2번 과제 마감만 등록해 줘"
                                    else "공지나 메시지를 붙여넣거나,\n+ 로 사진·PDF를 올려 주세요",
                                    fontSize = 16.sp, color = AppColors.SubText
                                )
                            }
                            inner()
                        }
                    )

                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box {
                            IconButton(onClick = { menuOpen = true }) {
                                Icon(Icons.Default.Add, contentDescription = "사진·파일 올리기", tint = AppColors.Ink)
                            }
                            DropdownMenu(
                                expanded = menuOpen,
                                onDismissRequest = { menuOpen = false },
                                shape = RoundedCornerShape(16.dp),
                                containerColor = Color.White
                            ) {
                                AttachMenuItem("사진 보관함", "🖼") {
                                    menuOpen = false
                                    pickPhotos.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }
                                HorizontalDivider(color = AppColors.CardBorder)
                                AttachMenuItem("사진 찍기", "📷") {
                                    menuOpen = false
                                    takePhoto.launch(cameraUri)
                                }
                                HorizontalDivider(color = AppColors.CardBorder)
                                AttachMenuItem("파일 선택 (PDF)", "📁") {
                                    menuOpen = false
                                    pickPdf.launch(arrayOf(ImageUtil.PDF))
                                }
                            }
                        }
                        if (hasFiles) {
                            Text(
                                "${files.size}/${AppStore.MAX_ATTACHMENTS}",
                                fontSize = 12.sp, color = AppColors.SubText
                            )
                        }
                    }
                }
            }

            OutlineButton(
                "붙여넣기",
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val text = cm.primaryClip
                        ?.takeIf { it.itemCount > 0 }
                        ?.getItemAt(0)?.coerceToText(context)?.toString()
                    if (!text.isNullOrBlank()) AppStore.inputText = text
                },
                modifier = Modifier.fillMaxWidth()
            )

            val canExtract = AppStore.inputText.isNotBlank() || hasFiles
            InkButton(
                "AI로 마감일 추출하기",
                onClick = {
                    // 공유로 들어온 경우는 출처 '공유'를 유지
                    if (AppStore.source != "공유") AppStore.source = if (hasFiles) "첨부" else "붙여넣기"
                    onExtract()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = canExtract
            )
            if (!canExtract) {
                Text(
                    "내용을 붙여넣거나 사진·PDF를 올리면 버튼이 활성화돼요.",
                    fontSize = 12.sp, color = AppColors.SubText,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                )
            }
            TextButton(onClick = onManual, modifier = Modifier.fillMaxWidth()) {
                Text("AI 없이 직접 입력하기", color = AppColors.Ink, fontSize = 14.sp)
            }
            Text(
                "다른 앱에서 글·사진·PDF를 '공유하기 → 알려주숑'으로도 보낼 수 있어요.",
                fontSize = 12.sp, color = AppColors.SubText,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** 첨부 썸네일: 사진은 미리보기, PDF는 이름 카드. 오른쪽 위 ✕로 빼기 */
@Composable
private fun AttachmentThumb(file: Attachment, onRemove: () -> Unit) {
    Box(Modifier.size(96.dp)) {
        val shape = RoundedCornerShape(16.dp)
        Box(
            Modifier
                .padding(top = 6.dp, end = 6.dp)
                .fillMaxSize()
                .clip(shape)
                .background(AppColors.Background),
            contentAlignment = Alignment.Center
        ) {
            if (file.isPdf) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(6.dp)) {
                    Text("PDF", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.Danger)
                    Text(
                        file.name, fontSize = 10.sp, color = AppColors.SubText,
                        maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center
                    )
                }
            } else {
                val bitmap = remember(file) { BitmapFactory.decodeByteArray(file.bytes, 0, file.bytes.size)?.asImageBitmap() }
                if (bitmap != null) {
                    Image(bitmap, contentDescription = file.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                }
            }
        }
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .size(24.dp)
                .clip(CircleShape)
                .background(Color.Black)
                .clickable(onClick = onRemove),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Close, contentDescription = "${file.name} 빼기", tint = Color.White, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun AttachMenuItem(label: String, icon: String, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(label, fontSize = 16.sp, color = AppColors.Ink) },
        trailingIcon = { Text(icon, fontSize = 20.sp) },
        onClick = onClick,
        modifier = Modifier.widthIn(min = 220.dp)
    )
}
