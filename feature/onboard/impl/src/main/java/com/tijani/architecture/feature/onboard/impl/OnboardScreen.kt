package com.tijani.architecture.feature.onboard.impl

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
                is ShowToast -> Log.d("OnboardingScreenLog", "Show Toast Effect.............")
            }
        },
        onStart = { emit ->
            emit(OnboardingAction.GetData)
        },
    ) { state, emitAction, _ ->
        Log.d("OnboardingScreenLog", "state = $state")
        OnboardScreen2({ emitAction(OnboardingAction.ChangeUserData) })
    }
}

@Composable
internal fun OnboardScreen2(onStartClick: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        // آیکون برای جذابیت بصری صفحه تست
        Icon(
            imageVector = MyIcons.Person,
            contentDescription = "Launch Icon",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(120.dp),
        )

        Spacer(modifier = Modifier.height(32.dp))

        // عنوان صفحه انبردینگ
        Text(
            text = "Welcome to Architecture 2026",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(12.dp))

        // کپشن یا توضیح کوتاه
        Text(
            text = "Your modern multi-module architecture template is fully configured and ready to build.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            lineHeight = 24.sp,
        )

        Spacer(modifier = Modifier.height(48.dp))

        // دکمه استارت برای هدایت به صفحه بعدی و تست نویگیشن
        MyButton(
            onClick = {
                // در اینجا یک استرینگ فرضی (مثل شناسه یا توکن) پاس می‌دهیم تا ورودی متد شما پر شود
                onStartClick("onboarding_completed")
            },
            modifier = Modifier.height(56.dp),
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
        OnboardScreen2(onStartClick = {})
    }
}
