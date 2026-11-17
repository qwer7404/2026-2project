package com.example.allyeojusyong.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.allyeojusyong.ui.theme.AppColors
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit

/** 5단계에서 Room의 Deadline으로 교체할 임시 샘플 데이터 */
data class SampleItem(
    val id: String,
    val title: String,
    val date: LocalDate,
    val time: LocalTime,
    val source: String,
    val done: Boolean = false,
    val summary: String = "",
    val originalText: String = "",
    val memo: String = "",
    val notify: Boolean = true
)

private fun sampleItems(today: LocalDate) = listOf(
    SampleItem("1", "장학금 신청 마감", today.plusDays(3), LocalTime.of(17, 0), "공유"),
    SampleItem("2", "캡스톤 중간보고서 제출", today, LocalTime.of(23, 30), "붙여넣기"),
    SampleItem("3", "스터디 가이드 작성", today, LocalTime.of(14, 0), "직접"),
    SampleItem("4", "공모전 접수", today.plusDays(5), LocalTime.of(18, 0), "공유"),
    SampleItem("5", "독서 30분 인증", today, LocalTime.of(21, 30), "직접")
)

private val DOW = listOf("일", "월", "화", "수", "목", "금", "토")

@Composable
fun HomeScreen(onOpenDetail: (String) -> Unit) {
    val today = remember { LocalDate.now() }
    var selected by remember { mutableStateOf(today) }
    val all = remember { mutableStateListOf<SampleItem>().apply { addAll(sampleItems(today)) } }

    val dayItems = all
        .filter { it.date == selected }
        .sortedWith(compareBy({ it.done }, { it.time }))
    val doneCount = dayItems.count { it.done }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Header(remaining = dayItems.count { !it.done }) }
        item {
            WeekStrip(
                today = today,
                selected = selected,
                hasDeadline = { d -> all.any { it.date == d && !it.done } },
                onSelect = { selected = it }
            )
        }
        item { RingCard(selected = selected, dayItems = dayItems) }
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("오늘의 마감", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink)
                Text("$doneCount/${dayItems.size} 완료", fontSize = 13.sp, color = AppColors.SubText)
            }
        }
        if (dayItems.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
                    Text("이 날은 마감이 없어요", color = AppColors.SubText, fontSize = 14.sp)
                }
            }
        } else {
            val timeline = dayItems.sortedBy { it.time }
            val nextId = timeline.firstOrNull { !it.done }?.id
            items(timeline, key = { it.id }) { item ->
                TimelineRow(
                    item = item,
                    today = today,
                    isNext = item.id == nextId,
                    onToggle = {
                        val i = all.indexOfFirst { it.id == item.id }
                        if (i >= 0) all[i] = all[i].copy(done = !all[i].done)
                    },
                    onClick = { onOpenDetail(item.id) }
                )
            }
        }
    }
}

@Composable
private fun Header(remaining: Int) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("알려주숑", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.Ink)
        Surface(shape = RoundedCornerShape(50), color = AppColors.Ink) {
            Text(
                "남은 마감 $remaining",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun WeekStrip(
    today: LocalDate,
    selected: LocalDate,
    hasDeadline: (LocalDate) -> Boolean,
    onSelect: (LocalDate) -> Unit
) {
    // 오늘이 속한 주 (일요일 시작)
    val weekStart = today.minusDays((today.dayOfWeek.value % 7).toLong())
    val days = (0..6).map { weekStart.plusDays(it.toLong()) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "${selected.year}년 ${selected.monthValue}월",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = AppColors.Ink
        )
        Row(Modifier.fillMaxWidth()) {
            days.forEachIndexed { idx, d ->
                val isSel = d == selected
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelect(d) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(DOW[idx], fontSize = 12.sp, color = AppColors.SubText)
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isSel) AppColors.Ink else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "${d.dayOfMonth}",
                            fontSize = 15.sp,
                            fontWeight = if (d == today) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSel) Color.White else AppColors.Ink
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (hasDeadline(d)) AppColors.Danger else Color.Transparent)
                    )
                }
            }
        }
    }
}

@Composable
private fun RingCard(selected: LocalDate, dayItems: List<SampleItem>) {
    val next = dayItems.firstOrNull { !it.done }
    Surface(shape = RoundedCornerShape(24.dp), color = AppColors.GreenCard, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = 14.dp.toPx()
                    val topLeft = Offset(stroke / 2, stroke / 2)
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    drawArc(
                        color = AppColors.RingTrack, startAngle = 0f, sweepAngle = 360f,
                        useCenter = false, topLeft = topLeft, size = arcSize, style = Stroke(stroke)
                    )
                    dayItems.forEach {
                        val frac = (it.time.hour + it.time.minute / 60f) / 24f
                        drawArc(
                            color = if (it.done) AppColors.RingDone else AppColors.RingActive,
                            startAngle = -90f + frac * 360f - 6f, sweepAngle = 12f,
                            useCenter = false, topLeft = topLeft, size = arcSize, style = Stroke(stroke)
                        )
                    }
                }
                Text(
                    if (next != null) "%02d:%02d".format(next.time.hour, next.time.minute) else "-",
                    fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("24시간 타임라인", fontSize = 12.sp, color = AppColors.Green, fontWeight = FontWeight.Medium)
                Text(
                    next?.title ?: "모두 끝났어요",
                    fontSize = 17.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink
                )
                Text(
                    "${selected.monthValue}월 ${selected.dayOfMonth}일 · 마감 ${dayItems.size}개",
                    fontSize = 12.sp, color = AppColors.SubText
                )
            }
        }
    }
}

@Composable
private fun TimelineRow(
    item: SampleItem,
    today: LocalDate,
    isNext: Boolean,
    onToggle: () -> Unit,
    onClick: () -> Unit
) {
    val days = ChronoUnit.DAYS.between(today, item.date)
    val badge = when {
        days < 0 -> "지남"
        days == 0L -> "D-Day"
        else -> "D-$days"
    }
    val urgent = !item.done && days in 0..3

    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        // 왼쪽 시간
        Text(
            "%02d:%02d".format(item.time.hour, item.time.minute),
            fontSize = 12.sp,
            fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal,
            color = if (isNext) AppColors.Ink else AppColors.SubText,
            textAlign = TextAlign.End,
            modifier = Modifier.width(44.dp).padding(top = 15.dp)
        )

        // 세로선 + 동그라미 (동그라미를 누르면 완료 체크)
        Box(Modifier.width(36.dp).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
            Box(Modifier.width(2.dp).fillMaxHeight().background(AppColors.CardBorder))
            Box(
                Modifier
                    .padding(top = 11.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            item.done -> AppColors.Ink
                            isNext -> Color.White
                            else -> AppColors.Background
                        }
                    )
                    .border(
                        width = if (isNext) 2.dp else 1.5.dp,
                        color = if (item.done || isNext) AppColors.Ink else AppColors.RingDone,
                        shape = CircleShape
                    )
                    .clickable { onToggle() },
                contentAlignment = Alignment.Center
            ) {
                if (item.done) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "완료",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        // 오른쪽 카드
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (isNext) Color.White else AppColors.Card,
            border = BorderStroke(1.dp, AppColors.CardBorder),
            shadowElevation = if (isNext) 3.dp else 0.dp,
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 12.dp)
                .clickable { onClick() }
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isNext) {
                        Surface(shape = RoundedCornerShape(6.dp), color = AppColors.GreenCard) {
                            Text(
                                "다음",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.Green,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        item.title,
                        fontSize = if (isNext) 16.sp else 15.sp,
                        fontWeight = if (isNext) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (item.done) AppColors.SubText else AppColors.Ink,
                        textDecoration = if (item.done) TextDecoration.LineThrough else null,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (urgent) AppColors.Danger.copy(alpha = 0.12f) else AppColors.CardBorder
                    ) {
                        Text(
                            badge,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (urgent) AppColors.Danger else AppColors.SubText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "${item.date.monthValue}월 ${item.date.dayOfMonth}일 · ${item.source}",
                    fontSize = 12.sp,
                    color = AppColors.SubText
                )
            }
        }
    }
}