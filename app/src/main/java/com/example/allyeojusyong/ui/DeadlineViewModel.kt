package com.example.allyeojusyong.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.allyeojusyong.data.Deadline
import com.example.allyeojusyong.data.DeadlineRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class DeadlineViewModel(private val repository: DeadlineRepository) : ViewModel() {

    // DB에 있는 모든 마감일 목록을 실시간으로 관찰
    val allDeadlines: StateFlow<List<Deadline>> = repository.observeAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // 마감일 새로 저장
    fun saveDeadline(title: String, date: LocalDate, time: LocalTime?, summary: String, originalText: String, source: String) {
        viewModelScope.launch {
            val dueAt = repository.toEpochMillis(date.toString(), time?.toString())
            val deadline = Deadline(
                title = title,
                dueAt = dueAt,
                summary = summary,
                originalText = originalText,
                source = source
            )
            repository.save(deadline)
        }
    }

    // 마감 상세 화면 등에서 내용을 수정(덮어쓰기)할 때 사용
    fun updateDeadline(deadline: Deadline) {
        viewModelScope.launch {
            repository.save(deadline)
        }
    }

    // 완료 여부(체크박스) 변경
    fun setDone(id: String, done: Boolean) {
        viewModelScope.launch { repository.setDone(id, done) }
    }

    // 마감일 삭제
    fun delete(id: String) {
        viewModelScope.launch { repository.delete(id) }
    }

    // ========================================================= //
    // ===== UI 화면(홈, 캘린더, 상세 등)에서 사용하는 시간 변환 함수들 ===== //
    // ========================================================= //

    fun getLocalDate(dueAt: Long): LocalDate =
        Instant.ofEpochMilli(dueAt).atZone(ZoneId.of("Asia/Seoul")).toLocalDate()

    fun getLocalTime(dueAt: Long): LocalTime =
        Instant.ofEpochMilli(dueAt).atZone(ZoneId.of("Asia/Seoul")).toLocalTime()

    fun toEpochMillis(date: LocalDate, time: LocalTime?): Long =
        repository.toEpochMillis(date.toString(), time?.toString())
}

// ViewModel 생성용 Factory 클래스
class DeadlineViewModelFactory(private val repository: DeadlineRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DeadlineViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DeadlineViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}