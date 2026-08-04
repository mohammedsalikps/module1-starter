package com.reflectionplatform.app.session

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.reflectionplatform.app.R
import com.reflectionplatform.app.navigation.AppGraph
import com.reflectionplatform.app.ui.PlaceholderScreen

private const val sessionStartDestination = "session/start"

fun NavGraphBuilder.sessionGraph(onOpenHome: () -> Unit) {
    navigation(route = AppGraph.SESSION, startDestination = sessionStartDestination) {
        composable(sessionStartDestination) {
            SessionPlaceholder(onOpenHome = onOpenHome)
        }
    }
}

@Composable
private fun SessionPlaceholder(onOpenHome: () -> Unit) {
    PlaceholderScreen(
        titleRes = R.string.session_title,
        actionLabelRes = R.string.go_to_home,
        onAction = onOpenHome,
    )
}
