package com.kyansoftco.instore.ordering.feature.inspector.impl.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import com.kyansoftco.instore.ordering.core.model.log.NetworkLog
import java.net.URI
import java.text.DateFormat
import java.util.Date

private const val URL_COLLAPSED_MAX_LINES = 2
private const val ROW_TINT_ALPHA = 0.08f

private val STATUS_FONT_SIZE: TextUnit = 15.sp
private val PATH_FONT_SIZE: TextUnit = 16.sp
private val META_FONT_SIZE: TextUnit = 14.sp
private val STATUS_CELL_WIDTH: Dp = 36.dp

@Composable
internal fun NetworkLogItem(
    log: NetworkLog,
    isExpanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val colorScheme = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    val isSuccess = log.statusCode in 200..299
    val hasStatusCode = log.statusCode in 100..599

    val statusColor = when {
        isSuccess -> KyanTheme.extendedColors.success
        log.statusCode in 400..499 -> colorScheme.tertiary
        else -> colorScheme.error
    }
    val containerColor = if (isSuccess) {
        Color.Transparent
    } else {
        statusColor.copy(alpha = ROW_TINT_ALPHA)
    }

    val urlParts = remember(log.url) { parseUrl(log.url) }
    val timeText = remember(log.timestamp) { formatTime(log.timestamp) }

    val methodColor = colorScheme.onSurfaceVariant
    val pathColor = colorScheme.onSurface
    val titleText = remember(log.method, urlParts.pathAndQuery, methodColor, pathColor) {
        buildAnnotatedString {
            withStyle(SpanStyle(color = methodColor)) { append(log.method) }
            append("  ")
            withStyle(SpanStyle(color = pathColor)) { append(urlParts.pathAndQuery) }
        }
    }

    Column(
        modifier = modifier
            .widthIn(dimens.maxContentWidth)
            .fillMaxWidth()
            .background(containerColor)
            .clickable(onClick = onClick)
            .animateContentSize(),
    ) {
        // کل ردیف LTR است تا کد، متد و url به‌صورت چپ‌چین و خوانا نمایش داده شوند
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
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.width(STATUS_CELL_WIDTH),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (hasStatusCode) {
                            Text(
                                text = log.statusCode.toString(),
                                style = typography.bodySmall.sized(STATUS_FONT_SIZE),
                                fontWeight = FontWeight.Bold,
                                color = statusColor,
                                maxLines = 1,
                            )
                        } else {
                            Icon(
                                imageVector = AppIcons.Error,
                                contentDescription = null,
                                tint = statusColor,
                                modifier = Modifier.size(dimens.iconSizeExtraSmall),
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = titleText,
                            style = typography.bodySmall.sized(PATH_FONT_SIZE),
                            textAlign = TextAlign.Start,
                            maxLines = if (isExpanded) Int.MAX_VALUE else URL_COLLAPSED_MAX_LINES,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = urlParts.host.orEmpty(),
                                style = typography.bodySmall.sized(META_FONT_SIZE),
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )

                            Spacer(modifier = Modifier.width(dimens.paddingSmall))

                            Text(
                                text = timeText,
                                style = typography.bodySmall.sized(META_FONT_SIZE),
                                fontStyle = FontStyle.Italic,
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = isExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = dimens.paddingSmall),
                        horizontalAlignment = Alignment.Start,
                    ) {
                        JsonSection(title = "Request Body", rawJson = log.requestBody)

                        Spacer(modifier = Modifier.height(dimens.paddingSmall))

                        JsonSection(title = "Response Body", rawJson = log.responseBody)
                    }
                }
            }
        }

        HorizontalDivider(color = colorScheme.outlineVariant)
    }
}

private data class UrlParts(
    val pathAndQuery: String,
    val host: String?,
)

/**
 * URL را به host و path+query تقسیم می‌کند.
 * اگر URL پارس نشود یا host نداشته باشد، کل URL به‌عنوان path برگردانده می‌شود.
 */
private fun parseUrl(url: String): UrlParts =
    runCatching {
        val uri = URI(url)
        val authority = uri.rawAuthority
        if (authority.isNullOrEmpty()) {
            null
        } else {
            val path = buildString {
                append(uri.rawPath.orEmpty())
                uri.rawQuery?.let { append('?').append(it) }
            }
            UrlParts(pathAndQuery = path.ifEmpty { "/" }, host = authority)
        }
    }.getOrNull() ?: UrlParts(pathAndQuery = url, host = null)

private fun TextStyle.sized(size: TextUnit): TextStyle =
    copy(fontSize = size, lineHeight = TextUnit.Unspecified)

// timestamp بر حسب میلی‌ثانیه (epoch) فرض شده است
private fun formatTime(timestamp: Long): String =
    DateFormat.getTimeInstance(DateFormat.MEDIUM).format(Date(timestamp))
