package com.dessalines.habitmaker.db.utils

import com.dessalines.habitmaker.db.AppSettings
import com.dessalines.habitmaker.db.Habit
import java.time.Duration
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt
import kotlin.math.roundToLong

data class Streak(
    val begin: LocalDate,
    val end: LocalDate,
)

/**
 * Gives the length of a streak.
 */
fun Streak.duration(frequency: HabitFrequency): Long =
    Duration
        .between(
            this.begin.atStartOfDay(),
            this.end.atStartOfDay(),
        ).toDays()
        .plus(1)
        .div(frequency.toDays())

/**
 * Gives the length of the current streak.
 */
fun todayStreak(
    frequency: HabitFrequency,
    timesPerFrequency: Int,
    lastStreak: Streak?,
): Long {
    val intervalDays = LocalDate.now().minusDays(frequency.intervalDays(timesPerFrequency).roundToLong())
    val todayStreak =
        lastStreak?.let {
            if (it.end >= intervalDays) {
                it.duration(frequency)
            } else {
                0
            }
        } ?: 0
//    println("$TAG graceDay: $graceDay")
//    println("$TAG todayStreak: ${todayStreak}")

    return todayStreak
}

fun calculateStreaks(
    frequency: HabitFrequency,
    timesPerFrequency: Int,
    dates: List<LocalDate>,
): List<Streak> {
    val sortedDates = dates.sortedDescending()

    if (sortedDates.isEmpty()) {
        return emptyList()
    }

    var begin = sortedDates[0]
    var end = sortedDates[0]

    val daysToSubtract = frequency.intervalDays(timesPerFrequency)

    val streaks = mutableListOf<Streak>()
    for (i in 1 until sortedDates.size) {
        val current = sortedDates[i]
        if (current >= begin.minusDays(daysToSubtract.roundToLong())) {
            begin = current
        } else {
            streaks.add(Streak(begin, end))
            begin = current
            end = current
        }
    }
    streaks.add(Streak(begin, end))
    streaks.reverse()
//    val streaksDebug = streaks.joinToString { "${it.begin} - ${it.end}" }
//    println("$TAG $streaksDebug")

    return streaks
}

/**
 * Get a bonus points for each day that the streak is long.
 *
 * Called nth triangle number:
 * https://math.stackexchange.com/a/593320
 */
fun calculatePoints(
    frequency: HabitFrequency,
    streaks: List<Streak>,
): Long {
    var points = 0L

    streaks.forEach {
        val duration = it.duration(frequency)
        points += duration.nthTriangle()
    }
    return points
}

fun Long.nthTriangle() = (this * this + this) / 2

/**
 * The percent complete score. % of completed dates / the intended completion count
 *
 * Calculated using the # of times you've done it out of the past completed count.
 */
fun calculateScore(
    dates: List<LocalDate>,
    completedCount: Int,
): Int {
    val score = minOf(100, dates.count().times(100).div(completedCount))

    return score
}

/**
 * Calculates the urgency for a habit.
 * This is 100 * missed days / repeat interval days
 */
fun calculateUrgency(
    lastCompletedTime: Long,
    frequency: HabitFrequency,
    timesPerFrequency: Int,
): Int {
    val intervalDays = frequency.intervalDays(timesPerFrequency)
    val missedDays =
        if (lastCompletedTime == 0L) {
            0
        } else {
            lastCompletedTime.epochMillisToLocalDate().until(LocalDate.now(), ChronoUnit.DAYS)
        }
    val urgency = 100.times(missedDays).div(intervalDays).roundToInt()

//    println("$TAG lastCompleted: $lastCompletedTime")
//    println("$TAG Missed days: $missedDays")
//    println("$TAG interval days: $intervalDays")
//    println("$TAG urgency: $urgency")

    return urgency
}

fun isCompletedCurrentCycle(habit: Habit): Boolean {
    val frequency = HabitFrequency.entries[habit.frequency]
    val graceDay = LocalDate.now().minusDays(frequency.intervalDays(habit.timesPerFrequency).roundToLong())

    // Use the last virtual completed time
    val lastDate = habit.lastCompletedTime.epochMillisToLocalDate()
    return lastDate >= graceDay
}

/**
 * Determines whether a habit is completed today or not.
 */
fun isCompletedToday(lastCompletedTime: Long) = lastCompletedTime == LocalDate.now().toEpochMillis()

fun filterAndSortHabits(
    habits: List<Habit>,
    settings: AppSettings?,
): List<Habit> {
    val tmp = habits.toMutableList()

    // Hide completed today
    if ((settings?.hideCompleted ?: 0).toBool()) {
        tmp.removeAll { isCompletedToday(it.lastCompletedTime) }
    }

    // Hide archived
    if ((settings?.hideArchived ?: 0).toBool()) {
        tmp.removeAll { it.archived.toBool() }
    }

    // Sorting
    val sortSetting = HabitSort.entries[settings?.sort ?: 0]
    when (sortSetting) {
        HabitSort.Name -> {
            tmp.sortBy { it.name }
        }

        HabitSort.Points -> {
            tmp.sortBy { it.points }
        }

        HabitSort.Score -> {
            tmp.sortWith(compareBy({ it.score }, { it.points }))
        }

        HabitSort.Streak -> {
            tmp.sortWith(compareBy({ it.streak }, { it.points }))
        }

        HabitSort.Urgency -> {
            tmp.sortWith(compareBy({ it.urgency }, { it.points }))
        }

        HabitSort.Status -> {
            tmp.sortWith(
                compareBy({ isCompletedCurrentCycle(it) }, { it.points }),
            )
        }

        HabitSort.DateCreated -> {
            tmp.sortBy { it.id }
        }
    }
    val sortOrder = HabitSortOrder.entries[settings?.sortOrder ?: 0]
    if (sortOrder == HabitSortOrder.Descending) {
        tmp.reverse()
    }

    return tmp
}
