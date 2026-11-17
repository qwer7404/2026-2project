package com.example.allyeojusyong.ui.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.allyeojusyong.ui.home.SampleItem
import java.time.LocalDate
import java.time.LocalTime

/** AI가 추출한(또는 직접 입력한) 결과. 결과 확인 화면에서 사용자가 고친 뒤 저장한다. */
data class Draft(
    val originalText: String,
    val title: String,
    val date: LocalDate?,
    val time: LocalTime?,
    val summary: String,
    val source: String
)

/**
 * 임시 저장소 (앱을 끄면 사라짐).
 * 다음 단계에서 이 안의 items 를 Room(DeadlineRepository)으로 교체한다.
 */
object AppStore {
    val items = mutableStateListOf<SampleItem>().apply { addAll(samples()) }

    // 입력 ~ 결과 확인 사이에 주고받는 값
    var inputText by mutableStateOf("")
    var source by mutableStateOf("붙여넣기")
    var draft by mutableStateOf<Draft?>(null)
    var presetDate: LocalDate? = null

    // 설정 (다음 단계에서 DataStore로 교체)
    var notifyEnabled by mutableStateOf(true)
    val notifyTimes = mutableStateListOf("1일 전", "3시간 전")

    fun get(id: String): SampleItem? = items.firstOrNull { it.id == id }

    fun add(item: SampleItem) { items.add(item) }

    fun update(id: String, transform: (SampleItem) -> SampleItem) {
        val i = items.indexOfFirst { it.id == id }
        if (i >= 0) items[i] = transform(items[i])
    }

    fun remove(id: String) { items.removeAll { it.id == id } }

    fun emptyDraft(source: String = "직접") = Draft("", "", null, null, "", source)

    fun startManual() {
        draft = emptyDraft("직접")
    }

    fun clearDraft() {
        draft = null
        inputText = ""
        presetDate = null
    }

    /**
     * 임시 추출 규칙 (AI API 연동 전용 대체품).
     * "11월 6일", "17:00" 같은 글자를 정규식으로 찾는다. API 연동 때 교체한다.
     */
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

    private fun samples(): List<SampleItem> {
        val today = LocalDate.now()
        return listOf(
            SampleItem("1", "장학금 신청 마감", today.plusDays(3), LocalTime.of(17, 0), "공유"),
            SampleItem("2", "캡스톤 중간보고서 제출", today, LocalTime.of(23, 30), "붙여넣기"),
            SampleItem("3", "스터디 가이드 작성", today, LocalTime.of(14, 0), "직접"),
            SampleItem("4", "공모전 접수", today.plusDays(5), LocalTime.of(18, 0), "공유"),
            SampleItem("5", "독서 30분 인증", today, LocalTime.of(21, 30), "직접")
        )
    }
}