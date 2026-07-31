package com.tijani.architecture.feature.onboard.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.tijani.architecture.core.designsystem.component.MyButton
import com.tijani.architecture.core.designsystem.icon.MyIcons
import com.tijani.architecture.core.designsystem.theme.MyTheme
import com.tijani.architecture.core.ui.base.BaseScreen
import com.tijani.architecture.core.ui.util.DevicePreviews
import com.tijani.architecture.feature.onboard.impl.OnboardingEffect.ShowToast

@Composable
fun OnboardScreen(
    onStartClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OnboardViewModel = hiltViewModel(),
) {
    BaseScreen(
        viewModel = viewModel,
        handleEffect = { effect ->
            when (effect) {
                is ShowToast -> {
                }
            }
        },
        onStart = { emit ->
            emit(OnboardingAction.GetData)
        },
    ) { _, emitAction, _ ->
        OnboardContent(
            onStartClick = { emitAction(OnboardingAction.ChangeUserData) },
            modifier = modifier,
        )
    }
}

@Composable
internal fun OnboardContent(
    onStartClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = MyTheme.dimens

    val onClick = remember(onStartClick) {
        { onStartClick("onboarding_completed") }
    }

    val scrollModifier = if (dimens.isScrollableByDefault) {
        Modifier.verticalScroll(rememberScrollState())
    } else {
        Modifier
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(dimens.paddingLarge)
            .then(scrollModifier),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        Icon(
            imageVector = MyIcons.Person,
            contentDescription = "Launch Icon",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(120.dp),
        )

        Spacer(modifier = Modifier.height(dimens.paddingLarge))

        Text(
            text = "Welcome to Architecture 2026",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(dimens.paddingSmall))

        Text(
            text = "Your modern multi-module architecture template is fully configured and ready to build.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            lineHeight = 24.sp,
        )
        Spacer(modifier = Modifier.height(dimens.paddingLarge * 2))

        MyButton(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimens.defaultButtonHeight),
        ) {
            Text(
                text = "Get Started",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@DevicePreviews
@Composable
fun OnboardScreenPreviews() {
    MyTheme {
        OnboardContent(onStartClick = {})
    }
}
