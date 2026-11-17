package com.example.allyeojusyong.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.allyeojusyong.ui.home.SampleItem
import com.example.allyeojusyong.ui.state.AppStore
import com.example.allyeojusyong.ui.theme.AppColors
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters
import java.util.UUID

@Composable
fun ResultScreen(onSave: () -> Unit, onRetry: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val today = remember { LocalDate.now() }
    val draft = remember { AppStore.draft ?: AppStore.emptyDraft() }

    var title by remember { mutableStateOf(draft.title) }
    var date by remember { mutableStateOf(draft.date ?: AppStore.presetDate) }
    var time by remember { mutableStateOf(draft.time) }
    var summary by remember { mutableStateOf(draft.summary) }
    var showOriginal by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val aiMissedDate = draft.source != "직접" && draft.date == null && date == null

    Column(
        Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        ScreenTopBar("추출 결과 확인", onBack)

        Column(
            Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // EX-02: AI가 마감일을 못 찾은 경우
            if (aiMissedDate) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AppColors.Danger.copy(alpha = 0.10f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "⚠ 마감일을 찾지 못했어요.\n날짜를 직접 입력해 주세요.",
                        fontSize = 13.sp, color = AppColors.Danger,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            FieldLabel("제목")
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; error = null },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = appFieldColors()
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FieldLabel("마감 날짜")
                date?.let { DDayChip(it, false) }
            }
            PickerField(
                text = date?.let { dateKo(it) } ?: "날짜 선택",
                isPlaceholder = date == null,
                onClick = { showDatePicker(context, date ?: today) { date = it; error = null } },
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectChip("오늘 마감", selected = date == today, onClick = { date = today; error = null })
                SelectChip("내일 마감", selected = date == today.plusDays(1), onClick = { date = today.plusDays(1); error = null })
                val weekend = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY))
                SelectChip("이번 주말", selected = date == weekend, onClick = { date = weekend; error = null })
            }

            FieldLabel("마감 시간")
            PickerField(
                text = time?.let { timeKo(it) } ?: "시간 선택 (선택 안 하면 23:59)",
                isPlaceholder = time == null,
                onClick = { showTimePicker(context, time ?: LocalTime.of(23, 59)) { time = it } },
                modifier = Modifier.fillMaxWidth()
            )

            FieldLabel("AI 요약")
            OutlinedTextField(
                value = summary,
                onValueChange = { summary = it },
                modifier = Modifier.fillMaxWidth().heightIn(min = 90.dp),
                shape = RoundedCornerShape(12.dp),
                colors = appFieldColors()
            )

            if (draft.originalText.isNotBlank()) {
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
                            Text(draft.originalText, fontSize = 13.sp, color = AppColors.SubText)
                        }
                    }
                }
            }

            error?.let { Text(it, color = AppColors.Danger, fontSize = 13.sp) }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 4.dp)) {
                OutlineButton(
                    "다시 추출",
                    onClick = onRetry,
                    modifier = Modifier.weight(1f),
                    enabled = AppStore.inputText.isNotBlank()
                )
                InkButton(
                    "저장",
                    onClick = {
                        val d = date
                        if (title.isBlank()) {
                            error = "제목을 입력해 주세요."
                        } else if (d == null) {
                            error = "마감 날짜를 선택해 주세요."
                        } else {
                            AppStore.add(
                                SampleItem(
                                    id = UUID.randomUUID().toString(),
                                    title = title.trim(),
                                    date = d,
                                    time = time ?: LocalTime.of(23, 59),
                                    source = draft.source,
                                    summary = summary.trim(),
                                    originalText = draft.originalText
                                )
                            )
                            AppStore.clearDraft()
                            onSave()
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}