package com.studyshelf.app.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studyshelf.app.domain.repository.StudyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

sealed interface AppStartDestination {
    data object Loading : AppStartDestination
    data object Onboarding : AppStartDestination
    data object Dashboard : AppStartDestination
}

@HiltViewModel
class AppRootViewModel @Inject constructor(
    studyRepository: StudyRepository,
) : ViewModel() {

    val startDestination: StateFlow<AppStartDestination> =
        studyRepository.observePlan()
            .map { plan ->
                if (plan != null && plan.onboardingCompleted) {
                    AppStartDestination.Dashboard
                } else {
                    AppStartDestination.Onboarding
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = AppStartDestination.Loading,
            )
}
