package com.dessalines.habitmaker.ui.components.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.SportsScore
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dessalines.habitmaker.R
import com.dessalines.habitmaker.db.AppSettings
import com.dessalines.habitmaker.db.Habit
import com.dessalines.habitmaker.db.sampleAppSettings
import com.dessalines.habitmaker.db.sampleHabit
import com.dessalines.habitmaker.db.utils.HabitFrequency
import com.dessalines.habitmaker.db.utils.HabitSort
import com.dessalines.habitmaker.db.utils.HabitSortOrder
import com.dessalines.habitmaker.db.utils.toBool
import com.dessalines.habitmaker.utils.HabitStatus
import com.dessalines.prettyFormat

@Composable
fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
) = Text(
    text = title,
    style = MaterialTheme.typography.labelMedium,
    modifier = modifier,
)

@Composable
fun SectionProgress(
    completed: Int,
    total: Int,
) {
    val progress = completed.toFloat() / total.toFloat()

    val textColor =
        if (progress == 1.0f) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outline
        }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(32.dp),
    ) {
        CircularProgressIndicator(
            progress = { progress },
            color = textColor,
        )
        Text(
            text = completed.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
        )
    }
}

@Composable
fun Modifier.textFieldBorder(): Modifier =
    this then
        Modifier.border(
            width = OutlinedTextFieldDefaults.UnfocusedBorderThickness,
            color = OutlinedTextFieldDefaults.colors().unfocusedIndicatorColor,
            shape = OutlinedTextFieldDefaults.shape,
        )

@Composable
fun InfoPill(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    borderColor: Color? = MaterialTheme.colorScheme.outlineVariant,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape, // Creates fully rounded pill ends
        color = containerColor,
        contentColor = contentColor,
        border = borderColor?.let { BorderStroke(1.dp, it) },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun HabitInfoChip(
    text: String,
    icon: ImageVector?,
    habitStatus: HabitStatus = HabitStatus.Normal,
) {
    val [containerColor, labelColor] =
        when (habitStatus) {
            HabitStatus.Normal -> Pair(Color.Transparent, AssistChipDefaults.assistChipColors().labelColor)
            HabitStatus.Silver -> Pair(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
            HabitStatus.Gold -> Pair(MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
            HabitStatus.Platinum -> Pair(MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer)
        }

    InfoPill(
        icon = icon,
        text = text,
        containerColor = containerColor,
        contentColor = labelColor,
    )
}

@Composable
fun HabitChipsFlowRow(
    habit: Habit,
    settings: AppSettings?,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(EXTRA_SMALL_PADDING),
        verticalArrangement = Arrangement.spacedBy(EXTRA_SMALL_PADDING),
        modifier = modifier,
    ) {
        if (habit.context?.isNotBlank() == true) {
            HabitInfoChip(
                text = habit.context ?: "",
                icon = Icons.Default.Schedule,
            )
        }
        HabitStreakInfoChip(
            streak = habit.streak,
            frequency = habit.frequency,
            settings = settings,
        )
        HabitUrgencyInfoChip(
            urgency = habit.urgency,
            settings = settings,
        )
        HabitDaysCompletedInfoChip(
            completed = habit.completed,
            taskType = TasksDaysOrToday.Days,
            settings = settings,
        )
        HabitPointsInfoChip(
            points = habit.points,
            settings = settings,
        )
        HabitScoreInfoChip(
            score = habit.score,
            settings = settings,
        )
    }
}

@Composable
fun HabitStreakInfoChip(
    streak: Int,
    frequency: Int,
    settings: AppSettings?,
) {
    if (!(settings?.hideStreakOnHome ?: 0).toBool()) {
        val freq = HabitFrequency.entries[frequency]
        // Streak has special colors
        val habitStatus = habitStatusFromCount(streak)
        val text =
            if (!(settings?.hideChipDescriptions ?: 0).toBool()) {
                stringResource(
                    when (freq) {
                        HabitFrequency.Daily -> R.string.x_day_streak
                        HabitFrequency.Weekly -> R.string.x_week_streak
                        HabitFrequency.Monthly -> R.string.x_month_streak
                        HabitFrequency.Yearly -> R.string.x_year_streak
                    },
                    prettyFormat(streak),
                )
            } else {
                prettyFormat(streak)
            }
        HabitInfoChip(
            text = text,
            habitStatus = habitStatus,
            icon = Icons.AutoMirrored.Default.ShowChart,
        )
    }
}

enum class TasksDaysOrToday {
    Tasks,
    Days,
    Today,
}

@Composable
fun HabitDaysCompletedInfoChip(
    completed: Int,
    taskType: TasksDaysOrToday,
    showHabitStatus: Boolean = false,
    settings: AppSettings?,
) {
    val habitStatus =
        if (showHabitStatus) {
            habitStatusFromCount(completed)
        } else {
            HabitStatus.Normal
        }

    val [countString, icon] =
        when (taskType) {
            TasksDaysOrToday.Tasks -> {
                Pair(R.string.x_tasks_completed, Icons.Default.Check)
            }

            TasksDaysOrToday.Days -> {
                Pair(R.string.x_days_completed, Icons.Default.Check)
            }

            TasksDaysOrToday.Today -> {
                Pair(R.string.x_completed_today, Icons.Default.Today)
            }
        }

    if (!(settings?.hideDaysCompletedOnHome ?: 0).toBool()) {
        val text =
            if (!(settings?.hideChipDescriptions ?: 0).toBool()) {
                stringResource(
                    countString,
                    prettyFormat(completed),
                )
            } else {
                prettyFormat(completed)
            }

        HabitInfoChip(
            text = text,
            icon = icon,
            habitStatus = habitStatus,
        )
    }
}

@Composable
fun HabitScoreInfoChip(
    score: Int,
    settings: AppSettings?,
) {
    if (!(settings?.hideScoreOnHome ?: 0).toBool()) {
        val text =
            if (!(settings?.hideChipDescriptions ?: 0).toBool()) {
                stringResource(
                    R.string.x_percent_complete,
                    score.toString(),
                )
            } else {
                "$score%"
            }

        HabitInfoChip(
            text = text,
            icon = Icons.Outlined.SportsScore,
        )
    }
}

fun habitStatusFromCount(count: Int) =
    when (count) {
        in 0..3 -> HabitStatus.Normal
        in 4..7 -> HabitStatus.Silver
        in 8..21 -> HabitStatus.Gold
        in 22..500 -> HabitStatus.Platinum
        else -> HabitStatus.Normal
    }

fun habitStatusFromUrgency(urgency: Int) =
    when (urgency) {
        in 0..99 -> HabitStatus.Normal
        in 100..300 -> HabitStatus.Silver
        in 301..600 -> HabitStatus.Gold
        else -> HabitStatus.Platinum
    }

@Composable
fun HabitUrgencyInfoChip(
    urgency: Int,
    settings: AppSettings?,
) {
    if (!(settings?.hideUrgencyOnHome ?: 0).toBool()) {
        val text =
            if (!(settings?.hideChipDescriptions ?: 0).toBool()) {
                stringResource(
                    R.string.x_percent_urgent,
                    urgency.toString(),
                )
            } else {
                "$urgency%"
            }
        val habitStatus = habitStatusFromUrgency(urgency)
        HabitInfoChip(
            text = text,
            habitStatus = habitStatus,
            icon = Icons.Outlined.Bolt,
        )
    }
}

@Composable
fun HabitPointsInfoChip(
    points: Int,
    settings: AppSettings?,
) {
    if (!(settings?.hidePointsOnHome ?: 0).toBool()) {
        val text =
            if (!(settings?.hideChipDescriptions ?: 0).toBool()) {
                stringResource(
                    R.string.x_points,
                    prettyFormat(points),
                )
            } else {
                prettyFormat(points)
            }
        HabitInfoChip(
            text = text,
            icon = Icons.Outlined.FavoriteBorder,
        )
    }
}

fun HabitFrequency.toResId() =
    when (this) {
        HabitFrequency.Daily -> R.string.daily
        HabitFrequency.Weekly -> R.string.weekly
        HabitFrequency.Monthly -> R.string.monthly
        HabitFrequency.Yearly -> R.string.yearly
    }

fun HabitSort.toResId() =
    when (this) {
        HabitSort.Streak -> R.string.streak
        HabitSort.Urgency -> R.string.Urgency
        HabitSort.Points -> R.string.points
        HabitSort.Score -> R.string.score
        HabitSort.Status -> R.string.status
        HabitSort.DateCreated -> R.string.date_created
        HabitSort.Name -> R.string.name
    }

fun HabitSortOrder.toResId() =
    when (this) {
        HabitSortOrder.Descending -> R.string.descending
        HabitSortOrder.Ascending -> R.string.ascending
    }

@Composable
@Preview
fun HabitChipsFlowRowPreview() {
    Surface {
        HabitChipsFlowRow(
            habit = sampleHabit,
            settings = null,
        )
    }
}

@Composable
@Preview
fun HabitChipsFlowRowNoDescriptionsPreview() {
    Surface {
        HabitChipsFlowRow(
            habit = sampleHabit,
            settings = sampleAppSettings.copy(hideChipDescriptions = 1),
        )
    }
}

@Composable
@Preview
fun SectionProgressPreview() {
    SectionProgress(3, 3)
}
