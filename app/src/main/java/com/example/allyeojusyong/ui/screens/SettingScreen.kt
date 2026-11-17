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
import com.example.allyeojusyong.ui.state.AppStore
import com.example.allyeojusyong.ui.theme.AppColors

private val NOTIFY_OPTIONS = listOf("3일 전", "1일 전", "당일", "3시간 전", "1시간 전", "30분 전", "1분 전")

@Composable
fun SettingsScreen() {
    var showGuide by remember { mutableStateOf(false) }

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
                    Text("마감 알림", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AppColors.Ink)
                    Text("끄면 모든 마감 알림이 울리지 않아요.", fontSize = 12.sp, color = AppColors.SubText)
                }
                Switch(
                    checked = AppStore.notifyEnabled,
                    onCheckedChange = { AppStore.notifyEnabled = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AppColors.Green)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "알림 시점 · ${AppStore.notifyTimes.size}개 선택됨",
                fontSize = 13.sp, fontWeight = FontWeight.Medium, color = AppColors.SubText
            )
            Spacer(Modifier.height(8.dp))
            Column(
                Modifier.alpha(if (AppStore.notifyEnabled) 1f else 0.4f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NOTIFY_OPTIONS.chunked(3).forEach { rowOptions ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowOptions.forEach { opt ->
                            SelectChip(
                                text = opt,
                                selected = opt in AppStore.notifyTimes,
                                enabled = AppStore.notifyEnabled,
                                onClick = {
                                    if (opt in AppStore.notifyTimes) AppStore.notifyTimes.remove(opt)
                                    else AppStore.notifyTimes.add(opt)
                                }
                            )
                        }
                    }
                }
            }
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