package com.kyansoftco.instore.ordering.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButton
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanButtonDefaults
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanDialog
import com.kyansoftco.instore.ordering.core.designsystem.component.KyanOutlinedButton
import com.kyansoftco.instore.ordering.core.designsystem.icon.AppIcons
import com.kyansoftco.instore.ordering.core.designsystem.theme.KyanTheme

enum class KyanDialogType {
    DANGER,
    WARNING,
    INFO,
}

@Composable
fun KyanConfirmationDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmButtonText: String,
    dismissButtonText: String,
    modifier: Modifier = Modifier,
    type: KyanDialogType = KyanDialogType.DANGER,
    icon: ImageVector? = null,
) {
    val dimens = KyanTheme.dimens
    val typography = KyanTheme.typography
    val colorScheme = MaterialTheme.colorScheme

    val defaultIcon = when (type) {
        KyanDialogType.DANGER -> AppIcons.Delete
        KyanDialogType.WARNING -> AppIcons.Info
        KyanDialogType.INFO -> AppIcons.Info
    }

    val themeColor = when (type) {
        KyanDialogType.DANGER -> colorScheme.error
        KyanDialogType.WARNING -> colorScheme.tertiary
        KyanDialogType.INFO -> colorScheme.primary
    }

    val containerColor = when (type) {
        KyanDialogType.DANGER -> colorScheme.errorContainer.copy(alpha = 0.25f)
        KyanDialogType.WARNING -> colorScheme.tertiaryContainer.copy(alpha = 0.25f)
        KyanDialogType.INFO -> colorScheme.primaryContainer.copy(alpha = 0.25f)
    }

    // محاسبه سایز دایره بر اساس آیکون و پدینگ سیستم
    val iconContainerSize = dimens.iconSizeMedium + dimens.paddingMedium

    KyanDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.paddingLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // ۱. آیکون شناور نئونی (کامپکت و ریسپانسیو)
            Box(
                modifier = Modifier
                    .size(iconContainerSize)
                    .clip(CircleShape)
                    .background(containerColor)
                    .border(
                        width = 2.dp,
                        color = themeColor.copy(alpha = 0.3f),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon ?: defaultIcon,
                    contentDescription = null,
                    tint = themeColor,
                    modifier = Modifier.size(dimens.iconSizeMedium),
                )
            }

            Spacer(modifier = Modifier.height(dimens.paddingMedium))

            // ۲. عنوان دیالوگ
            Text(
                text = title,
                style = typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(dimens.paddingSmall))

            // ۳. باکس پیام با امکان اسکرول برای جلوگیری از Overflow
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colorScheme.surfaceVariant.copy(alpha = 0.3f),
            ) {
                Box(
                    modifier = Modifier
                        .padding(dimens.paddingMedium)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Text(
                        text = message,
                        style = typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimens.paddingLarge))

            // ۴. دکمه‌های عملیاتی تمام‌عرض و ریسپانسیو
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimens.paddingSmall),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                KyanOutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(dimens.minTouchTargetSize),
                ) {
                    Text(
                        text = dismissButtonText,
                        style = typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }

                KyanButton(
                    onClick = onConfirm,
                    container = KyanButtonDefaults.navyGradient(),
                    modifier = Modifier
                        .weight(1f)
                        .height(dimens.minTouchTargetSize),
                ) {
                    Text(
                        text = confirmButtonText,
                        style = typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
