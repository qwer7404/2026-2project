package com.example.allyeojusyong.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.allyeojusyong.ui.state.AppStore
import com.example.allyeojusyong.ui.theme.AppColors
import kotlinx.coroutines.delay

@Composable
fun LoadingScreen(onSuccess: () -> Unit, onCancel: () -> Unit) {
    // 지금은 1.5초 기다린 뒤 임시 규칙으로 추출한다. API 연동 때 이 부분을 Retrofit 호출로 교체한다.
    LaunchedEffect(Unit) {
        delay(1500)
        AppStore.draft = AppStore.fakeExtract(AppStore.inputText)
        onSuccess()
    }

    Column(
        Modifier.fillMaxSize().background(AppColors.Background).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = AppColors.Ink, trackColor = AppColors.RingTrack)
        Spacer(Modifier.height(20.dp))
        Text("마감일을 찾고 있어요...", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink)
        Spacer(Modifier.height(6.dp))
        Text("보통 3~5초 정도 걸려요.", fontSize = 13.sp, color = AppColors.SubText)
        Spacer(Modifier.height(24.dp))
        OutlineButton("취소", onClick = onCancel, modifier = Modifier.width(120.dp))
    }
}