package com.example.allyeojusyong.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.allyeojusyong.ui.DeadlineViewModel
import com.example.allyeojusyong.ui.state.AppStore
import com.example.allyeojusyong.ui.theme.AppColors
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun CalendarScreen(viewModel: DeadlineViewModel, onOpenDetail: (String) -> Unit, onAdd: () -> Unit) {
    val today = remember { LocalDate.now() }
    var month by remember { mutableStateOf(YearMonth.from(today)) }
    var selected by remember { mutableStateOf(today) }

    // Room DB에서 데이터 가져오기
    val all by viewModel.allDeadlines.collectAsState()

    // 선택한 날짜에 해당하는 항목만 필터링
    val dayItems = all.filter { viewModel.getLocalDate(it.dueAt) == selected }
        .sortedBy { viewModel.getLocalTime(it.dueAt) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AppColors.Background),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("캘린더", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.Ink)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AppColors.Card,
                    border = BorderStroke(1.dp, AppColors.CardBorder),
                    modifier = Modifier.clickable {
                        month = YearMonth.from(today)
                        selected = today
                    }
                ) {
                    Text(
                        "오늘",
                        fontSize = 12.sp,
                        color = AppColors.Ink,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        item {
            AppCard {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "‹", fontSize = 26.sp, color = AppColors.Ink,
                        modifier = Modifier.clickable { month = month.minusMonths(1) }.padding(horizontal = 12.dp)
                    )
                    Text(
                        "${month.year}년 ${month.monthValue}월",
                        fontSize = 17.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink
                    )
                    Text(
                        "›", fontSize = 26.sp, color = AppColors.Ink,
                        modifier = Modifier.clickable { month = month.plusMonths(1) }.padding(horizontal = 12.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth()) {
                    listOf("일", "월", "화", "수", "목", "금", "토").forEach {
                        Text(
                            it,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp,
                            color = AppColors.SubText
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))

                val offset = month.atDay(1).dayOfWeek.value % 7
                val len = month.lengthOfMonth()
                val rows = (offset + len + 6) / 7
                repeat(rows) { r ->
                    Row(Modifier.fillMaxWidth()) {
                        repeat(7) { c ->
                            val day = r * 7 + c - offset + 1
                            if (day in 1..len) {
                                val date = month.atDay(day)
                                val onDate = all.filter { viewModel.getLocalDate(it.dueAt) == date }
                                val marker = when {
                                    onDate.isEmpty() -> 0
                                    onDate.any { !it.isDone } -> 1
                                    else -> 2
                                }
                                DayCell(
                                    day = day,
                                    isSelected = date == selected,
                                    isToday = date == today,
                                    marker = marker,
                                    onClick = { selected = date }
                                )
                            } else {
                                Spacer(Modifier.weight(1f).height(46.dp))
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${selected.monthValue}월 ${selected.dayOfMonth}일 (${dowKo(selected)})",
                    fontSize = 17.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink
                )
                Spacer(Modifier.width(8.dp))
                Text("${dayItems.size}개의 일정", fontSize = 12.sp, color = AppColors.SubText)
            }
        }

        if (dayItems.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
                    Text("이 날은 마감이 없어요", color = AppColors.SubText, fontSize = 14.sp)
                }
            }
        } else {
            items(dayItems, key = { it.id }) { item ->
                val time = viewModel.getLocalTime(item.dueAt)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = AppColors.Card,
                    border = BorderStroke(1.dp, AppColors.CardBorder),
                    modifier = Modifier.fillMaxWidth().clickable { onOpenDetail(item.id) }
                ) {
                    Row(
                        Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item.isDone,
                            onCheckedChange = { viewModel.setDone(item.id, !item.isDone) },
                            colors = CheckboxDefaults.colors(checkedColor = AppColors.Ink)
                        )
                        Text(
                            item.title,
                            modifier = Modifier.weight(1f),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (item.isDone) AppColors.SubText else AppColors.Ink,
                            textDecoration = if (item.isDone) TextDecoration.LineThrough else null
                        )
                        Text(timeKo(time), fontSize = 12.sp, color = AppColors.SubText)
                        Spacer(Modifier.width(10.dp))
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, AppColors.CardBorder),
                modifier = Modifier.fillMaxWidth().clickable {
                    AppStore.presetDate = selected
                    onAdd()
                }
            ) {
                Text(
                    "+  이 날짜에 새 일정 추가",
                    fontSize = 14.sp,
                    color = AppColors.SubText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun RowScope.DayCell(
    day: Int,
    isSelected: Boolean,
    isToday: Boolean,
    marker: Int,
    onClick: () -> Unit
) {
    Column(
        Modifier
            .weight(1f)
            .height(46.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(if (isSelected) AppColors.Ink else Color.Transparent)
                .then(
                    if (isToday && !isSelected) Modifier.border(1.5.dp, AppColors.Ink, CircleShape)
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "$day",
                fontSize = 14.sp,
                color = if (isSelected) Color.White else AppColors.Ink
            )
        }
        Box(
            Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(
                    when (marker) {
                        1 -> AppColors.Danger
                        2 -> AppColors.RingDone
                        else -> Color.Transparent
                    }
                )
        )
    }
}