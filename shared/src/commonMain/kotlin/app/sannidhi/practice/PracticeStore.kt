package app.sannidhi.practice

import kotlinx.coroutines.flow.Flow

interface PracticeStore {
    fun activeJapams(): Flow<List<Sankalpam>>
    suspend fun activeJapamsNow(): List<Sankalpam>
    fun completed(): Flow<List<Sankalpam>>
    fun observe(id: String): Flow<Sankalpam?>
    suspend fun sankalpam(id: String): Sankalpam?
    suspend fun insertSankalpam(row: Sankalpam)
    suspend fun updatePlan(id: String, goal: Int, days: Int)
    suspend fun markCompleted(id: String, at: String)
    suspend fun noteGoal(id: String)
    suspend fun insertEntry(entry: PracticeEntry)
    suspend fun entry(id: String): PracticeEntry?
    suspend fun updateEntryCount(id: String, count: Int, at: Long)
    fun totals(): Flow<List<CountTotal>>
    fun total(id: String): Flow<Int>
    fun dayTotal(id: String, date: String): Flow<Int>
    fun monthEntries(id: String, prefix: String): Flow<List<PracticeEntry>>
}

interface HouseholdStore {
    fun people(): Flow<List<Person>>
    fun days(): Flow<List<FamilyDay>>
    fun groups(): Flow<List<ChantGroup>>
    suspend fun upsertPerson(person: Person)
    suspend fun upsertDay(day: FamilyDay)
    suspend fun deleteDaysFor(personId: String)
    suspend fun deletePerson(id: String)
    suspend fun upsertGroup(group: ChantGroup)
    suspend fun groupByCode(code: String): ChantGroup?
}
