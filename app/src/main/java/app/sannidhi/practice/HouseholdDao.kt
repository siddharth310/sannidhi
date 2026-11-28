package app.sannidhi.practice

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HouseholdDao {
    @Query("SELECT * FROM person ORDER BY name")
    fun people(): Flow<List<Person>>

    @Query("SELECT * FROM family_day")
    fun days(): Flow<List<FamilyDay>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPerson(person: Person)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDay(day: FamilyDay)

    @Query("DELETE FROM family_day WHERE personId = :personId")
    suspend fun deleteDaysFor(personId: String)

    @Query("DELETE FROM person WHERE id = :id")
    suspend fun deletePerson(id: String)

    @Query("DELETE FROM family_day WHERE id = :id")
    suspend fun deleteDay(id: String)

    @Query("SELECT * FROM chant_group ORDER BY startDate DESC")
    fun groups(): Flow<List<ChantGroup>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGroup(group: ChantGroup)

    @Query("SELECT * FROM chant_group WHERE code = :code LIMIT 1")
    suspend fun groupByCode(code: String): ChantGroup?
}
