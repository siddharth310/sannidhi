package app.sannidhi.calendar

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TtdTithi(
    val name: String? = null,
    val end: String? = null,
)

@Serializable
data class TtdNakshatra(
    val name: String? = null,
    val end: String? = null,
    val next: String? = null,
)

@Serializable
data class TtdVarjyam(
    val start: String? = null,
    val end: String? = null,
)

@Serializable
data class TtdDay(
    val date: String,
    val weekday: String,
    val tithi: TtdTithi = TtdTithi(),
    val nakshatra: TtdNakshatra = TtdNakshatra(),
    val yoga: String? = null,
    val karana: String? = null,
    val varjyam: TtdVarjyam? = null,
    @SerialName("source_page") val sourcePage: Int? = null,
    @SerialName("needs_verification") val needsVerification: Boolean = true,
)

@Serializable
data class TtdDaysPack(
    val source: String = "",
    val from: String = "",
    val to: String = "",
    val days: List<TtdDay> = emptyList(),
)

@Serializable
data class TtdClockSpan(
    val start: String? = null,
    val end: String? = null,
)

@Serializable
data class TtdKeptAsideWeekday(
    val weekday: String,
    @SerialName("name_te") val nameTe: String = "",
    val rahu: TtdClockSpan = TtdClockSpan(),
    val yamagandam: TtdClockSpan = TtdClockSpan(),
    val gulika: TtdClockSpan = TtdClockSpan(),
)

@Serializable
data class TtdKeptAsidePack(
    @SerialName("source_page") val sourcePage: Int = 83,
    val unit: String? = null,
    @SerialName("unit_verified") val unitVerified: Boolean = false,
    @SerialName("needs_verification") val needsVerification: Boolean = true,
    val weekdays: List<TtdKeptAsideWeekday> = emptyList(),
)

@Serializable
data class TtdMuhurtaRule(
    val id: String,
    @SerialName("purpose_te") val purposeTe: String = "",
    val tithis: List<Int> = emptyList(),
    val weekdays: List<String> = emptyList(),
    val nakshatras: List<String>? = null,
    @SerialName("source_page") val sourcePage: Int = 52,
    @SerialName("needs_verification") val needsVerification: Boolean = true,
)

@Serializable
data class TtdMuhurtaPack(
    @SerialName("source_page") val sourcePage: Int = 52,
    @SerialName("needs_verification") val needsVerification: Boolean = true,
    val rules: List<TtdMuhurtaRule> = emptyList(),
)

data class TtdNakshatraSpan(
    val name: String?,
    val from: String?,
    val to: String?,
)
