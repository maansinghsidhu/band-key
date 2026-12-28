package com.northfield.bandkey.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ExamAttemptDao {
    @Query("SELECT * FROM exam_attempts ORDER BY timestampEpochMs DESC")
    fun observeAll(): Flow<List<ExamAttemptEntity>>

    @Query("SELECT * FROM exam_attempts ORDER BY timestampEpochMs DESC")
    suspend fun getAll(): List<ExamAttemptEntity>

    @Upsert
    suspend fun upsert(attempt: ExamAttemptEntity): Long

    @Upsert
    suspend fun upsertAll(attempts: List<ExamAttemptEntity>)

    @Query("DELETE FROM exam_attempts WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface SubelementStatDao {
    @Query("SELECT * FROM subelement_stats ORDER BY subelementCode ASC")
    fun observeAll(): Flow<List<SubelementStatEntity>>

    @Query("SELECT * FROM subelement_stats")
    suspend fun getAll(): List<SubelementStatEntity>

    @Query("SELECT * FROM subelement_stats WHERE subelementCode = :code LIMIT 1")
    suspend fun getByCode(code: String): SubelementStatEntity?

    @Upsert
    suspend fun upsert(stat: SubelementStatEntity)

    @Upsert
    suspend fun upsertAll(stats: List<SubelementStatEntity>)
}

@Dao
interface AntennaBuildDao {
    @Query("SELECT * FROM antenna_builds ORDER BY updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<AntennaBuildEntity>>

    @Query("SELECT * FROM antenna_builds ORDER BY updatedAtEpochMs DESC")
    suspend fun getAll(): List<AntennaBuildEntity>

    @Upsert
    suspend fun upsert(build: AntennaBuildEntity): Long

    @Upsert
    suspend fun upsertAll(builds: List<AntennaBuildEntity>)

    @Query("DELETE FROM antenna_builds WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface AiTutorNoteDao {
    @Query("SELECT * FROM ai_tutor_notes ORDER BY createdAtEpochMs DESC")
    fun observeAll(): Flow<List<AiTutorNoteEntity>>

    @Query("SELECT * FROM ai_tutor_notes")
    suspend fun getAll(): List<AiTutorNoteEntity>

    @Query("SELECT * FROM ai_tutor_notes WHERE questionId = :questionId LIMIT 1")
    suspend fun getByQuestionId(questionId: String): AiTutorNoteEntity?

    @Upsert
    suspend fun upsert(note: AiTutorNoteEntity)
}
