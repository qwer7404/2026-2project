package com.example.allyeojusyong.alarm

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.view.WindowCompat
import com.example.allyeojusyong.ui.screens.dateKo
import com.example.allyeojusyong.ui.screens.timeKo
import com.example.allyeojusyong.ui.theme.AppColors
import java.time.Instant
import java.time.ZoneId

/** 잠금 화면 위로 화면 전체를 채우는 알람 화면. '중단'은 끄기, '다시 알림'은 설정한 분 뒤에 한 번 더 울린다. */
class AlarmActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        // 크림 배경이라 위쪽 시계·배터리 아이콘을 진한 색으로
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true

        val title = intent.getStringExtra(DeadlineAlarm.EXTRA_TITLE) ?: "마감"
        val whenText = intent.getStringExtra(DeadlineAlarm.EXTRA_WHEN) ?: ""
        val dueAt = intent.getLongExtra(DeadlineAlarm.EXTRA_DUE_AT, 0L)
        val notifId = intent.getIntExtra(DeadlineAlarm.EXTRA_NOTIF_ID, 0)
        val snoozeMin = intent.getIntExtra(DeadlineAlarm.EXTRA_SNOOZE_MIN, 5)
        val dueText = if (dueAt > 0) {
            val z = Instant.ofEpochMilli(dueAt).atZone(ZoneId.of("Asia/Seoul"))
            "${dateKo(z.toLocalDate())} ${timeKo(z.toLocalTime())}"
        } else ""

        setContent {
            MaterialTheme {
                BackHandler { dismiss(notifId) }
                AlarmScreen(
                    title, DeadlineAlarm.message(whenText), dueText, snoozeMin,
                    onSnooze = { snooze(notifId) },
                    onDismiss = { dismiss(notifId) }
                )
            }
        }
    }

    private fun snooze(notifId: Int) {
        val min = DeadlineAlarm.snooze(this, intent, notifId)
        Toast.makeText(this, "${min}분 뒤에 다시 울려요", Toast.LENGTH_SHORT).show()
        dismiss(notifId)
    }

    private fun dismiss(notifId: Int) {
        NotificationManagerCompat.from(this).cancel(notifId) // 알림을 지우면 반복 소리도 멈춘다
        finish()
    }
}

@Composable
private fun AlarmScreen(
    title: String, message: String, dueText: String, snoozeMin: Int,
    onSnooze: () -> Unit, onDismiss: () -> Unit
) {
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 1f, targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "scale"
    )
    // 앱과 같은 크림 배경 + 초록 포인트
    Column(
        Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .systemBarsPadding()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("알려주숑", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.Ink)
        Spacer(Modifier.height(36.dp))
        Box(
            Modifier.size(120.dp).scale(pulse).clip(CircleShape).background(AppColors.Green),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Notifications, contentDescription = null, tint = Color.White, modifier = Modifier.size(64.dp))
        }
        Spacer(Modifier.height(28.dp))
        Text(message, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppColors.Danger)
        Spacer(Modifier.height(16.dp))
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = AppColors.GreenCard,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    title, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold,
                    color = AppColors.Ink, textAlign = TextAlign.Center
                )
                if (dueText.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text("마감 $dueText", fontSize = 15.sp, color = AppColors.SubText)
                }
            }
        }
        Spacer(Modifier.height(48.dp))
        // 아이폰 알람처럼: 위에 '다시 알림', 아래에 '중단'
        Button(
            onClick = onSnooze,
            modifier = Modifier.fillMaxWidth().height(64.dp),
            shape = RoundedCornerShape(32.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Green, contentColor = Color.White)
        ) { Text("${snoozeMin}분 뒤 다시 알림", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth().height(64.dp),
            shape = RoundedCornerShape(32.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Ink, contentColor = Color.White)
        ) { Text("중단", fontSize = 22.sp, fontWeight = FontWeight.Bold) }
    }
}
