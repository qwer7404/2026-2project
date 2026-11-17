package com.example.allyeojusyong.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.allyeojusyong.data.Deadline
import com.example.allyeojusyong.ui.theme.AppColors
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

private val KDOW = listOf("월", "화", "수", "목", "금", "토", "일")
private val SEOUL_ZONE: ZoneId = ZoneId.of("Asia/Seoul")

fun dowKo(d: LocalDate) = KDOW[d.dayOfWeek.value - 1]
fun dateKo(d: LocalDate) = "${d.year}년 ${d.monthValue}월 ${d.dayOfMonth}일 (${dowKo(d)})"
fun timeKo(t: LocalTime) = "%02d:%02d".format(t.hour, t.minute)

fun Deadline.dueDate(): LocalDate =
    Instant.ofEpochMilli(dueAt).atZone(SEOUL_ZONE).toLocalDate()

fun Deadline.dueTime(): LocalTime =
    Instant.ofEpochMilli(dueAt).atZone(SEOUL_ZONE).toLocalTime()

fun toEpochMillis(date: LocalDate, time: LocalTime): Long =
    LocalDateTime.of(date, time).atZone(SEOUL_ZONE).toInstant().toEpochMilli()

fun dDayText(date: LocalDate, today: LocalDate = LocalDate.now()): String {
    val d = ChronoUnit.DAYS.between(today, date)
    return when {
        d < 0 -> "지남"
        d == 0L -> "D-Day"
        else -> "D-$d"
    }
}

fun showDatePicker(context: Context, initial: LocalDate, onPick: (LocalDate) -> Unit) {
    DatePickerDialog(
        context,
        { _, y, m, d -> onPick(LocalDate.of(y, m + 1, d)) },
        initial.year, initial.monthValue - 1, initial.dayOfMonth
    ).show()
}

fun showTimePicker(context: Context, initial: LocalTime, onPick: (LocalTime) -> Unit) {
    TimePickerDialog(
        context,
        { _, h, m -> onPick(LocalTime.of(h, m)) },
        initial.hour, initial.minute, true
    ).show()
}

@Composable
fun ScreenTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {}
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로", tint = AppColors.Ink)
                }
            }
        }
        Text(
            title,
            modifier = Modifier.weight(1f),
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = AppColors.Ink,
            textAlign = TextAlign.Center
        )
        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) { trailing() }
    }
}

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    color: Color = AppColors.Card,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = color,
        border = BorderStroke(1.dp, AppColors.CardBorder)
    ) {
        Column(Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun FieldLabel(text: String) {
    Text(text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = AppColors.SubText)
}

@Composable
fun appFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AppColors.Ink,
    unfocusedBorderColor = AppColors.CardBorder,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    cursorColor = AppColors.Ink
)

@Composable
fun InkButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AppColors.Ink,
            contentColor = Color.White,
            disabledContainerColor = AppColors.RingTrack,
            disabledContentColor = AppColors.SubText
        )
    ) { Text(text, fontWeight = FontWeight.SemiBold) }
}

@Composable
fun OutlineButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, AppColors.CardBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = AppColors.Ink,
            disabledContentColor = AppColors.SubText
        )
    ) { Text(text, fontSize = 14.sp) }
}

@Composable
fun PickerField(text: String, isPlaceholder: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, AppColors.CardBorder)
    ) {
        Text(
            text,
            fontSize = 15.sp,
            color = if (isPlaceholder) AppColors.SubText else AppColors.Ink,
            modifier = Modifier.fillMaxWidth().padding(14.dp)
        )
    }
}

@Composable
fun DDayChip(date: LocalDate, done: Boolean) {
    val d = ChronoUnit.DAYS.between(LocalDate.now(), date)
    val urgent = !done && d in 0..3
    Surface(
        shape = RoundedCornerShape(50),
        color = if (urgent) AppColors.Danger.copy(alpha = 0.12f) else AppColors.CardBorder
    ) {
        Text(
            dDayText(date),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (urgent) AppColors.Danger else AppColors.SubText,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun SelectChip(text: String, selected: Boolean, onClick: () -> Unit, enabled: Boolean = true) {
    Surface(
        modifier = Modifier.clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) AppColors.Ink else AppColors.Card,
        border = BorderStroke(1.dp, if (selected) AppColors.Ink else AppColors.CardBorder)
    ) {
        Text(
            text,
            fontSize = 13.sp,
            color = if (selected) Color.White else if (enabled) AppColors.Ink else AppColors.SubText,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}
