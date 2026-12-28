package com.edricchan.studybuddy.ui.preference.compose

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import com.edricchan.studybuddy.core.resources.icons.AppIcons
import com.edricchan.studybuddy.core.resources.icons.outlined.Info
import com.edricchan.studybuddy.core.resources.icons.outlined.Settings
import com.edricchan.studybuddy.ui.preference.compose.twostate.CheckboxPreference
import com.edricchan.studybuddy.ui.preference.compose.twostate.SwitchPreference
import com.edricchan.studybuddy.ui.theming.compose.theme.preview.StudyBuddyThemeWrapperProvider

/** Test tag for the [Preference]'s `actionDivider` composable. */
const val ActionDividerTestTag = "Preference:ActionDivider"

internal val PrefsHorizontalPadding = 16.dp
internal val PrefsVerticalPadding = 16.dp

@Composable
internal fun PreferenceSurface(
    modifier: Modifier = Modifier,
    enabled: Boolean,
    shape: Shape,
    colors: PreferenceColors,
    content: @Composable () -> Unit
) {
    val containerColor by colors.containerColor(enabled = enabled)
    val contentColor by colors.contentColor(enabled = enabled)

    Surface(
        modifier = modifier,
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        content = content
    )
}

@Composable
internal fun PreferenceSurface(
    modifier: Modifier = Modifier,
    enabled: Boolean,
    onClick: () -> Unit,
    shape: Shape,
    colors: PreferenceColors,
    content: @Composable () -> Unit
) {
    val containerColor by colors.containerColor(enabled = enabled)
    val contentColor by colors.contentColor(enabled = enabled)

    Surface(
        modifier = modifier,
        enabled = enabled,
        onClick = onClick,
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        content = content
    )
}

/**
 * Simple UI composable to display a setting.
 *
 * Such preferences should ideally follow
 * [AOSP's settings design guidelines](https://source.android.com/docs/core/settings/settings-guidelines).
 *
 * Variants should be used where preferable:
 * * [CheckboxPreference] for displaying a preference with a
 * [androidx.compose.material3.Checkbox], representing a checkable state.
 * * [SwitchPreference] for displaying a preference with a
 * [androidx.compose.material3.Switch], representing a checkable state.
 * * [ListDialogPreference] for displaying a list of options in a dialog when clicked.
 * * [InputDialogPreference] for displaying an input dialog when clicked.
 * * [MainSwitchBar] if a root switch preference bar should be used,
 * [emulating AOSP's master setting](https://source.android.com/docs/core/settings/settings-guidelines#master_setting).
 * * [PreferenceCategory] for grouping a list of [Preference]s.
 * @param enabled Whether this preference is enabled. If disabled, clickable behaviours
 * should not have any effect.
 * @param icon [Composable] to be displayed at the start. This should be an
 * [androidx.compose.material3.Icon].
 * @param title [Composable] to be displayed in the middle. This should contain the
 * title of the preference.
 * @param subtitle (Optional) [Composable] to be displayed before the [title].
 * This should contain additional information.
 * @param action (Optional) [Composable] to be displayed at the end. An [showActionDivider]
 * can be optionally shown between it and its contents.
 * @param showActionDivider Whether a vertical divider should be shown between the [action]
 * and its contents.
 * @param shape Desired [Shape] to clip the content with.
 * @param colors Desired colours to be used for this preference. See [PreferenceColors].
 * @see CheckboxPreference
 * @see SwitchPreference
 * @see InputDialogPreference
 * @see ListDialogPreference
 * @see PreferenceCategory
 * @see MainSwitchBar
 */
@Composable
fun Preference(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null,
    iconSpaceReserved: Boolean = true,
    title: @Composable () -> Unit,
    subtitle: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    showActionDivider: Boolean = false,
    shape: Shape = PreferenceDefaults.itemShape,
    colors: PreferenceColors = PreferenceDefaults.colors()
) {
    PreferenceSurface(
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        colors = colors
    ) {
        PreferenceContent(
            icon = icon,
            iconSpaceReserved = iconSpaceReserved,
            title = title,
            subtitle = subtitle,
            action = action,
            showActionDivider = showActionDivider,
            enabled = enabled,
            colors = colors
        )
    }
}

@Composable
internal fun PreferenceContent(
    modifier: Modifier = Modifier,
    icon: @Composable (() -> Unit)?,
    iconSpaceReserved: Boolean,
    title: @Composable () -> Unit,
    subtitle: @Composable (() -> Unit)?,
    action: @Composable (() -> Unit)?,
    showActionDivider: Boolean,
    enabled: Boolean,
    colors: PreferenceColors
) {
    val iconColor by colors.iconColor(enabled = enabled)

    Row(
        modifier = modifier.padding(horizontal = PrefsHorizontalPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon?.let {
            Box(
                modifier = Modifier.padding(end = PrefsHorizontalPadding),
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides iconColor,
                    content = it
                )
            }
        }

        val reservedSpaceModifier = when {
            icon == null && iconSpaceReserved -> Modifier.padding(start = 40.dp)
            else -> Modifier
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = PrefsVerticalPadding)
                .then(reservedSpaceModifier),
        ) {
            ProvideTextStyle(
                value = MaterialTheme.typography.bodyLarge,
                content = title
            )
            ProvideTextStyle(
                value = MaterialTheme.typography.bodyMedium
            ) {
                subtitle?.invoke()
            }
        }

        action?.let {
            Row(
                modifier = Modifier.padding(start = PrefsHorizontalPadding),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showActionDivider) {
                    val color = DividerDefaults.color.copy(
                        alpha = if (enabled) {
                            1f
                        } else {
                            0.6f
                        },
                    )
                    VerticalDivider(
                        color = color,
                        modifier = Modifier
                            .height(32.dp)
                            .testTag(ActionDividerTestTag),
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                }
                it()
            }
        }
    }
}

/**
 * Simple UI composable to display a setting.
 *
 * Such preferences should ideally follow
 * [AOSP's settings design guidelines](https://source.android.com/docs/core/settings/settings-guidelines).
 *
 * Variants should be used where preferable:
 * * [CheckboxPreference] for displaying a preference with a
 * [androidx.compose.material3.Checkbox], representing a checkable state.
 * * [SwitchPreference] for displaying a preference with a
 * [androidx.compose.material3.Switch], representing a checkable state.
 * * [ListDialogPreference] for displaying a list of options in a dialog when clicked.
 * * [InputDialogPreference] for displaying an input dialog when clicked.
 * * [MainSwitchBar] if a root switch preference bar should be used,
 * [emulating AOSP's master setting](https://source.android.com/docs/core/settings/settings-guidelines#master_setting).
 * * [PreferenceCategory] for grouping a list of [Preference]s.
 * @param enabled Whether this preference is enabled. If disabled, [onClick] will
 * not be invoked if the preference is clicked on.
 * @param onClick Lambda that is invoked when this preference is clicked on.
 * @param icon [Composable] to be displayed at the start. This should be an
 * [androidx.compose.material3.Icon].
 * @param title [Composable] to be displayed in the middle. This should contain the
 * title of the preference.
 * @param subtitle (Optional) [Composable] to be displayed before the [title].
 * This should contain additional information.
 * @param action (Optional) [Composable] to be displayed at the end. An [showActionDivider]
 * can be optionally shown between it and its contents.
 * @param showActionDivider Whether a vertical divider should be shown between the [action]
 * and its contents.
 * @param shape Desired [Shape] to clip the content with.
 * @param colors Desired colours to be used for this preference. See [PreferenceColors].
 * @see CheckboxPreference
 * @see SwitchPreference
 * @see InputDialogPreference
 * @see ListDialogPreference
 * @see PreferenceCategory
 * @see MainSwitchBar
 */
@Composable
fun Preference(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
    icon: (@Composable () -> Unit)? = null,
    iconSpaceReserved: Boolean = true,
    title: @Composable () -> Unit,
    subtitle: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    showActionDivider: Boolean = false,
    shape: Shape = PreferenceDefaults.itemShape,
    colors: PreferenceColors = PreferenceDefaults.colors()
) {
    PreferenceSurface(
        modifier = modifier,
        enabled = enabled,
        onClick = onClick,
        shape = shape,
        colors = colors
    ) {
        PreferenceContent(
            icon = icon,
            iconSpaceReserved = iconSpaceReserved,
            title = title,
            subtitle = subtitle,
            action = action,
            showActionDivider = showActionDivider,
            enabled = enabled,
            colors = colors
        )
    }
}

@Preview
@PreviewWrapper(StudyBuddyThemeWrapperProvider::class)
@Composable
private fun PreferencePreview() {
    var checked by remember { mutableStateOf(false) }
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Base
        Preference(
            title = { Text(text = "Title text") },
            icon = { Icon(AppIcons.Outlined.Settings, contentDescription = null) }
        )
        // With subtitle
        Preference(
            title = { Text(text = "Title text") },
            subtitle = { Text(text = "Subtitle text") },
            icon = { Icon(AppIcons.Outlined.Settings, contentDescription = null) }
        )
        // With action (switch)
        Preference(
            title = { Text(text = "Title text") },
            icon = { Icon(AppIcons.Outlined.Settings, contentDescription = null) },
            showActionDivider = true,
            action = {
                Switch(
                    checked = checked,
                    onCheckedChange = { checked = it }
                )
            }
        )
        // With action (checkbox)
        Preference(
            title = { Text(text = "Title text") },
            icon = { Icon(AppIcons.Outlined.Settings, contentDescription = null) },
            showActionDivider = true,
            action = {
                Checkbox(
                    checked = checked,
                    onCheckedChange = { checked = it }
                )
            }
        )
        // With subtitle + action (switch)
        Preference(
            title = { Text(text = "Title text") },
            subtitle = { Text(text = "Subtitle text") },
            icon = { Icon(AppIcons.Outlined.Settings, contentDescription = null) },
            showActionDivider = true,
            action = {
                Switch(
                    checked = checked,
                    onCheckedChange = { checked = it }
                )
            }
        )
        // With subtitle + action (checkbox)
        Preference(
            title = { Text(text = "Title text") },
            subtitle = { Text(text = "Subtitle text") },
            icon = { Icon(AppIcons.Outlined.Settings, contentDescription = null) },
            showActionDivider = true,
            action = {
                Checkbox(
                    checked = checked,
                    onCheckedChange = { checked = it }
                )
            }
        )
    }
}

/**
 * Colours to be used for a [Preference].
 * @property containerColor Container colour to use when enabled.
 * @property contentColor Content colour to use when enabled.
 * @property iconColor Icon content colour to use when enabled.
 * @property disabledContainerColor Container colour to use when disabled.
 * @property disabledContentColor Content colour to use when disabled.
 * @property disabledIconColor Icon content colour to use when disabled.
 */
@Immutable
data class PreferenceColors(
    val containerColor: Color,
    val contentColor: Color,
    val iconColor: Color,
    val disabledContainerColor: Color,
    val disabledContentColor: Color,
    val disabledIconColor: Color
) {
    @Composable
    fun containerColor(enabled: Boolean): State<Color> =
        animateColorAsState(if (enabled) containerColor else disabledContainerColor)

    @Composable
    fun contentColor(enabled: Boolean): State<Color> =
        animateColorAsState(if (enabled) contentColor else disabledContentColor)

    @Composable
    fun iconColor(enabled: Boolean): State<Color> =
        animateColorAsState(if (enabled) iconColor else disabledIconColor)
}

enum class PreferenceItemPosition {
    /**
     * Denotes a single preference item in a list of preferences.
     *
     * Note that this is equivalent to [Middle] when passed to [PreferenceDefaults.itemShape].
     */
    Single,

    /** Denotes the first preference item in a list of preferences. */
    First,

    /** Denotes the middle preference items in a list of preferences. */
    Middle,

    /** Denotes the last preference item in a list of preferences. */
    Last;

    companion object {
        fun fromIndex(index: Int, size: Int): PreferenceItemPosition = when {
            size <= 1 -> Single
            index == 0 -> First
            index == size - 1 -> Last
            else -> Middle
        }
    }
}

@Stable
object PreferenceDefaults {
    /** Desired [Shape] to use when this [Preference] is used on its own. */
    @get:Composable
    val itemShape: CornerBasedShape get() = MaterialTheme.shapes.large

    /** Desired [Shape] to be used when this [Preference] is used in a list. */
    @Composable
    fun itemShape(
        position: PreferenceItemPosition,
        defaultShape: CornerBasedShape = MaterialTheme.shapes.extraSmall
    ): Shape {
        val overrideShape = itemShape

        return remember(position, defaultShape) {
            when (position) {
                PreferenceItemPosition.First -> {
                    defaultShape.copy(
                        topStart = overrideShape.topStart,
                        topEnd = overrideShape.topEnd,
                    )
                }

                PreferenceItemPosition.Last -> {
                    defaultShape.copy(
                        bottomStart = overrideShape.bottomStart,
                        bottomEnd = overrideShape.bottomEnd,
                    )
                }

                else -> defaultShape
            }
        }
    }

    /** Desired [Shape] to use when this [Preference] is used in a [PreferenceCategory]. */
    val categoryItemShape: Shape = RoundedCornerShape(2.dp)

    /**
     * Gets the [PreferenceColors] to be used for a [Preference].
     * @param containerColor Container colour to use when enabled.
     * @param contentColor Content colour to use when enabled.
     * @param iconColor Icon content colour to use when enabled.
     * @param disabledContainerColor Container colour to use when disabled.
     * @param disabledContentColor Content colour to use when disabled.
     * @param disabledIconColor Icon content colour to use when disabled.
     */
    @Composable
    fun colors(
        containerColor: Color = MaterialTheme.colorScheme.surface,
        contentColor: Color = MaterialTheme.colorScheme.onSurface,
        iconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        disabledContainerColor: Color = containerColor.copy(alpha = 0.38f),
        disabledContentColor: Color = contentColor.copy(alpha = 0.38f),
        disabledIconColor: Color = iconColor.copy(alpha = 0.38f)
    ): PreferenceColors = PreferenceColors(
        containerColor = containerColor,
        contentColor = contentColor,
        iconColor = iconColor,
        disabledContainerColor = disabledContainerColor,
        disabledContentColor = disabledContentColor,
        disabledIconColor = disabledIconColor
    )

    @Composable
    fun InfoIcon(
        modifier: Modifier = Modifier,
        contentDescription: String?
    ) {
        Icon(
            modifier = modifier,
            imageVector = AppIcons.Outlined.Info,
            contentDescription = contentDescription
        )
    }
}
