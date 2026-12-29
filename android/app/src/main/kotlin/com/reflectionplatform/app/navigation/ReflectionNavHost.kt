package com.reflectionplatform.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.reflectionplatform.app.home.homeGraph
import com.reflectionplatform.app.onboarding.onboardingGraph
import com.reflectionplatform.app.session.sessionGraph

object AppGraph {
    const val ONBOARDING = "onboarding_graph"
    const val SESSION = "session_graph"
    const val HOME = "home_graph"
}

@Composable
fun ReflectionNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = AppGraph.ONBOARDING) {
        onboardingGraph(onOpenSession = { navController.navigate(AppGraph.SESSION) })
        sessionGraph(onOpenHome = { navController.navigate(AppGraph.HOME) })
        homeGraph(onOpenOnboarding = { navController.navigate(AppGraph.ONBOARDING) })
    }
}
