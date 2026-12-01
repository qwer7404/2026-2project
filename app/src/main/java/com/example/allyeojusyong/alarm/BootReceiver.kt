package com.example.allyeojusyong.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.allyeojusyong.data.AppDatabase
import com.example.allyeojusyong.data.NotifySettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** 재부팅하면 AlarmManager 예약이 모두 사라지므로 DB를 읽어 다시 건다. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val deadlines = AppDatabase.get(context).deadlineDao().observeAll().first()
                val prefs = NotifySettings.flow(context).first()
                DeadlineAlarm.sync(context, deadlines, prefs)
            } finally {
                pending.finish()
            }
        }
    }
}
