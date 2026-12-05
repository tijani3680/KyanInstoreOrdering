package com.kyansoftco.instore.ordering.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.DialogProperties
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButton
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButtonDefaults
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanDialog
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.ui.KyanOperatorSessionDialogState.SessionAlreadyClosed
import com.kyansoftco.instore.ordering.core.ui.KyanOperatorSessionDialogState.SessionFinished
import com.kyansoftco.instore.ordering.core.ui.R.string

/**
 * What triggered the dialog, and what the operator can do about it. Each
 * variant carries its own title/description/button text and action — the
 * two cases aren't interchangeable (one recovers via login, the other only
 * via exiting), so they're modeled as distinct states rather than a single
 * flag plus optional callbacks.
 */
sealed interface KyanOperatorSessionDialogState {

    /** The operator's own session just ended; they can log back in to continue. */
    data class SessionFinished(
        val onLoginClick: () -> Unit,
        val isLoading: Boolean = false,
    ) : KyanOperatorSessionDialogState

    /** The session was already closed (e.g. from elsewhere); nothing to do but exit. */
    data class SessionAlreadyClosed(
        val onExitClick: () -> Unit,
    ) : KyanOperatorSessionDialogState
}

/**
 * Shown when the operator's work session has ended or was found already closed.
 * Deliberately NOT dismissible in any way — no back-press, no outside-click, no cancel button —
 * since the operator cannot do anything useful without resolving this first; a dismissible
 * dialog would just leave them stuck on an unusable screen with no path forward.
 */
@Composable
fun KyanOperatorSessionFinishedDialog(
    state: KyanOperatorSessionDialogState,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val typography = KyanTheme.typography
    val colorScheme = MaterialTheme.colorScheme

    KyanDialog(
        onDismissRequest = { /* intentionally empty — this dialog cannot be dismissed any way */ },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.paddingLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(dimens.minTouchTargetSize)
                    .clip(CircleShape)
                    .background(colorScheme.errorContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = AppIcons.Warning,
                    contentDescription = null,
                    tint = colorScheme.error,
                    modifier = Modifier.size(dimens.iconSizeMedium),
                )
            }

            Spacer(modifier = Modifier.height(dimens.paddingMedium))

            val titleRes = when (state) {
                is SessionFinished -> string.core_ui_session_finished_title
                is SessionAlreadyClosed -> string.core_ui_session_already_closed_title
            }
            Text(
                text = stringResource(titleRes),
                style = typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(dimens.paddingSmall))

            val descriptionRes = when (state) {
                is SessionFinished -> string.core_ui_session_finished_description
                is SessionAlreadyClosed -> string.core_ui_session_already_closed_description
            }
            Text(
                text = stringResource(descriptionRes),
                style = typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(dimens.paddingLarge))

            when (state) {
                is SessionFinished -> {
                    KyanButton(
                        onClick = state.onLoginClick,
                        container = KyanButtonDefaults.navyGradient(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("re_login_button"),
                        enabled = !state.isLoading,
                        loading = state.isLoading,
                        text = {
                            Text(
                                text = stringResource(string.core_ui_session_finished_login_button),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        },
                    )
                }

                is SessionAlreadyClosed -> {
                    KyanButton(
                        onClick = state.onExitClick,
                        container = KyanButtonDefaults.navyGradient(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("session_exit_button"),
                        text = {
                            Text(
                                text = stringResource(string.core_ui_session_already_closed_exit_button),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        },
                    )
                }
            }
        }
    }
}
