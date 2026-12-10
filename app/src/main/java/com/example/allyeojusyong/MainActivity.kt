package com.example.allyeojusyong

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.core.content.IntentCompat
import com.example.allyeojusyong.network.ImageUtil
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.allyeojusyong.alarm.DeadlineAlarm
import com.example.allyeojusyong.data.AppDatabase
import com.example.allyeojusyong.data.DeadlineRepository
import com.example.allyeojusyong.data.NotifySettings
import com.example.allyeojusyong.ui.DeadlineViewModel
import com.example.allyeojusyong.ui.DeadlineViewModelFactory
import com.example.allyeojusyong.ui.navigation.AppNavHost
import com.example.allyeojusyong.ui.state.AppStore

class MainActivity : ComponentActivity() {

    // 공유가 들어올 때마다 1씩 늘어남. AppNavHost가 이 값이 바뀌면 분석 화면으로 이동한다.
    private var shareTick by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 화면 회전 등으로 다시 만들어진 경우(savedInstanceState != null)에는 공유를 다시 처리하지 않음
        if (savedInstanceState == null) {
            handleShareIntent(intent)
        }

        setContent {
            MaterialTheme {
                val context = LocalContext.current
                val db = AppDatabase.get(context)
                val repository = DeadlineRepository(db.deadlineDao())
                val viewModel: DeadlineViewModel = viewModel(
                    factory = DeadlineViewModelFactory(repository)
                )

                // Android 13+ 알림 권한 (없으면 알람이 안 뜸)
                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { }
                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= 33 &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED
                    ) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }

                // 마감 목록이나 알람 설정이 바뀌면 알람 예약을 다시 맞춘다
                val deadlines by viewModel.allDeadlines.collectAsState()
                val prefs by remember { NotifySettings.flow(context) }.collectAsState(initial = null)
                LaunchedEffect(deadlines, prefs) {
                    prefs?.let { DeadlineAlarm.sync(context, deadlines, it) }
                }

                AppNavHost(viewModel = viewModel, shareTick = shareTick)
            }
        }
    }

    // 앱이 이미 켜져 있을 때 다시 공유가 들어오는 경우
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleShareIntent(intent)
    }

    private fun handleShareIntent(intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND) return
        val type = intent.type ?: return
        if (type == "text/plain") {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            if (!sharedText.isNullOrBlank()) {
                AppStore.attachments.clear()
                AppStore.inputText = sharedText
                AppStore.source = "공유"
                shareTick++
            }
        } else if (type.startsWith("image/") || type == ImageUtil.PDF) {
            // 사진·PDF 공유: 첨부로 넣고, 입력 화면에서 코멘트를 달 수 있게 한다
            val uri = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java) ?: return
            ImageUtil.loadAttachment(this, uri, type)
                .onSuccess {
                    AppStore.attachments.clear()
                    AppStore.attachments.add(it)
                    AppStore.inputText = intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
                    AppStore.source = "공유"
                    shareTick++
                }
                .onFailure { Toast.makeText(this, it.message, Toast.LENGTH_SHORT).show() }
        }
    }
}