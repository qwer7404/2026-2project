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
import com.example.allyeojusyong.ui.DeadlineViewModel
import com.example.allyeojusyong.ui.theme.AppColors

@Composable
fun DetailScreen(id: String, viewModel: DeadlineViewModel, onBack: () -> Unit) {
    val context = LocalContext.current

    // DB의 전체 데이터 중 id가 일치하는 한 건을 찾음
    val deadlines by viewModel.allDeadlines.collectAsState()
    val item = deadlines.firstOrNull { it.id == id }

    if (item == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }

    val itemDate = viewModel.getLocalDate(item.dueAt)
    val itemTime = viewModel.getLocalTime(item.dueAt)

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
                    viewModel.delete(id)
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
                onValueChange = { v -> viewModel.updateDeadline(item.copy(title = v)) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink),
                shape = RoundedCornerShape(12.dp),
                colors = appFieldColors()
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DDayChip(itemDate, item.isDone)
                PickerField(
                    text = dateKo(itemDate),
                    isPlaceholder = false,
                    onClick = {
                        showDatePicker(context, itemDate) { d ->
                            val newDueAt = viewModel.toEpochMillis(d, itemTime)
                            viewModel.updateDeadline(item.copy(dueAt = newDueAt))
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                PickerField(
                    text = timeKo(itemTime),
                    isPlaceholder = false,
                    onClick = {
                        showTimePicker(context, itemTime) { t ->
                            val newDueAt = viewModel.toEpochMillis(itemDate, t)
                            viewModel.updateDeadline(item.copy(dueAt = newDueAt))
                        }
                    },
                    // 폭을 정하지 않으면 시간 칸이 줄 전체를 차지해 날짜 칸이 사라진다
                    modifier = Modifier.width(96.dp)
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
                onValueChange = { v -> viewModel.updateDeadline(item.copy(memo = v)) },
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
                Text("이 마감 알람 받기", fontSize = 15.sp, color = AppColors.Ink)
                Switch(
                    checked = item.notifyBefore > 0,
                    onCheckedChange = { v ->
                        viewModel.updateDeadline(item.copy(notifyBefore = if (v) 1 else 0))
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AppColors.Green
                    )
                )
            }

            InkButton(
                if (item.isDone) "완료 취소" else "완료로 표시",
                onClick = {
                    viewModel.setDone(id, !item.isDone)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}