package com.example.allyeojusyong.alarm

import android.Manifest
import com.example.allyeojusyong.R
import android.app.Notification
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/** 예약한 시각이 되면 불린다. 전체 화면 알람(AlarmActivity)을 띄우고 '끄기' 전까지 소리를 반복한다. */
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val nm = NotificationManagerCompat.from(context)

        if (intent.action == ACTION_DISMISS) {
            nm.cancel(intent.getIntExtra(DeadlineAlarm.EXTRA_NOTIF_ID, 0))
            return
        }
        if (intent.action == ACTION_SNOOZE) {
            val id = intent.getIntExtra(DeadlineAlarm.EXTRA_NOTIF_ID, 0)
            nm.cancel(id)
            val min = DeadlineAlarm.snooze(context, Intent().putExtras(intent), id)
            Toast.makeText(context, "${min}분 뒤에 다시 울려요", Toast.LENGTH_SHORT).show()
            return
        }

        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        DeadlineAlarm.ensureChannel(context)
        val title = intent.getStringExtra(DeadlineAlarm.EXTRA_TITLE) ?: "마감"
        val whenText = intent.getStringExtra(DeadlineAlarm.EXTRA_WHEN) ?: ""
        val notifId = (title + whenText).hashCode()

        val fullScreen = Intent(context, AlarmActivity::class.java)
            .putExtras(intent)
            .putExtra(DeadlineAlarm.EXTRA_NOTIF_ID, notifId)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION)
        val fullScreenPi = PendingIntent.getActivity(
            context, notifId, fullScreen,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val dismissPi = PendingIntent.getBroadcast(
            context, notifId,
            Intent(context, AlarmReceiver::class.java)
                .setAction(ACTION_DISMISS)
                .putExtra(DeadlineAlarm.EXTRA_NOTIF_ID, notifId),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val snoozeMin = intent.getIntExtra(DeadlineAlarm.EXTRA_SNOOZE_MIN, 5)
        val snoozePi = PendingIntent.getBroadcast(
            context, notifId + 1,
            Intent(context, AlarmReceiver::class.java)
                .putExtras(intent)
                .setAction(ACTION_SNOOZE)
                .putExtra(DeadlineAlarm.EXTRA_NOTIF_ID, notifId),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, DeadlineAlarm.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("⏰ $title")
            .setContentText(DeadlineAlarm.message(whenText))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setFullScreenIntent(fullScreenPi, true)
            .setContentIntent(fullScreenPi)
            .addAction(0, "중단", dismissPi)
            .addAction(0, "${snoozeMin}분 뒤 다시 알림", snoozePi)
            .setOngoing(true)
            .build()
        // INSISTENT: 알림을 끌 때까지 소리·진동을 계속 반복 (띠디디딛 띠디디딛)
        notification.flags = notification.flags or Notification.FLAG_INSISTENT

        nm.notify(notifId, notification)
    }

    companion object {
        const val ACTION_DISMISS = "com.example.allyeojusyong.ALARM_DISMISS"
        const val ACTION_SNOOZE = "com.example.allyeojusyong.ALARM_SNOOZE"
    }
}
