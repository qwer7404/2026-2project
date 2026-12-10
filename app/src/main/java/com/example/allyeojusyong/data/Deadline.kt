package com.example.allyeojusyong.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * 마감 1건. 나중에 Firestore 동기화를 붙일 수 있도록
 * - id: UUID 문자열 (기기 두 대에서 만들어도 충돌 없음)
 * - updatedAt: 마지막 수정 시각 (동기화 시 최신 것 선택)
 * - isDeleted: 바로 지우지 않고 표시만 (동기화 시 삭제 전파용)
 */
@Entity(tableName = "deadline")
data class Deadline(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val dueAt: Long,               // 마감 일시 (epoch millis)
    val summary: String = "",
    val memo: String = "",
    val source: String = "직접",    // 공유 / 붙여넣기 / 직접
    val originalText: String = "", // 원문 (동기화 때도 서버에는 올리지 않을 예정)
    val isDone: Boolean = false,
    val notifyBefore: Int = 1,     // 이 마감 알람 켜짐(1)/꺼짐(0). 시점은 설정 화면 값을 따름
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
)