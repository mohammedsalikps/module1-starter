package com.reflectionplatform.app.home

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.reflectionplatform.app.R
import com.reflectionplatform.app.navigation.AppGraph
import com.reflectionplatform.app.ui.PlaceholderScreen

private const val homeStartDestination = "home/start"

fun NavGraphBuilder.homeGraph(onOpenOnboarding: () -> Unit) {
    navigation(route = AppGraph.HOME, startDestination = homeStartDestination) {
        composable(homeStartDestination) {
            HomePlaceholder(onOpenOnboarding = onOpenOnboarding)
        }
    }
}

@Composable
private fun HomePlaceholder(onOpenOnboarding: () -> Unit) {
    PlaceholderScreen(
        titleRes = R.string.home_title,
        actionLabelRes = R.string.go_to_onboarding,
        onAction = onOpenOnboarding,
    )
}
