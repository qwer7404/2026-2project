package com.example.allyeojusyong.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.allyeojusyong.alarm.DeadlineAlarm
import com.example.allyeojusyong.data.NotifyPrefs
import com.example.allyeojusyong.data.NotifySettings
import com.example.allyeojusyong.ui.theme.AppColors
import kotlinx.coroutines.launch

private val NOTIFY_OPTIONS = listOf("3일 전", "1일 전", "당일", "3시간 전", "1시간 전", "30분 전", "1분 전")
private val SNOOZE_OPTIONS = listOf(3, 5, 7, 10)

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs by remember { NotifySettings.flow(context) }
        .collectAsState(initial = NotifyPrefs(true, emptySet()))
    var showGuide by remember { mutableStateOf(false) }

    // Android 14+는 전체 화면 알람 권한을 사용자가 직접 켜야 할 수 있음. 설정에서 돌아오면 다시 확인.
    var canFullScreen by remember { mutableStateOf(canUseFullScreen(context)) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) canFullScreen = canUseFullScreen(context)
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    if (showGuide) {
        AlertDialog(
            onDismissRequest = { showGuide = false },
            title = { Text("공유하기로 바로 추가") },
            text = {
                Text(
                    "1. 카카오톡·학교 포털 등에서 공지 글을 길게 눌러 공유를 선택해요.\n" +
                            "2. 공유 목록에서 '알려주숑'을 선택해요.\n" +
                            "3. AI가 마감일을 찾으면 내용을 확인하고 저장해요."
                )
            },
            confirmButton = {
                TextButton(onClick = { showGuide = false }) { Text("확인", color = AppColors.Ink) }
            }
        )
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("설정", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.Ink)

        // 알림
        SectionTitle("알림 시간 맞춤 설정")
        AppCard {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("마감 알람", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AppColors.Ink)
                    Text("기상 알람처럼 화면 전체로 울려요. 끄면 모든 알람이 꺼져요.", fontSize = 12.sp, color = AppColors.SubText)
                }
                Switch(
                    checked = prefs.enabled,
                    onCheckedChange = { v -> scope.launch { NotifySettings.setEnabled(context, v) } },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AppColors.Green)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "알람 시점 · ${prefs.times.size}개 선택됨",
                fontSize = 13.sp, fontWeight = FontWeight.Medium, color = AppColors.SubText
            )
            Spacer(Modifier.height(8.dp))
            Column(
                Modifier.alpha(if (prefs.enabled) 1f else 0.4f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NOTIFY_OPTIONS.chunked(3).forEach { rowOptions ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowOptions.forEach { opt ->
                            SelectChip(
                                text = opt,
                                selected = opt in prefs.times,
                                enabled = prefs.enabled,
                                onClick = { scope.launch { NotifySettings.toggleTime(context, opt) } }
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "다시 알림 간격 · ${prefs.snoozeMin}분 뒤",
                fontSize = 13.sp, fontWeight = FontWeight.Medium, color = AppColors.SubText
            )
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.alpha(if (prefs.enabled) 1f else 0.4f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SNOOZE_OPTIONS.forEach { min ->
                    SelectChip(
                        text = "${min}분",
                        selected = prefs.snoozeMin == min,
                        enabled = prefs.enabled,
                        onClick = { scope.launch { NotifySettings.setSnoozeMin(context, min) } }
                    )
                }
            }
            HorizontalDivider(color = AppColors.CardBorder, modifier = Modifier.padding(vertical = 10.dp))
            if (!canFullScreen) {
                SettingRow(
                    title = "⚠ 전체 화면 알람 허용하기",
                    subtitle = "허용해야 잠금 화면에서도 알람이 화면 가득 떠요. 눌러서 켜 주세요.",
                    onClick = {
                        context.startActivity(
                            Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT)
                                .setData(Uri.parse("package:${context.packageName}"))
                        )
                    }
                )
                HorizontalDivider(color = AppColors.CardBorder, modifier = Modifier.padding(vertical = 10.dp))
            }
            SettingRow(
                title = "테스트 알람 울려 보기",
                subtitle = "5초 뒤에 울려요. 그 사이 화면을 끄면 전체 화면 알람을 볼 수 있어요.",
                onClick = {
                    DeadlineAlarm.testIn5s(context, prefs.snoozeMin)
                    Toast.makeText(context, "5초 뒤에 알람이 울려요", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // 연동 및 기능
        SectionTitle("연동 및 기능")
        AppCard {
            SettingRow(
                title = "공유하기로 바로 추가",
                subtitle = "다른 앱에서 알려주숑을 선택해 마감을 추가해요.",
                onClick = { showGuide = true }
            )
            HorizontalDivider(color = AppColors.CardBorder, modifier = Modifier.padding(vertical = 10.dp))
            SettingRow(
                title = "알림 읽어오기 (준비 중)",
                subtitle = "다른 앱의 알림에서 마감을 자동으로 찾는 기능이에요.",
                dimmed = true
            )
        }

        // 앱 정보
        SectionTitle("앱 정보")
        AppCard {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("현재 버전", fontSize = 15.sp, color = AppColors.Ink)
                Text("1.0.0", fontSize = 13.sp, color = AppColors.SubText)
            }
            HorizontalDivider(color = AppColors.CardBorder, modifier = Modifier.padding(vertical = 10.dp))
            Text(
                "입력한 원문은 AI 분석을 위해 서버로 전송되며, 저장은 내 기기 안에서만 해요.",
                fontSize = 12.sp, color = AppColors.SubText
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}

private fun canUseFullScreen(context: Context): Boolean =
    Build.VERSION.SDK_INT < 34 ||
        context.getSystemService(NotificationManager::class.java).canUseFullScreenIntent()

@Composable
private fun SectionTitle(text: String) {
    Text(text, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AppColors.Green)
}

@Composable
private fun SettingRow(title: String, subtitle: String, dimmed: Boolean = false, onClick: (() -> Unit)? = null) {
    Column(
        Modifier
            .fillMaxWidth()
            .alpha(if (dimmed) 0.45f else 1f)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AppColors.Ink)
        Text(subtitle, fontSize = 12.sp, color = AppColors.SubText)
    }
}