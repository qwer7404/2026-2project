package com.example.allyeojusyong.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.allyeojusyong.ui.state.AppStore
import com.example.allyeojusyong.ui.theme.AppColors

@Composable
fun DetailScreen(id: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val item = AppStore.get(id)

    if (item == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }

    var showOriginal by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("마감을 삭제할까요?") },
            text = { Text("삭제한 마감은 되돌릴 수 없어요.") },
            confirmButton = {
                TextButton(onClick = {
                    showDelete = false
                    AppStore.remove(id)
                    onBack()
                }) { Text("삭제", color = AppColors.Danger) }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) { Text("취소", color = AppColors.Ink) }
            }
        )
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        ScreenTopBar(
            title = "마감 상세",
            onBack = onBack,
            trailing = {
                IconButton(onClick = { showDelete = true }) {
                    Icon(Icons.Default.Delete, contentDescription = "삭제", tint = AppColors.Ink)
                }
            }
        )

        Column(
            Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = item.title,
                onValueChange = { v -> AppStore.update(id) { old -> old.copy(title = v) } },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink),
                shape = RoundedCornerShape(12.dp),
                colors = appFieldColors()
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DDayChip(item.date, item.done)
                PickerField(
                    text = dateKo(item.date),
                    isPlaceholder = false,
                    onClick = {
                        showDatePicker(context, item.date) { d -> AppStore.update(id) { old -> old.copy(date = d) } }
                    },
                    modifier = Modifier.weight(1f)
                )
                PickerField(
                    text = timeKo(item.time),
                    isPlaceholder = false,
                    onClick = {
                        showTimePicker(context, item.time) { t -> AppStore.update(id) { old -> old.copy(time = t) } }
                    }
                )
            }

            FieldLabel("AI 요약")
            AppCard {
                Text(
                    if (item.summary.isBlank()) "요약이 없어요." else item.summary,
                    fontSize = 14.sp,
                    color = if (item.summary.isBlank()) AppColors.SubText else AppColors.Ink
                )
            }

            if (item.originalText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AppColors.Card,
                    border = BorderStroke(1.dp, AppColors.CardBorder),
                    modifier = Modifier.fillMaxWidth().clickable { showOriginal = !showOriginal }
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(
                            if (showOriginal) "▾ 원문 접기" else "▸ 원문 보기",
                            fontSize = 14.sp, fontWeight = FontWeight.Medium, color = AppColors.Ink
                        )
                        if (showOriginal) {
                            Spacer(Modifier.height(8.dp))
                            Text(item.originalText, fontSize = 13.sp, color = AppColors.SubText)
                        }
                    }
                }
            }

            FieldLabel("메모")
            OutlinedTextField(
                value = item.memo,
                onValueChange = { v -> AppStore.update(id) { old -> old.copy(memo = v) } },
                modifier = Modifier.fillMaxWidth().heightIn(min = 80.dp),
                placeholder = { Text("메모를 입력하세요", color = AppColors.SubText) },
                shape = RoundedCornerShape(12.dp),
                colors = appFieldColors()
            )

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("마감 1일 전 알림", fontSize = 15.sp, color = AppColors.Ink)
                Switch(
                    checked = item.notify,
                    onCheckedChange = { v -> AppStore.update(id) { old -> old.copy(notify = v) } },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AppColors.Green
                    )
                )
            }

            InkButton(
                if (item.done) "완료 취소" else "완료로 표시",
                onClick = {
                    AppStore.update(id) { old -> old.copy(done = !old.done) }
                    onBack()
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}