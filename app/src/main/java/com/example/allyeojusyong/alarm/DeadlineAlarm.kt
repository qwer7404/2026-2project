package com.example.allyeojusyong.alarm

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import com.example.allyeojusyong.MainActivity
import com.example.allyeojusyong.data.Deadline
import com.example.allyeojusyong.data.NotifyPrefs
import java.time.Instant
import java.time.ZoneId

/**
 * 마감 알람 예약. 기상 알람처럼 정확한 시각에 울려야 해서 WorkManager 대신 AlarmManager.setAlarmClock을 쓴다.
 * 마감 목록이나 설정이 바뀔 때마다 sync()로 예약을 전부 다시 맞춘다.
 */
object DeadlineAlarm {
    const val CHANNEL_ID = "deadline_alarm"
    const val EXTRA_TITLE = "title"
    const val EXTRA_WHEN = "when"
    const val EXTRA_DUE_AT = "dueAt"
    const val EXTRA_NOTIF_ID = "notifId"
    const val EXTRA_SNOOZE_MIN = "snoozeMin"

    private const val PREFS = "deadline_alarm"
    private const val KEY_CODES = "scheduled_codes"
    private val zone = ZoneId.of("Asia/Seoul")
    private const val MIN = 60_000L

    /** 설정 화면의 알람 시점 문구 -> 울릴 시각. "당일"은 마감 날 오전 9시. */
    fun triggerAt(dueAt: Long, option: String): Long? = when (option) {
        "3일 전" -> dueAt - 3 * 24 * 60 * MIN
        "1일 전" -> dueAt - 24 * 60 * MIN
        "당일" -> Instant.ofEpochMilli(dueAt).atZone(zone).toLocalDate()
            .atTime(9, 0).atZone(zone).toInstant().toEpochMilli()
            .takeIf { it < dueAt }
        "3시간 전" -> dueAt - 180 * MIN
        "1시간 전" -> dueAt - 60 * MIN
        "30분 전" -> dueAt - 30 * MIN
        "1분 전" -> dueAt - MIN
        else -> null
    }

    fun message(option: String) = if (option == "당일") "오늘이 마감이에요!" else "마감 ${option}이에요!"

    fun sync(context: Context, deadlines: List<Deadline>, prefs: NotifyPrefs) {
        val am = context.getSystemService(AlarmManager::class.java)
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        // 이전에 걸어 둔 알람 전부 취소 (삭제·완료·시간 변경된 마감 정리)
        sp.getStringSet(KEY_CODES, emptySet()).orEmpty().forEach { code ->
            PendingIntent.getBroadcast(
                context, code.toInt(), Intent(context, AlarmReceiver::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE
            )?.let { am.cancel(it); it.cancel() }
        }

        val now = System.currentTimeMillis()
        val codes = mutableSetOf<String>()
        if (prefs.enabled) {
            val show = PendingIntent.getActivity(
                context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
            )
            for (d in deadlines) {
                if (d.isDone || d.notifyBefore == 0) continue
                for (opt in prefs.times) {
                    val at = triggerAt(d.dueAt, opt) ?: continue
                    if (at <= now) continue
                    val code = (d.id + opt).hashCode()
                    val intent = Intent(context, AlarmReceiver::class.java)
                        .putExtra(EXTRA_TITLE, d.title)
                        .putExtra(EXTRA_WHEN, opt)
                        .putExtra(EXTRA_DUE_AT, d.dueAt)
                        .putExtra(EXTRA_SNOOZE_MIN, prefs.snoozeMin)
                    val pi = PendingIntent.getBroadcast(
                        context, code, intent,
                        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                    )
                    try {
                        am.setAlarmClock(AlarmManager.AlarmClockInfo(at, show), pi)
                    } catch (e: SecurityException) {
                        // 정확한 알람 권한이 없으면 약간 늦을 수 있는 방식으로라도 건다
                        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
                    }
                    codes += code.toString()
                }
            }
        }
        sp.edit().putStringSet(KEY_CODES, codes).apply()
    }

    /** 설정 화면의 '테스트 알람': 5초 뒤 울림 (그 사이 화면을 꺼 보면 전체 화면 알람 확인 가능) */
    fun testIn5s(context: Context, snoozeMin: Int) {
        val intent = Intent(context, AlarmReceiver::class.java)
            .putExtra(EXTRA_TITLE, "테스트 알람")
            .putExtra(EXTRA_WHEN, "1분 전")
            .putExtra(EXTRA_DUE_AT, System.currentTimeMillis() + 65_000)
            .putExtra(EXTRA_SNOOZE_MIN, snoozeMin)
        setOnce(context, -1, System.currentTimeMillis() + 5_000, intent)
    }

    /** '다시 알림': 같은 내용으로 N분 뒤 한 번 더 울린다. */
    fun snooze(context: Context, alarmExtras: Intent, notifId: Int): Int {
        val minutes = alarmExtras.getIntExtra(EXTRA_SNOOZE_MIN, 5)
        val intent = Intent(context, AlarmReceiver::class.java).putExtras(alarmExtras)
        intent.removeExtra(EXTRA_NOTIF_ID)
        // sync()가 쓰는 요청코드와 겹치지 않게 notifId 기반 별도 코드 사용 (sync가 지우지 않음)
        setOnce(context, notifId xor 0x5A5A5A5A, System.currentTimeMillis() + minutes * MIN, intent)
        return minutes
    }

    private fun setOnce(context: Context, requestCode: Int, at: Long, intent: Intent) {
        val am = context.getSystemService(AlarmManager::class.java)
        val pi = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        try {
            am.setAlarmClock(AlarmManager.AlarmClockInfo(at, null), pi)
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        }
    }

    /** 알람 소리(USAGE_ALARM) + 진동 채널. 채널 설정은 처음 만들 때만 적용된다. */
    fun ensureChannel(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        if (nm.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(CHANNEL_ID, "마감 알람", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "마감 시간이 다가오면 알람처럼 울려요."
            setSound(
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 800, 400, 800, 400, 800)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        nm.createNotificationChannel(channel)
    }
}
