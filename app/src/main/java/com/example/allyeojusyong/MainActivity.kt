package com.example.allyeojusyong

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.allyeojusyong.data.AppDatabase
import com.example.allyeojusyong.data.DeadlineRepository
import com.example.allyeojusyong.ui.DeadlineViewModel
import com.example.allyeojusyong.ui.DeadlineViewModelFactory
import com.example.allyeojusyong.ui.navigation.AppNavHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                // 1. Context 가져오기
                val context = LocalContext.current

                // 2. DB 및 Repository 초기화
                val db = AppDatabase.get(context)
                val repository = DeadlineRepository(db.deadlineDao())

                // 3. ViewModel 생성
                val viewModel: DeadlineViewModel = viewModel(
                    factory = DeadlineViewModelFactory(repository)
                )

                // 4. 네비게이션(AppNavHost)으로 viewModel 전달
                AppNavHost(viewModel = viewModel)
            }
        }
    }
}