package app.sannidhi.practice

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "sankalpam")
data class SankalpamEntity(
    @PrimaryKey val id: String,
    val kind: String,
    val textId: String,
    val unit: String,
    val goal: Int,
    val days: Int,
    val startDate: String,
    val reason: String? = null,
    val status: String,
    val completedAt: String? = null,
    val groupId: String? = null,
    val goalNoted: Boolean = false,
)

@Entity(
    tableName = "practice_entry",
    indices = [Index("sankalpamId"), Index("localDate")],
)
data class PracticeEntryEntity(
    @PrimaryKey val id: String,
    val sankalpamId: String,
    val count: Int,
    val unit: String,
    val source: String,
    val localDate: String,
    val createdAt: Long,
    val sentToGroup: Boolean = false,
)

@Entity(tableName = "person")
data class PersonEntity(
    @PrimaryKey val id: String,
    val name: String,
    val relation: String,
    val birthDate: String = "",
    val birthTime: String = "",
    val timeKnown: Boolean = false,
    val placeId: String = "",
    val nakshatra: Int = 0,
    val rashi: Int = 0,
    val age: String = "adult",
    val pada: Int = 0,
    val tithiNo: Int = 0,
    val placeName: String = "",
    val lat: Double = 0.0,
    val lon: Double = 0.0,
    val tz: String = "",
    val engineVersion: String = "",
    val sunRashi: Int = 0,
    val nearEdge: Boolean = false,
)

@Entity(tableName = "family_day", indices = [Index("personId")])
data class FamilyDayEntity(
    @PrimaryKey val id: String,
    val personId: String,
    val kind: String,
    val date: String,
    val byStar: Boolean = false,
    val remind: String = "three",
    val time: String = "",
)

@Entity(tableName = "chant_group")
data class ChantGroupEntity(
    @PrimaryKey val id: String,
    val sankalpamId: String,
    val name: String,
    val code: String,
    val joinMode: String,
    val people: Int = 1,
    val displayName: String = "",
    val startDate: String,
)
