package com.dessalines.habitmaker.db.utils

import com.dessalines.habitmaker.db.HabitCheckDelete
import com.dessalines.habitmaker.db.HabitCheckInsert
import com.dessalines.habitmaker.db.HabitInsert
import com.dessalines.habitmaker.db.HabitRepository
import com.dessalines.habitmaker.db.HabitUpdateStats
import kotlinx.serialization.Serializable

fun Int.toBool() = this == 1

fun Boolean.toInt() = this.compareTo(false)

const val TAG = "com.habitmaker.db"

enum class HabitFrequency {
    Daily,
    Weekly,
    Monthly,
    Yearly,
}

enum class HabitSort {
    Streak,
    Points,
    Score,

    /**
     * Whether its completed or not.
     */
    Status,
    DateCreated,
    Name,
}

enum class HabitSortOrder {
    Descending,
    Ascending,
}

fun HabitFrequency.toDays() =
    when (this) {
        HabitFrequency.Daily -> 1
        HabitFrequency.Weekly -> 7
        HabitFrequency.Monthly -> 28
        HabitFrequency.Yearly -> 365
    }

fun HabitFrequency.graceDays(timesPerFrequency: Int) = Math.ceil(this.toDays().toDouble() / timesPerFrequency).toInt()

@Serializable
data class BulkInsert(
    val habitInserts: List<Pair<HabitInsert, HabitUpdateStats>>,
    val checkInserts: List<HabitCheckInsert>,
)

@Serializable
data class HabitCheckInsertAndStatsUpdate(
    val check: HabitCheckInsert,
    val stats: HabitUpdateStats,
)

@Serializable
data class HabitCheckDeleteAndStatsUpdate(
    val check: HabitCheckDelete,
    val stats: HabitUpdateStats,
)
