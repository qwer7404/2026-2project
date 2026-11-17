package com.example.allyeojusyong.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DeadlineDao {

    // HOME-01: 미완료 먼저, 그 안에서 임박순
    @Query("SELECT * FROM deadline WHERE isDeleted = 0 ORDER BY isDone ASC, dueAt ASC")
    fun observeAll(): Flow<List<Deadline>>

    // CAL-01: 날짜 범위 조회
    @Query("SELECT * FROM deadline WHERE isDeleted = 0 AND dueAt BETWEEN :start AND :end ORDER BY dueAt ASC")
    fun observeRange(start: Long, end: Long): Flow<List<Deadline>>

    // DETAIL-01
    @Query("SELECT * FROM deadline WHERE id = :id AND isDeleted = 0")
    fun observeById(id: String): Flow<Deadline?>

    // 저장(INSERT) / 수정(UPDATE) 둘 다 이걸로
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(deadline: Deadline)

    @Query("UPDATE deadline SET isDone = :done, updatedAt = :now WHERE id = :id")
    suspend fun setDone(id: String, done: Boolean, now: Long)

    // 삭제는 표시만 (나중에 동기화용)
    @Query("UPDATE deadline SET isDeleted = 1, updatedAt = :now WHERE id = :id")
    suspend fun softDelete(id: String, now: Long)
}