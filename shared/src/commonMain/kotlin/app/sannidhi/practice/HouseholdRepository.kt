package app.sannidhi.practice

import app.sannidhi.platform.randomUuid

import app.sannidhi.time.*

import kotlinx.coroutines.flow.Flow

class HouseholdRepository(
    private val dao: HouseholdStore,
    private val practice: PracticeRepository,
) {
    fun people(): Flow<List<Person>> = dao.people()
    fun days(): Flow<List<FamilyDay>> = dao.days()
    fun groups(): Flow<List<ChantGroup>> = dao.groups()

    suspend fun savePerson(person: Person) {
        dao.upsertPerson(person)
    }

    suspend fun saveDay(day: FamilyDay) {
        dao.upsertDay(day)
    }

    suspend fun savePerson(person: Person, days: List<FamilyDay>) {
        dao.upsertPerson(person)
        dao.deleteDaysFor(person.id)
        days.forEach { dao.upsertDay(it) }
    }

    suspend fun deletePerson(id: String) {
        dao.deleteDaysFor(id)
        dao.deletePerson(id)
    }

    suspend fun createGroup(
        name: String,
        displayName: String,
        joinMode: String,
        textId: String,
        unit: String,
        goal: Int,
        days: Int,
        start: LocalDate,
    ): ChantGroup {
        val groupId = randomUuid()
        val sankalpamId = practice.beginJapam(textId, unit, goal, days, start, null, groupId)
        val group = ChantGroup(
            id = sankalpamId,
            sankalpamId = sankalpamId,
            name = name.trim(),
            code = groupCode(),
            joinMode = joinMode,
            people = 1,
            displayName = displayName.trim(),
            startDate = start.toString(),
        )
        dao.upsertGroup(group)
        return group
    }

    suspend fun joinLocal(code: String): ChantGroup? = dao.groupByCode(code.trim())
}
