package app.sannidhi.practice

import kotlinx.serialization.Serializable

@Serializable
data class Person(
    val id: String,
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

@Serializable
data class FamilyDay(
    val id: String,
    val personId: String,
    val kind: String,
    val date: String,
    val byStar: Boolean = false,
    val remind: String = "three",
    val time: String = "",
)

@Serializable
data class ChantGroup(
    val id: String,
    val sankalpamId: String,
    val name: String,
    val code: String,
    val joinMode: String,
    val people: Int = 1,
    val displayName: String = "",
    val startDate: String,
)
