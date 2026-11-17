package com.example.allyeojusyong.data

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * 화면(ViewModel)은 이 클래스만 사용한다.
 * 지금은 Room만 쓰지만, 나중에 Firestore 동기화는 이 안에만 추가하면 된다.
 */
class DeadlineRepository(private val dao: DeadlineDao) {

    private val zone = ZoneId.of("Asia/Seoul")

    fun observeAll(): Flow<List<Deadline>> = dao.observeAll()

    fun observeMonth(year: Int, month: Int): Flow<List<Deadline>> {
        val first = LocalDate.of(year, month, 1)
        val start = first.atStartOfDay(zone).toInstant().toEpochMilli()
        val end = first.plusMonths(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1
        return dao.observeRange(start, end)
    }

    fun observeById(id: String): Flow<Deadline?> = dao.observeById(id)

    suspend fun save(deadline: Deadline) =
        dao.upsert(deadline.copy(updatedAt = System.currentTimeMillis()))

    suspend fun setDone(id: String, done: Boolean) =
        dao.setDone(id, done, System.currentTimeMillis())

    suspend fun delete(id: String) =
        dao.softDelete(id, System.currentTimeMillis())

    // AI 응답의 dueDate("2026-11-06"), dueTime("17:00" 또는 null) -> epoch millis
    // 시간이 없으면 23:59로 처리
    fun toEpochMillis(dueDate: String, dueTime: String?): Long {
        val date = LocalDate.parse(dueDate)
        val time = dueTime?.let { LocalTime.parse(it) } ?: LocalTime.of(23, 59)
        return LocalDateTime.of(date, time).atZone(zone).toInstant().toEpochMilli()
    }
}