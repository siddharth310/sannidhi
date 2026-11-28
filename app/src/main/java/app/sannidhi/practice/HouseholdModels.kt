package app.sannidhi.practice

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "person")
data class Person(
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
data class FamilyDay(
    @PrimaryKey val id: String,
    val personId: String,
    val kind: String,
    val date: String,
    val byStar: Boolean = false,
    val remind: String = "three",
    val time: String = "",
)

@Entity(tableName = "chant_group")
data class ChantGroup(
    @PrimaryKey val id: String,
    val sankalpamId: String,
    val name: String,
    val code: String,
    val joinMode: String,
    val people: Int = 1,
    val displayName: String = "",
    val startDate: String,
)
