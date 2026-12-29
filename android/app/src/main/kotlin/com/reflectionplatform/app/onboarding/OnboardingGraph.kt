package com.reflectionplatform.app.onboarding

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.reflectionplatform.app.R
import com.reflectionplatform.app.navigation.AppGraph
import com.reflectionplatform.app.ui.PlaceholderScreen

private const val onboardingStartDestination = "onboarding/start"

fun NavGraphBuilder.onboardingGraph(onOpenSession: () -> Unit) {
    navigation(route = AppGraph.ONBOARDING, startDestination = onboardingStartDestination) {
        composable(onboardingStartDestination) {
            OnboardingPlaceholder(onOpenSession = onOpenSession)
        }
    }
}

@Composable
private fun OnboardingPlaceholder(onOpenSession: () -> Unit) {
    PlaceholderScreen(
        titleRes = R.string.onboarding_title,
        actionLabelRes = R.string.go_to_session,
        onAction = onOpenSession,
    )
}
