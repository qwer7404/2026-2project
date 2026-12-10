package com.example.allyeojusyong.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.allyeojusyong.ui.DeadlineViewModel
import com.example.allyeojusyong.ui.state.AppStore
import com.example.allyeojusyong.ui.state.Draft
import com.example.allyeojusyong.ui.theme.AppColors
import java.time.LocalDate
import java.time.LocalTime

/** AI가 찾은 마감 후보 1줄 */
private data class Candidate(val draft: Draft, val checked: Boolean)

/**
 * AI가 마감을 여러 개 찾았을 때: 체크한 것들을 각각 따로 저장한다.
 * 제목은 눌러서 바로 고치고(이름 바꾸기처럼), 날짜·시간은 눌러서 고른다.
 */
@Composable
fun MultiResultScreen(viewModel: DeadlineViewModel, onSave: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val rows = remember {
        // 날짜가 있는 마감은 처음부터 체크
        AppStore.candidates.map { Candidate(it, checked = it.date != null) }.toMutableStateList()
    }
    val selected = rows.filter { it.checked }
    val canSave = selected.isNotEmpty() && selected.all { it.draft.title.isNotBlank() && it.draft.date != null }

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
            Text(
                "마감이 ${rows.size}개 보여요. 등록할 마감을 체크하세요",
                fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink
            )
            Text("제목·날짜·시간 글씨를 누르면 바로 고칠 수 있어요.", fontSize = 13.sp, color = AppColors.SubText)

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = AppColors.Card,
                border = BorderStroke(1.dp, AppColors.CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    rows.forEachIndexed { i, row ->
                        if (i > 0) HorizontalDivider(color = AppColors.CardBorder)
                        CandidateRow(
                            row = row,
                            onChange = { rows[i] = it },
                            onPickDate = {
                                showDatePicker(context, row.draft.date ?: LocalDate.now()) { d ->
                                    rows[i] = rows[i].copy(draft = rows[i].draft.copy(date = d), checked = true)
                                }
                            },
                            onPickTime = {
                                showTimePicker(context, row.draft.time ?: LocalTime.of(23, 59)) { t ->
                                    rows[i] = rows[i].copy(draft = rows[i].draft.copy(time = t))
                                }
                            }
                        )
                    }
                }
            }

            if (selected.any { it.draft.title.isBlank() }) {
                Text("체크한 마감의 제목을 입력해 주세요.", color = AppColors.Danger, fontSize = 13.sp)
            }

            InkButton(
                if (selected.isEmpty()) "등록할 마감을 체크하세요" else "선택한 ${selected.size}개 등록",
                onClick = {
                    selected.forEach { c ->
                        val d = c.draft
                        viewModel.saveDeadline(
                            title = d.title.trim(),
                            date = d.date!!,
                            time = d.time,
                            summary = d.summary.trim(),
                            originalText = d.originalText,
                            source = d.source
                        )
                    }
                    AppStore.clearDraft()
                    onSave()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = canSave
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun CandidateRow(
    row: Candidate,
    onChange: (Candidate) -> Unit,
    onPickDate: () -> Unit,
    onPickTime: () -> Unit
) {
    val d = row.draft
    var editing by remember { mutableStateOf(false) }

    Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.Top) {
        Checkbox(
            checked = row.checked,
            onCheckedChange = { onChange(row.copy(checked = it)) },
            enabled = d.date != null, // 날짜가 없으면 먼저 날짜를 골라야 체크 가능
            colors = CheckboxDefaults.colors(checkedColor = AppColors.Ink)
        )
        Column(Modifier.weight(1f).padding(top = 10.dp, end = 4.dp)) {
            // 제목: 평소엔 글씨처럼 보이고, 누르면 그 자리에서 수정 (밑줄로 수정 중 표시)
            BasicTextField(
                value = d.title,
                onValueChange = { onChange(row.copy(draft = d.copy(title = it))) },
                textStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = AppColors.Ink),
                cursorBrush = SolidColor(AppColors.Ink),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().onFocusChanged { editing = it.isFocused },
                decorationBox = { inner ->
                    Column {
                        if (d.title.isEmpty()) Text("제목 입력", fontSize = 16.sp, color = AppColors.SubText)
                        inner()
                        if (editing) HorizontalDivider(color = AppColors.Ink, thickness = 1.5.dp)
                    }
                }
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    d.date?.let { dateKo(it) } ?: "날짜 선택",
                    fontSize = 14.sp,
                    color = if (d.date == null) AppColors.Danger else AppColors.SubText,
                    modifier = Modifier.clickable(onClick = onPickDate)
                )
                Text(
                    d.time?.let { timeKo(it) } ?: "23:59",
                    fontSize = 14.sp, color = AppColors.SubText,
                    modifier = Modifier.clickable(onClick = onPickTime)
                )
                d.date?.let { DDayChip(it, false) }
            }
            if (d.summary.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(d.summary, fontSize = 12.sp, color = AppColors.SubText)
            }
        }
    }
}
