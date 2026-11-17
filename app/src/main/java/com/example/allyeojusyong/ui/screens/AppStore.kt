package com.example.allyeojusyong.ui.state

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.allyeojusyong.data.AppDatabase
import com.example.allyeojusyong.data.DeadlineRepository
import java.time.LocalDate
import java.time.LocalTime

data class Draft(
    val originalText: String,
    val title: String,
    val date: LocalDate?,
    val time: LocalTime?,
    val summary: String,
    val source: String
)

object AppStore {
    private var repository: DeadlineRepository? = null

    /** 앱 시작 시(MainActivity 또는 AppNavHost에서) 한 번 호출해 Room DB를 연결한다. */
    fun init(context: Context) {
        if (repository == null) {
            val db = AppDatabase.get(context)
            repository = DeadlineRepository(db.deadlineDao())
        }
    }

    val repo: DeadlineRepository
        get() = requireNotNull(repository) { "AppStore.init(context)가 먼저 호출되어야 합니다." }

    // 입력 ~ 결과 확인 사이에 주고받는 임시 값
    var inputText by mutableStateOf("")
    var source by mutableStateOf("붙여넣기")
    var draft by mutableStateOf<Draft?>(null)
    var presetDate: LocalDate? = null

    // 설정 (8단계에서 DataStore로 교체)
    var notifyEnabled by mutableStateOf(true)
    val notifyTimes = mutableStateListOf("1일 전", "3시간 전")

    fun emptyDraft(source: String = "직접") = Draft("", "", null, null, "", source)

    fun startManual() {
        draft = emptyDraft("직접")
    }

    fun clearDraft() {
        draft = null
        inputText = ""
        presetDate = null
    }

    fun fakeExtract(text: String): Draft {
        val today = LocalDate.now()
        val date = Regex("(\\d{1,2})월\\s*(\\d{1,2})일").find(text)?.let { m ->
            runCatching {
                LocalDate.of(today.year, m.groupValues[1].toInt(), m.groupValues[2].toInt())
            }.getOrNull()
        }
        val time = Regex("(\\d{1,2}):(\\d{2})").find(text)?.let { m ->
            runCatching {
                LocalTime.of(m.groupValues[1].toInt(), m.groupValues[2].toInt())
            }.getOrNull()
        }
        val title = text.lines().firstOrNull { it.isNotBlank() }?.trim()?.take(30) ?: ""
        val summary = text.replace("\n", " ").trim().take(60)
        return Draft(text, title, date, time, summary, source)
    }
}
