package app.sannidhi.practice

import android.content.Context
import app.sannidhi.data.local.SannidhiDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AndroidPracticeBundle(context: Context) {
    private val database = SannidhiDatabase.create(context.applicationContext)
    val practice = PracticeRepository(RoomPracticeStore(database.practiceDao()))
    val household = HouseholdRepository(RoomHouseholdStore(database.householdDao()), practice)

    fun clearAll() {
        database.clearAllTables()
    }
}

private class RoomPracticeStore(private val dao: PracticeRoomDao) : PracticeStore {
    override fun activeJapams(): Flow<List<Sankalpam>> = dao.activeJapams().map { rows -> rows.map { it.toModel() } }
    override suspend fun activeJapamsNow(): List<Sankalpam> = dao.activeJapamsNow().map { it.toModel() }
    override fun completed(): Flow<List<Sankalpam>> = dao.completed().map { rows -> rows.map { it.toModel() } }
    override fun observe(id: String): Flow<Sankalpam?> = dao.observe(id).map { it?.toModel() }
    override suspend fun sankalpam(id: String): Sankalpam? = dao.sankalpam(id)?.toModel()
    override suspend fun insertSankalpam(row: Sankalpam) = dao.insertSankalpam(row.toEntity())
    override suspend fun updatePlan(id: String, goal: Int, days: Int) = dao.updatePlan(id, goal, days)
    override suspend fun markCompleted(id: String, at: String) = dao.markCompleted(id, at)
    override suspend fun noteGoal(id: String) = dao.noteGoal(id)
    override suspend fun insertEntry(entry: PracticeEntry) = dao.insertEntry(entry.toEntity())
    override suspend fun entry(id: String): PracticeEntry? = dao.entry(id)?.toModel()
    override suspend fun updateEntryCount(id: String, count: Int, at: Long) = dao.updateEntryCount(id, count, at)
    override fun totals(): Flow<List<CountTotal>> = dao.totals()
    override fun total(id: String): Flow<Int> = dao.total(id)
    override fun dayTotal(id: String, date: String): Flow<Int> = dao.dayTotal(id, date)
    override fun monthEntries(id: String, prefix: String): Flow<List<PracticeEntry>> =
        dao.monthEntries(id, prefix).map { rows -> rows.map { it.toModel() } }
}

private class RoomHouseholdStore(private val dao: HouseholdRoomDao) : HouseholdStore {
    override fun people(): Flow<List<Person>> = dao.people().map { rows -> rows.map { it.toModel() } }
    override fun days(): Flow<List<FamilyDay>> = dao.days().map { rows -> rows.map { it.toModel() } }
    override fun groups(): Flow<List<ChantGroup>> = dao.groups().map { rows -> rows.map { it.toModel() } }
    override suspend fun upsertPerson(person: Person) = dao.upsertPerson(person.toEntity())
    override suspend fun upsertDay(day: FamilyDay) = dao.upsertDay(day.toEntity())
    override suspend fun deleteDaysFor(personId: String) = dao.deleteDaysFor(personId)
    override suspend fun deletePerson(id: String) = dao.deletePerson(id)
    override suspend fun upsertGroup(group: ChantGroup) = dao.upsertGroup(group.toEntity())
    override suspend fun groupByCode(code: String): ChantGroup? = dao.groupByCode(code)?.toModel()
}

private fun SankalpamEntity.toModel() = Sankalpam(
    id, kind, textId, unit, goal, days, startDate, reason, status, completedAt, groupId, goalNoted,
)

private fun Sankalpam.toEntity() = SankalpamEntity(
    id, kind, textId, unit, goal, days, startDate, reason, status, completedAt, groupId, goalNoted,
)

private fun PracticeEntryEntity.toModel() = PracticeEntry(
    id, sankalpamId, count, unit, source, localDate, createdAt, sentToGroup,
)

private fun PracticeEntry.toEntity() = PracticeEntryEntity(
    id, sankalpamId, count, unit, source, localDate, createdAt, sentToGroup,
)

private fun PersonEntity.toModel() = Person(
    id, name, relation, birthDate, birthTime, timeKnown, placeId, nakshatra, rashi,
    age, pada, tithiNo, placeName, lat, lon, tz, engineVersion, sunRashi, nearEdge,
)

private fun Person.toEntity() = PersonEntity(
    id, name, relation, birthDate, birthTime, timeKnown, placeId, nakshatra, rashi,
    age, pada, tithiNo, placeName, lat, lon, tz, engineVersion, sunRashi, nearEdge,
)

private fun FamilyDayEntity.toModel() = FamilyDay(id, personId, kind, date, byStar, remind, time)

private fun FamilyDay.toEntity() = FamilyDayEntity(id, personId, kind, date, byStar, remind, time)

private fun ChantGroupEntity.toModel() = ChantGroup(
    id, sankalpamId, name, code, joinMode, people, displayName, startDate,
)

private fun ChantGroup.toEntity() = ChantGroupEntity(
    id, sankalpamId, name, code, joinMode, people, displayName, startDate,
)
