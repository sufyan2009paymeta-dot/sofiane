package io.github.benji377.timety.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import io.github.benji377.timety.R
import io.github.benji377.timety.ui.theme.FocusColor
import io.github.benji377.timety.ui.theme.GoalColor
import io.github.benji377.timety.ui.theme.HabitColor
import io.github.benji377.timety.ui.theme.TaskColor
import io.github.benji377.timety.ui.theme.UserColor
import io.github.benji377.timety.ui.theme.WarningColor

/** A destination in the bottom navigation bar, with its icons and section accent color. */
sealed class BottomNavItem(
    val route: String,
    @param:StringRes val titleRes: Int,
    @param:DrawableRes val iconOutlinedRes: Int,
    @param:DrawableRes val iconFilledRes: Int,
    val activeColor: Color
) {
    object Home : BottomNavItem(
        "home",
        R.string.navigationToday,
        R.drawable.ic_home,
        R.drawable.ic_home_filled,
        TaskColor
    )

    object Calendar : BottomNavItem(
        AppRoute.CALENDAR.route,
        R.string.navigationCalendar,
        R.drawable.ic_calendar_today_filled,
        R.drawable.ic_calendar_today_filled,
        GoalColor
    )

    object Focus : BottomNavItem(
        "focus",
        R.string.navigationFocus,
        R.drawable.ic_coffee,
        R.drawable.ic_coffee_filled,
        FocusColor
    )

    object Tasks : BottomNavItem(
        "tasks",
        R.string.navigationTasks,
        R.drawable.ic_task,
        R.drawable.ic_task_filled,
        TaskColor
    )

    object Habits : BottomNavItem(
        "habits",
        R.string.navigationHabits,
        R.drawable.ic_alarm,
        R.drawable.ic_alarm_filled,
        HabitColor
    )

    object Settings : BottomNavItem(
        AppRoute.SETTINGS.route,
        R.string.settingsTitle,
        R.drawable.ic_settings,
        R.drawable.ic_settings_filled,
        UserColor
    )
}

/** Items shown in the bottom navigation bar, in display order. */
val BottomNavItems = listOf(
    BottomNavItem.Home,
    BottomNavItem.Calendar,
    BottomNavItem.Habits,
    BottomNavItem.Focus
)

/** Routes that keep the bottom bar visible: the four tabs plus Tasks and Settings, opened from Today. */
val BottomNavRoutes: Set<String> =
    (BottomNavItems + BottomNavItem.Tasks + BottomNavItem.Settings).mapTo(HashSet()) { it.route }
