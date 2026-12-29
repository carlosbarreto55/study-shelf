package com.studyshelf.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.studyshelf.app.core.designsystem.StudyShelfPalette
import com.studyshelf.app.feature.dashboard.DashboardRoute
import com.studyshelf.app.feature.onboarding.OnboardingRoute

object StudyShelfRoutes {
    const val ONBOARDING = "onboarding"
    const val NEW_PLAN = "new_plan"
    const val DASHBOARD = "dashboard"
}

@Composable
fun StudyShelfRoot(
    viewModel: AppRootViewModel = hiltViewModel(),
) {
    val startDestination by viewModel.startDestination.collectAsStateWithLifecycle()
    var resolvedStartRoute by rememberSaveable { mutableStateOf<String?>(null) }

    if (resolvedStartRoute == null) {
        when (startDestination) {
            AppStartDestination.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(StudyShelfPalette.BlushBackground),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = StudyShelfPalette.BerryPrimary)
                }
                return
            }

            AppStartDestination.Onboarding -> {
                resolvedStartRoute = StudyShelfRoutes.ONBOARDING
            }

            AppStartDestination.Dashboard -> {
                resolvedStartRoute = StudyShelfRoutes.DASHBOARD
            }
        }
    }

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = resolvedStartRoute ?: StudyShelfRoutes.ONBOARDING,
        modifier = Modifier
            .fillMaxSize()
            .background(StudyShelfPalette.BlushBackground),
    ) {
        composable(StudyShelfRoutes.ONBOARDING) {
            OnboardingRoute(
                onFinished = {
                    navController.navigate(StudyShelfRoutes.DASHBOARD) {
                        popUpTo(StudyShelfRoutes.ONBOARDING) { inclusive = true }
                    }
                },
            )
        }
        composable(StudyShelfRoutes.NEW_PLAN) {
            OnboardingRoute(
                isAdditionalPlan = true,
                onCancel = { navController.popBackStack() },
                onFinished = { navController.popBackStack() },
            )
        }
        composable(StudyShelfRoutes.DASHBOARD) {
            DashboardRoute(
                onCreateNewPlan = {
                    navController.navigate(StudyShelfRoutes.NEW_PLAN)
                },
            )
        }
    }
}
