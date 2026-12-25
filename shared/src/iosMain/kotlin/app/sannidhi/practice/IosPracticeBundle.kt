@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlinx.cinterop.BetaInteropApi::class)

package app.sannidhi.practice

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.NSUserDomainMask
import platform.Foundation.NSURL
import platform.Foundation.create
import platform.Foundation.stringWithContentsOfFile
import platform.Foundation.writeToFile

class IosPracticeBundle {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val file = documentsFile()
    private val bag = MutableStateFlow(load())

    val practice = PracticeRepository(Store(bag, ::save))
    val household = HouseholdRepository(House(bag, ::save), practice)

    fun clear() {
        bag.value = Bag()
        save(bag.value)
    }

    private fun load(): Bag {
        val raw = NSString.stringWithContentsOfFile(file, encoding = NSUTF8StringEncoding, error = null)?.toString()
            ?: return Bag()
        return runCatching { json.decodeFromString<Bag>(raw) }.getOrDefault(Bag())
    }

    private fun save(value: Bag) {
        NSString.create(string = json.encodeToString(value))
            ?.writeToFile(file, atomically = true, encoding = NSUTF8StringEncoding, error = null)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun documentsFile(): String {
        val urls = NSFileManager.defaultManager.URLsForDirectory(NSDocumentDirectory, NSUserDomainMask)
        val url = urls.firstOrNull() as? NSURL
        val dir = url?.path ?: NSFileManager.defaultManager.currentDirectoryPath
        return "$dir/sannidhi-practice.json"
    }

    @Serializable
    data class Bag(
        val sankalpams: List<Sankalpam> = emptyList(),
        val entries: List<PracticeEntry> = emptyList(),
        val people: List<Person> = emptyList(),
        val days: List<FamilyDay> = emptyList(),
        val groups: List<ChantGroup> = emptyList(),
    )

    private class Store(
        private val bag: MutableStateFlow<Bag>,
        private val save: (Bag) -> Unit,
    ) : PracticeStore {
        override fun activeJapams(): Flow<List<Sankalpam>> = bag.map { it.sankalpams.filter { row -> row.status == "active" } }
        override suspend fun activeJapamsNow(): List<Sankalpam> = bag.value.sankalpams.filter { it.status == "active" }
        override fun completed(): Flow<List<Sankalpam>> = bag.map { it.sankalpams.filter { row -> row.status == "completed" } }
        override fun observe(id: String): Flow<Sankalpam?> = bag.map { it.sankalpams.firstOrNull { row -> row.id == id } }
        override suspend fun sankalpam(id: String): Sankalpam? = bag.value.sankalpams.firstOrNull { it.id == id }
        override suspend fun insertSankalpam(row: Sankalpam) = edit { it.copy(sankalpams = it.sankalpams + row) }
        override suspend fun updatePlan(id: String, goal: Int, days: Int) = edit { stored ->
            stored.copy(sankalpams = stored.sankalpams.map { if (it.id == id) it.copy(goal = goal, days = days) else it })
        }
        override suspend fun markCompleted(id: String, at: String) = edit { stored ->
            stored.copy(
                sankalpams = stored.sankalpams.map {
                    if (it.id == id) it.copy(status = "completed", completedAt = at) else it
                },
            )
        }
        override suspend fun noteGoal(id: String) = edit { stored ->
            stored.copy(sankalpams = stored.sankalpams.map { if (it.id == id) it.copy(goalNoted = true) else it })
        }
        override suspend fun insertEntry(entry: PracticeEntry) = edit { it.copy(entries = it.entries + entry) }
        override suspend fun entry(id: String): PracticeEntry? = bag.value.entries.firstOrNull { it.id == id }
        override suspend fun updateEntryCount(id: String, count: Int, at: Long) = edit { stored ->
            stored.copy(entries = stored.entries.map { if (it.id == id) it.copy(count = count, createdAt = at) else it })
        }
        override fun totals(): Flow<List<CountTotal>> = bag.map { stored ->
            stored.entries.groupBy { it.sankalpamId }.map { (id, rows) -> CountTotal(id, rows.sumOf { it.count }) }
        }
        override fun total(id: String): Flow<Int> = bag.map { it.entries.filter { row -> row.sankalpamId == id }.sumOf { row -> row.count } }
        override fun dayTotal(id: String, date: String): Flow<Int> = bag.map {
            it.entries.filter { row -> row.sankalpamId == id && row.localDate == date }.sumOf { row -> row.count }
        }
        override fun monthEntries(id: String, prefix: String): Flow<List<PracticeEntry>> = bag.map {
            it.entries.filter { row -> row.sankalpamId == id && row.localDate.startsWith(prefix) }
        }

        private fun edit(change: (Bag) -> Bag) {
            val next = change(bag.value)
            bag.value = next
            save(next)
        }
    }

    private class House(
        private val bag: MutableStateFlow<Bag>,
        private val save: (Bag) -> Unit,
    ) : HouseholdStore {
        override fun people(): Flow<List<Person>> = bag.map { it.people }
        override fun days(): Flow<List<FamilyDay>> = bag.map { it.days }
        override fun groups(): Flow<List<ChantGroup>> = bag.map { it.groups }
        override suspend fun upsertPerson(person: Person) = edit { stored ->
            stored.copy(people = stored.people.filterNot { it.id == person.id } + person)
        }
        override suspend fun upsertDay(day: FamilyDay) = edit { stored ->
            stored.copy(days = stored.days.filterNot { it.id == day.id } + day)
        }
        override suspend fun deleteDaysFor(personId: String) = edit { stored ->
            stored.copy(days = stored.days.filterNot { it.personId == personId })
        }
        override suspend fun deletePerson(id: String) = edit { stored ->
            stored.copy(people = stored.people.filterNot { it.id == id }, days = stored.days.filterNot { it.personId == id })
        }
        override suspend fun upsertGroup(group: ChantGroup) = edit { stored ->
            stored.copy(groups = stored.groups.filterNot { it.id == group.id } + group)
        }
        override suspend fun groupByCode(code: String): ChantGroup? = bag.value.groups.firstOrNull { it.code == code }

        private fun edit(change: (Bag) -> Bag) {
            val next = change(bag.value)
            bag.value = next
            save(next)
        }
    }
}
