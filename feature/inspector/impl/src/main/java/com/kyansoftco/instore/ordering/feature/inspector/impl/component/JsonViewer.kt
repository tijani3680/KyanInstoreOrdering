package com.kyansoftco.instore.ordering.feature.inspector.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanCircularProgressIndicator
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanTextButton
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

private const val INITIAL_VISIBLE_CHARS = 3_000
private const val VISIBLE_CHARS_STEP = 6_000
private const val MAX_PRETTY_INPUT_CHARS = 200_000
private const val EMPTY_PLACEHOLDER = "None"

private val TITLE_FONT_SIZE: TextUnit = 13.sp
private val BODY_FONT_SIZE: TextUnit = 16.sp
private val BUTTON_FONT_SIZE: TextUnit = 16.sp

private val prettyJson = Json { prettyPrint = true }

@Composable
internal fun JsonSection(
    title: String,
    rawJson: String?,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall
                .sized(TITLE_FONT_SIZE)
                .copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Start,
        )
        Spacer(modifier = Modifier.height(dimens.paddingSmall))
        JsonViewer(rawJson = rawJson)
    }
}

@Composable
internal fun JsonViewer(
    rawJson: String?,
    modifier: Modifier = Modifier,
) {
    val dimens = KyanTheme.dimens
    val colorScheme = MaterialTheme.colorScheme

    // پارس و فرمت روی ترد پس‌زمینه انجام می‌شود تا ترد اصلی قفل نشود (null یعنی در حال پردازش)
    val formattedString by produceState<String?>(initialValue = null, rawJson) {
        value = withContext(Dispatchers.Default) { formatJson(rawJson) }
    }

    var visibleChars by remember(rawJson) { mutableIntStateOf(INITIAL_VISIBLE_CHARS) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(colorScheme.surfaceContainerHigh, shape = MaterialTheme.shapes.small)
                .padding(dimens.paddingSmall),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val text = formattedString

            if (text == null) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    KyanCircularProgressIndicator(color = colorScheme.primary)
                }
            } else {
                val shownText = remember(text, visibleChars) {
                    if (text.length > visibleChars) text.take(visibleChars) else text
                }
                val remaining = text.length - shownText.length

                SelectionContainer {
                    Text(
                        text = shownText,
                        textAlign = TextAlign.Start,
                        style = MaterialTheme.typography.bodySmall
                            .sized(BODY_FONT_SIZE)
                            .copy(color = colorScheme.onSurfaceVariant),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                if (remaining > 0) {
                    Spacer(modifier = Modifier.height(dimens.paddingSmall))
                    KyanTextButton(
                        onClick = { visibleChars += VISIBLE_CHARS_STEP },
                    ) {
                        Text(
                            text = "Show more ($remaining remaining)",
                            style = MaterialTheme.typography.labelMedium
                                .sized(BUTTON_FONT_SIZE)
                                .copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }
    }
}

private fun TextStyle.sized(size: TextUnit): TextStyle =
    copy(fontSize = size, lineHeight = TextUnit.Unspecified)

private fun formatJson(rawJson: String?): String {
    if (rawJson.isNullOrBlank()) return EMPTY_PLACEHOLDER
    // بدنه‌های خیلی بزرگ پارس نمی‌شوند و خام نمایش داده می‌شوند
    if (rawJson.length > MAX_PRETTY_INPUT_CHARS) return rawJson
    return try {
        val jsonElement = prettyJson.parseToJsonElement(rawJson)
        prettyJson.encodeToString(JsonElement.serializer(), jsonElement)
    } catch (e: Exception) {
        rawJson
    }
}
