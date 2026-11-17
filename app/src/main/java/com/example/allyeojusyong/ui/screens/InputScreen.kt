package com.example.allyeojusyong.ui.screens

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.allyeojusyong.ui.state.AppStore
import com.example.allyeojusyong.ui.theme.AppColors

@Composable
fun InputScreen(onBack: () -> Unit, onExtract: () -> Unit, onManual: () -> Unit) {
    val context = LocalContext.current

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
            FieldLabel("공지·메시지 붙여넣기")
            OutlinedTextField(
                value = AppStore.inputText,
                onValueChange = { AppStore.inputText = it },
                modifier = Modifier.fillMaxWidth().height(220.dp),
                placeholder = { Text("공지나 메시지를 붙여넣어 주세요", color = AppColors.SubText) },
                shape = RoundedCornerShape(14.dp),
                colors = appFieldColors()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlineButton("이미지 첨부 (준비 중)", onClick = {}, modifier = Modifier.weight(1f), enabled = false)
                OutlineButton(
                    "붙여넣기",
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val text = cm.primaryClip
                            ?.takeIf { it.itemCount > 0 }
                            ?.getItemAt(0)?.coerceToText(context)?.toString()
                        if (!text.isNullOrBlank()) AppStore.inputText = text
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            InkButton(
                "AI로 마감일 추출하기",
                onClick = {
                    AppStore.source = "붙여넣기"
                    onExtract()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = AppStore.inputText.isNotBlank()
            )
            if (AppStore.inputText.isBlank()) {
                Text(
                    "내용을 입력하거나 붙여넣으면 버튼이 활성화돼요.",
                    fontSize = 12.sp, color = AppColors.SubText,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                )
            }
            TextButton(onClick = onManual, modifier = Modifier.fillMaxWidth()) {
                Text("AI 없이 직접 입력하기", color = AppColors.Ink, fontSize = 14.sp)
            }
            Text(
                "다른 앱에서 '공유하기 → 알려주숑'으로도 보낼 수 있어요.",
                fontSize = 12.sp, color = AppColors.SubText,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
            )
        }
    }
}