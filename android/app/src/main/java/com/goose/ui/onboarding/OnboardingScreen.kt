package com.goose.ui.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.goose.data.OnboardingPreferences

@Composable
fun OnboardingScreen(onboardingPreferences: OnboardingPreferences) {
    val viewModel = remember { OnboardingViewModel(onboardingPreferences) }
    val currentStep by viewModel.currentStep.collectAsStateWithLifecycle()

    when (currentStep) {
        OnboardingStep.WELCOME -> WelcomeStep(onContinue = { viewModel.advanceStep() })
        OnboardingStep.PERMISSIONS -> PermissionsStep(onContinue = { viewModel.advanceStep() })
        OnboardingStep.PROFILE -> ProfileStep(viewModel = viewModel)
        OnboardingStep.COMPLETE -> CompleteStep(onFinish = { viewModel.completeOnboarding() })
    }
}
