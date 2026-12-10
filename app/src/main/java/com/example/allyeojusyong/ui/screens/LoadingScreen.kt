package com.example.allyeojusyong.ui.screens

import android.util.Base64
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.allyeojusyong.network.AttachmentDto
import com.example.allyeojusyong.network.ExtractRequest
import com.example.allyeojusyong.network.Network
import com.example.allyeojusyong.ui.state.AppStore
import com.example.allyeojusyong.ui.state.Draft
import com.example.allyeojusyong.ui.theme.AppColors
import java.io.IOException
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.coroutines.cancellation.CancellationException

@Composable
fun LoadingScreen(onSuccess: (multiple: Boolean) -> Unit, onCancel: () -> Unit) {
    var attempt by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(attempt) {
        error = null
        val text = AppStore.inputText
        val files = AppStore.attachments.toList()
        try {
            val r = Network.api.extract(
                ExtractRequest(
                    text = text,
                    today = LocalDate.now(ZoneId.of("Asia/Seoul")).toString(),
                    attachments = files.map { AttachmentDto(it.mimeType, Base64.encodeToString(it.bytes, Base64.NO_WRAP)) }
                )
            )
            // 첨부만 보낸 경우 원문 자리에 표시 (첨부 파일 자체는 기기에 저장하지 않음)
            val original = if (files.isNotEmpty()) "[${files.joinToString { it.name }}] $text".trim() else text
            val drafts = r.deadlines.orEmpty().map { item ->
                Draft(
                    originalText = original,
                    title = item.title.orEmpty(),
                    date = item.dueDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
                    time = item.dueTime?.let { runCatching { LocalTime.parse(it) }.getOrNull() },
                    summary = item.summary.orEmpty(),
                    source = AppStore.source
                )
            }.ifEmpty { listOf(Draft(original, "", null, null, "", AppStore.source)) }

            // 1개면 기존 결과 화면(dueDate가 null이면 "마감일을 찾지 못했어요" EX-02), 여러 개면 체크 목록 화면
            AppStore.candidates = drafts
            AppStore.draft = drafts.first()
            onSuccess(drafts.size > 1)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            error = "인터넷 연결을 확인해 주세요."            // EX-03
        } catch (e: Exception) {
            error = "AI 서버에 문제가 있어요.\n잠시 후 다시 시도해 주세요."
        }
    }

    Column(
        Modifier.fillMaxSize().background(AppColors.Background).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val msg = error
        if (msg == null) {
            CircularProgressIndicator(color = AppColors.Ink, trackColor = AppColors.RingTrack)
            Spacer(Modifier.height(20.dp))
            Text("마감일을 찾고 있어요...", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink)
            Spacer(Modifier.height(6.dp))
            Text("보통 3~5초 정도 걸려요.", fontSize = 13.sp, color = AppColors.SubText)
            Spacer(Modifier.height(24.dp))
            OutlineButton("취소", onClick = onCancel, modifier = Modifier.width(120.dp))
        } else {
            Text("⚠", fontSize = 40.sp, color = AppColors.Danger)
            Spacer(Modifier.height(12.dp))
            Text(
                msg, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                color = AppColors.Ink, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlineButton(
                    "직접 입력",
                    onClick = {
                        // AI 없이 간단한 규칙으로 날짜만 추측해서 결과 화면으로
                        AppStore.draft = AppStore.fakeExtract(AppStore.inputText)
                        onSuccess(false)
                    },
                    modifier = Modifier.width(120.dp)
                )
                InkButton("다시 시도", onClick = { attempt++ }, modifier = Modifier.width(120.dp))
            }
        }
    }
}
