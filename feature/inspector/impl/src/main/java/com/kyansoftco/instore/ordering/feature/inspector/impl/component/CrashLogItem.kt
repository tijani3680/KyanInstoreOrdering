package com.kyansoftco.instore.ordering.feature.inspector.impl.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.model.log.CrashLog
import com.kyansoftco.instore.ordering.core.ui.util.JalaliCalendarConverter

private const val MESSAGE_COLLAPSED_MAX_LINES = 2
private const val ROW_TINT_ALPHA = 0.06f
private const val ROW_TINT_ALPHA_EXPANDED = 0.12f
private const val STACK_BOX_ALPHA = 0.6f

private val TITLE_FONT_SIZE: TextUnit = 18.sp
private val MESSAGE_FONT_SIZE: TextUnit = 18.sp
private val META_FONT_SIZE: TextUnit = 14.sp
private val STACK_FONT_SIZE: TextUnit = 14.sp
private val LEADING_CELL_WIDTH: Dp = 36.dp
private val STACK_MAX_HEIGHT: Dp = 320.dp

@Composable
internal fun CrashLogItem(
    crash: CrashLog,
    isExpanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val colorScheme = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "crashLogChevron",
    )

    val containerColor = colorScheme.error.copy(
        alpha = if (isExpanded) ROW_TINT_ALPHA_EXPANDED else ROW_TINT_ALPHA,
    )

    val dateTimeText = remember(crash.timestamp) {
        JalaliCalendarConverter.formatJalaliTimestamp(crash.timestamp)
    }
    val crashOrigin = remember(crash.stackTrace) { extractCrashOrigin(crash.stackTrace) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(containerColor)
            .clickable(onClick = onClick)
            .animateContentSize(),
    ) {
        // کل ردیف LTR است تا نام exception، پیام و استک‌تریس چپ‌چین و خوانا نمایش داده شوند
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = dimens.paddingMedium,
                        vertical = dimens.paddingSmall,
                    ),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier = Modifier
                            .width(LEADING_CELL_WIDTH)
                            .padding(top = 2.dp),
                        contentAlignment = Alignment.TopStart,
                    ) {
                        Icon(
                            imageVector = AppIcons.Warning,
                            contentDescription = null,
                            tint = colorScheme.error,
                            modifier = Modifier.size(dimens.iconSizeExtraSmall),
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = crash.exceptionName,
                            style = typography.bodySmall.sized(TITLE_FONT_SIZE),
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.error,
                            textAlign = TextAlign.Start,
                            maxLines = if (isExpanded) Int.MAX_VALUE else 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        if (crash.exceptionMessage.isNotBlank()) {
                            Text(
                                text = crash.exceptionMessage,
                                style = typography.bodySmall.sized(MESSAGE_FONT_SIZE),
                                color = colorScheme.onSurface,
                                textAlign = TextAlign.Start,
                                maxLines = if (isExpanded) Int.MAX_VALUE else MESSAGE_COLLAPSED_MAX_LINES,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp),
                            )
                        }

                        if (!isExpanded && crashOrigin != null) {
                            Text(
                                text = crashOrigin,
                                style = typography.bodySmall.sized(META_FONT_SIZE),
                                fontFamily = FontFamily.Monospace,
                                color = colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Start,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp),
                            )
                        }

                        Text(
                            text = dateTimeText,
                            style = typography.bodySmall.sized(META_FONT_SIZE),
                            fontStyle = FontStyle.Italic,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            modifier = Modifier.padding(top = dimens.paddingSmall / 2),
                        )
                    }

                    Spacer(modifier = Modifier.width(dimens.paddingSmall))

                    Icon(
                        imageVector = AppIcons.KeyboardArrowDown,
                        contentDescription = null,
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(dimens.iconSizeExtraSmall)
                            .rotate(chevronRotation),
                    )
                }

                AnimatedVisibility(visible = isExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = dimens.paddingSmall),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(dimens.paddingSmall / 2),
                    ) {
                        Text(
                            text = "Stack Trace",
                            style = typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.onSurfaceVariant,
                        )

                        StackTraceBox(stackTrace = crash.stackTrace)
                    }
                }
            }
        }

        HorizontalDivider(color = colorScheme.outlineVariant)
    }
}

@Composable
private fun StackTraceBox(
    stackTrace: String,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val dimens = KyanTheme.dimens
    val verticalScrollState = rememberScrollState()
    val horizontalScrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(colorScheme.surfaceVariant.copy(alpha = STACK_BOX_ALPHA))
            .heightIn(max = STACK_MAX_HEIGHT)
            .verticalScroll(verticalScrollState)
            .padding(dimens.paddingSmall),
    ) {
        SelectionContainer {
            Text(
                text = stackTrace,
                style = MaterialTheme.typography.bodySmall.sized(STACK_FONT_SIZE),
                fontFamily = FontFamily.Monospace,
                color = colorScheme.onSurfaceVariant,
                softWrap = false,
                modifier = Modifier.horizontalScroll(horizontalScrollState),
            )
        }
    }
}

private fun TextStyle.sized(size: TextUnit): TextStyle =
    copy(fontSize = size, lineHeight = TextUnit.Unspecified)

/**
 * اولین خط فریم استک‌تریس (مثلاً "at com.example.Foo.bar(Foo.kt:42)") را برمی‌گرداند.
 * اگر چنین خطی پیدا نشود null برمی‌گردد.
 */
private fun extractCrashOrigin(stackTrace: String): String? =
    stackTrace
        .lineSequence()
        .map { it.trim() }
        .firstOrNull { it.startsWith("at ") }
