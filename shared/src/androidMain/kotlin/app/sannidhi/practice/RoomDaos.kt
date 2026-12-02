package app.sannidhi.practice

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PracticeRoomDao {
    @Query(
        """
        SELECT sankalpam.* FROM sankalpam
        LEFT JOIN (
            SELECT sankalpamId AS sid, MAX(createdAt) AS lastAt
            FROM practice_entry GROUP BY sankalpamId
        ) recent ON recent.sid = sankalpam.id
        WHERE sankalpam.status = 'active' AND sankalpam.kind = 'japam'
        ORDER BY COALESCE(recent.lastAt, 0) DESC, sankalpam.startDate DESC
        """,
    )
    fun activeJapams(): Flow<List<SankalpamEntity>>

    @Query("SELECT * FROM sankalpam WHERE status = 'active' AND kind = 'japam'")
    suspend fun activeJapamsNow(): List<SankalpamEntity>

    @Query("SELECT * FROM sankalpam WHERE status = 'completed' ORDER BY completedAt DESC, id DESC")
    fun completed(): Flow<List<SankalpamEntity>>

    @Query("SELECT * FROM sankalpam WHERE id = :id")
    fun observe(id: String): Flow<SankalpamEntity?>

    @Query("SELECT * FROM sankalpam WHERE id = :id")
    suspend fun sankalpam(id: String): SankalpamEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSankalpam(row: SankalpamEntity)

    @Query("UPDATE sankalpam SET goal = :goal, days = :days WHERE id = :id")
    suspend fun updatePlan(id: String, goal: Int, days: Int)

    @Query("UPDATE sankalpam SET status = 'completed', completedAt = :at WHERE id = :id")
    suspend fun markCompleted(id: String, at: String)

    @Query("UPDATE sankalpam SET goalNoted = 1 WHERE id = :id")
    suspend fun noteGoal(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: PracticeEntryEntity)

    @Query("SELECT * FROM practice_entry WHERE id = :id")
    suspend fun entry(id: String): PracticeEntryEntity?

    @Query("UPDATE practice_entry SET count = :count, createdAt = :at WHERE id = :id")
    suspend fun updateEntryCount(id: String, count: Int, at: Long)

    @Query("SELECT sankalpamId, SUM(count) AS total FROM practice_entry GROUP BY sankalpamId")
    fun totals(): Flow<List<CountTotal>>

    @Query("SELECT COALESCE(SUM(count), 0) FROM practice_entry WHERE sankalpamId = :id")
    fun total(id: String): Flow<Int>

    @Query("SELECT COALESCE(SUM(count), 0) FROM practice_entry WHERE sankalpamId = :id")
    suspend fun totalNow(id: String): Int

    @Query("SELECT COALESCE(SUM(count), 0) FROM practice_entry WHERE sankalpamId = :id AND localDate = :date")
    fun dayTotal(id: String, date: String): Flow<Int>

    @Query(
        """
        SELECT * FROM practice_entry
        WHERE sankalpamId = :id AND localDate LIKE :prefix || '%'
        ORDER BY localDate DESC, createdAt DESC
        """,
    )
    fun monthEntries(id: String, prefix: String): Flow<List<PracticeEntryEntity>>
}

@Dao
interface HouseholdRoomDao {
    @Query("SELECT * FROM person ORDER BY name")
    fun people(): Flow<List<PersonEntity>>

    @Query("SELECT * FROM family_day")
    fun days(): Flow<List<FamilyDayEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPerson(person: PersonEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDay(day: FamilyDayEntity)

    @Query("DELETE FROM family_day WHERE personId = :personId")
    suspend fun deleteDaysFor(personId: String)

    @Query("DELETE FROM person WHERE id = :id")
    suspend fun deletePerson(id: String)

    @Query("DELETE FROM family_day WHERE id = :id")
    suspend fun deleteDay(id: String)

    @Query("SELECT * FROM chant_group ORDER BY startDate DESC")
    fun groups(): Flow<List<ChantGroupEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGroup(group: ChantGroupEntity)

    @Query("SELECT * FROM chant_group WHERE code = :code LIMIT 1")
    suspend fun groupByCode(code: String): ChantGroupEntity?
}
