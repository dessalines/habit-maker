package com.dessalines.habitmaker.ui.components.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.DataThresholding
import androidx.compose.material.icons.outlined.SortByAlpha
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.lifecycle.asLiveData
import androidx.navigation.NavController
import com.dessalines.habitmaker.R
import com.dessalines.habitmaker.db.DEFAULT_COMPLETED_COUNT
import com.dessalines.habitmaker.db.MAX_COMPLETED_COUNT
import com.dessalines.habitmaker.db.MIN_COMPLETED_COUNT
import com.dessalines.habitmaker.db.SettingsUpdateBehavior
import com.dessalines.habitmaker.db.utils.HabitSort
import com.dessalines.habitmaker.db.utils.HabitSortOrder
import com.dessalines.habitmaker.db.utils.toBool
import com.dessalines.habitmaker.db.utils.toInt
import com.dessalines.habitmaker.db.viewmodels.AppSettingsViewModel
import com.dessalines.habitmaker.ui.components.common.BackButton
import com.dessalines.habitmaker.ui.components.common.toResId
import com.dessalines.habitmaker.ui.components.habit.toLocaleStr
import com.kizitonwose.calendar.core.daysOfWeek
import me.zhanghai.compose.preference.ListPreference
import me.zhanghai.compose.preference.ListPreferenceType
import me.zhanghai.compose.preference.ProvidePreferenceTheme
import me.zhanghai.compose.preference.SliderPreference
import me.zhanghai.compose.preference.SwitchPreference
import java.time.DayOfWeek

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BehaviorScreen(
    navController: NavController,
    appSettingsViewModel: AppSettingsViewModel,
) {
    val settings by appSettingsViewModel.appSettings.asLiveData().observeAsState()
    val resources = LocalResources.current
    val locale = LocalLocale.current.platformLocale

    var sortState = HabitSort.entries[settings?.sort ?: 0]
    var sortOrderState = HabitSortOrder.entries[settings?.sortOrder ?: 0]

    var hideCompletedState = (settings?.hideCompleted ?: 0).toBool()
    var hideArchivedState = (settings?.hideArchived ?: 0).toBool()
    var hideTotalsState = (settings?.hideTotals ?: 0).toBool()
    var hidePointsOnHomeState = (settings?.hidePointsOnHome ?: 0).toBool()
    var hideScoreOnHomeState = (settings?.hideScoreOnHome ?: 0).toBool()
    var hideStreakOnHomeState = (settings?.hideStreakOnHome ?: 0).toBool()
    var hideUrgencyOnHomeState = (settings?.hideUrgencyOnHome ?: 0).toBool()
    var hideDaysCompletedOnHomeState = (settings?.hideDaysCompletedOnHome ?: 0).toBool()
    var hideChipDescriptions = (settings?.hideChipDescriptions ?: 0).toBool()

    var completedCountState = (settings?.completedCount ?: DEFAULT_COMPLETED_COUNT).toFloat()
    var completedCountSliderState by remember { mutableFloatStateOf(completedCountState) }

    var firstDayOfWeek = settings?.firstDayOfWeek ?: DayOfWeek.SUNDAY
    val daysOfWeek = daysOfWeek(firstDayOfWeek)

    fun updateSettings() =
        appSettingsViewModel.updateBehavior(
            SettingsUpdateBehavior(
                id = 1,
                completedCount = completedCountState.toInt(),
                sort = sortState.ordinal,
                sortOrder = sortOrderState.ordinal,
                hideCompleted = hideCompletedState.toInt(),
                hideArchived = hideArchivedState.toInt(),
                hideTotals = hideTotalsState.toInt(),
                hidePointsOnHome = hidePointsOnHomeState.toInt(),
                hideScoreOnHome = hideScoreOnHomeState.toInt(),
                hideStreakOnHome = hideStreakOnHomeState.toInt(),
                hideDaysCompletedOnHome = hideDaysCompletedOnHomeState.toInt(),
                hideUrgencyOnHome = hideUrgencyOnHomeState.toInt(),
                hideChipDescriptions = hideChipDescriptions.toInt(),
                firstDayOfWeek = firstDayOfWeek,
            ),
        )

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.behavior)) },
                navigationIcon = {
                    BackButton(
                        onBackClick = { navController.navigateUp() },
                    )
                },
            )
        },
        content = { padding ->
            Column(
                modifier =
                    Modifier
                        .padding(padding)
                        .verticalScroll(scrollState)
                        .imePadding(),
            ) {
                ProvidePreferenceTheme {
                    SliderPreference(
                        value = completedCountState,
                        sliderValue = completedCountSliderState,
                        onValueChange = {
                            completedCountState = it
                            updateSettings()
                        },
                        onSliderValueChange = { completedCountSliderState = it },
                        valueRange = MIN_COMPLETED_COUNT.toFloat()..MAX_COMPLETED_COUNT.toFloat(),
                        title = {
                            val completedCountStr =
                                stringResource(
                                    R.string.completed_count,
                                    completedCountSliderState.toInt().toString(),
                                )
                            Text(completedCountStr)
                        },
                        summary = {
                            Text(stringResource(R.string.completed_count_summary))
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.DataThresholding,
                                contentDescription = null,
                            )
                        },
                    )
                    ListPreference(
                        type = ListPreferenceType.DROPDOWN_MENU,
                        value = sortState,
                        onValueChange = {
                            sortState = it
                            updateSettings()
                        },
                        values = HabitSort.entries,
                        valueToText = {
                            AnnotatedString(resources.getString(it.toResId()))
                        },
                        title = {
                            Text(stringResource(R.string.sort))
                        },
                        summary = {
                            Text(stringResource(sortState.toResId()))
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Default.Sort,
                                contentDescription = null,
                            )
                        },
                    )

                    ListPreference(
                        type = ListPreferenceType.DROPDOWN_MENU,
                        value = sortOrderState,
                        onValueChange = {
                            sortOrderState = it
                            updateSettings()
                        },
                        values = HabitSortOrder.entries,
                        valueToText = {
                            AnnotatedString(resources.getString(it.toResId()))
                        },
                        title = {
                            Text(stringResource(R.string.sort_order))
                        },
                        summary = {
                            Text(stringResource(sortOrderState.toResId()))
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.SortByAlpha,
                                contentDescription = null,
                            )
                        },
                    )

                    ListPreference(
                        type = ListPreferenceType.DROPDOWN_MENU,
                        title = { Text(stringResource(R.string.first_day_of_week)) },
                        summary = {
                            Text(firstDayOfWeek.toLocaleStr(locale))
                        },
                        value = firstDayOfWeek,
                        values = daysOfWeek,
                        valueToText = {
                            AnnotatedString(it.toLocaleStr(locale))
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.Today,
                                contentDescription = null,
                            )
                        },
                        onValueChange = {
                            firstDayOfWeek = it
                            updateSettings()
                        },
                    )

                    SwitchPreference(
                        value = hideCompletedState,
                        onValueChange = {
                            hideCompletedState = it
                            updateSettings()
                        },
                        title = {
                            Text(stringResource(R.string.hide_completed))
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.Visibility,
                                contentDescription = null,
                            )
                        },
                    )
                    SwitchPreference(
                        value = hideArchivedState,
                        onValueChange = {
                            hideArchivedState = it
                            updateSettings()
                        },
                        title = {
                            Text(stringResource(R.string.hide_archived))
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.Visibility,
                                contentDescription = null,
                            )
                        },
                    )

                    SwitchPreference(
                        value = hideTotalsState,
                        onValueChange = {
                            hideTotalsState = it
                            updateSettings()
                        },
                        title = {
                            Text(stringResource(R.string.hide_totals))
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.Visibility,
                                contentDescription = null,
                            )
                        },
                    )

                    SwitchPreference(
                        value = hideStreakOnHomeState,
                        onValueChange = {
                            hideStreakOnHomeState = it
                            updateSettings()
                        },
                        title = {
                            Text(stringResource(R.string.hide_streak_on_home))
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.Visibility,
                                contentDescription = null,
                            )
                        },
                    )

                    SwitchPreference(
                        value = hideUrgencyOnHomeState,
                        onValueChange = {
                            hideUrgencyOnHomeState = it
                            updateSettings()
                        },
                        title = {
                            Text(stringResource(R.string.hide_urgency_on_home))
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.Visibility,
                                contentDescription = null,
                            )
                        },
                    )

                    SwitchPreference(
                        value = hidePointsOnHomeState,
                        onValueChange = {
                            hidePointsOnHomeState = it
                            updateSettings()
                        },
                        title = {
                            Text(stringResource(R.string.hide_points_on_home))
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.Visibility,
                                contentDescription = null,
                            )
                        },
                    )

                    SwitchPreference(
                        value = hideScoreOnHomeState,
                        onValueChange = {
                            hideScoreOnHomeState = it
                            updateSettings()
                        },
                        title = {
                            Text(stringResource(R.string.hide_score_on_home))
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.Visibility,
                                contentDescription = null,
                            )
                        },
                    )

                    SwitchPreference(
                        value = hideDaysCompletedOnHomeState,
                        onValueChange = {
                            hideDaysCompletedOnHomeState = it
                            updateSettings()
                        },
                        title = {
                            Text(stringResource(R.string.hide_days_completed_on_home))
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.Visibility,
                                contentDescription = null,
                            )
                        },
                    )

                    SwitchPreference(
                        value = hideChipDescriptions,
                        onValueChange = {
                            hideChipDescriptions = it
                            updateSettings()
                        },
                        title = {
                            Text(stringResource(R.string.hide_chip_descriptions))
                        },
                        summary = {
                            Text(stringResource(R.string.hide_chip_descriptions_summary))
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.Visibility,
                                contentDescription = null,
                            )
                        },
                    )
                }
            }
        },
    )
}
