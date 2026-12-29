package com.studyshelf.app.feature.onboarding

import androidx.lifecycle.viewModelScope
import com.studyshelf.app.core.designsystem.DefaultSubjectPalette
import com.studyshelf.app.core.mvi.MviViewModel
import com.studyshelf.app.core.time.TimeProvider
import com.studyshelf.app.domain.model.StudyPlan
import com.studyshelf.app.domain.model.Subject
import com.studyshelf.app.domain.repository.StudyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val studyRepository: StudyRepository,
    private val timeProvider: TimeProvider,
) : MviViewModel<OnboardingState, OnboardingIntent, OnboardingEffect>(
    initialState = run {
        val today = timeProvider.today()
        OnboardingState(
            today = today,
            examDate = today.plusDays(60),
            goalDate = today,
        )
    },
) {
    private var nextTempId: Long = 1L

    override fun onIntent(intent: OnboardingIntent) {
        when (intent) {
            is OnboardingIntent.UpdatePlanTitle -> updateState {
                copy(planTitle = intent.value, validationError = null)
            }

            is OnboardingIntent.UpdatePlanSubtitle -> updateState {
                copy(planSubtitle = intent.value)
            }

            is OnboardingIntent.ToggleHasExamDate -> updateState {
                copy(hasExamDate = intent.enabled, validationError = null)
            }

            is OnboardingIntent.SelectExamDate -> updateState {
                copy(examDate = intent.date, hasExamDate = true, validationError = null)
            }

            is OnboardingIntent.AdjustDailyTarget -> updateState {
                val updated = (dailyTargetMinutes + intent.deltaMinutes).coerceIn(30, 12 * 60)
                copy(dailyTargetMinutes = updated, validationError = null)
            }

            is OnboardingIntent.ToggleDayOfWeek -> updateState {
                val updated = if (intent.day in selectedDaysOfWeek) {
                    selectedDaysOfWeek - intent.day
                } else {
                    selectedDaysOfWeek + intent.day
                }
                copy(selectedDaysOfWeek = updated, validationError = null)
            }

            is OnboardingIntent.UpdateSubjectNameInput -> updateState {
                copy(subjectNameInput = intent.value, validationError = null)
            }

            is OnboardingIntent.SelectSubjectPalette -> updateState {
                copy(selectedPalette = intent.palette)
            }

            OnboardingIntent.AddDraftSubject -> addDraftSubject()

            is OnboardingIntent.RemoveDraftSubject -> removeDraftSubject(intent.tempId)

            is OnboardingIntent.UpdateGoalTitleInput -> updateState {
                copy(goalTitleInput = intent.value, validationError = null)
            }

            is OnboardingIntent.SelectGoalSubject -> updateState {
                copy(selectedSubjectTempId = intent.subjectTempId, validationError = null)
            }

            is OnboardingIntent.SelectGoalDate -> updateState {
                copy(goalDate = intent.date)
            }

            OnboardingIntent.AddDraftGoal -> addDraftGoal()

            is OnboardingIntent.RemoveDraftGoal -> updateState {
                copy(draftGoals = draftGoals.filterNot { it.tempId == intent.tempId })
            }

            OnboardingIntent.NextStep -> handleNextStep()
            OnboardingIntent.PreviousStep -> handlePreviousStep()
            OnboardingIntent.FinishOnboarding -> finishOnboarding()
        }
    }

    private fun addDraftSubject() {
        val trimmed = currentState.subjectNameInput.trim()
        if (trimmed.isEmpty()) {
            updateState { copy(validationError = "Digite o nome da matéria antes de adicionar.") }
            return
        }
        val alreadyExists = currentState.draftSubjects.any {
            it.name.equals(trimmed, ignoreCase = true)
        }
        if (alreadyExists) {
            updateState { copy(validationError = "Essa matéria já foi adicionada.") }
            return
        }

        val created = DraftSubject(
            tempId = nextTempId++,
            name = trimmed,
            palette = currentState.selectedPalette,
        )
        val nextPalette = DefaultSubjectPalette[
            (currentState.draftSubjects.size + 1) % DefaultSubjectPalette.size
        ]

        updateState {
            copy(
                draftSubjects = draftSubjects + created,
                subjectNameInput = "",
                selectedPalette = nextPalette,
                selectedSubjectTempId = selectedSubjectTempId ?: created.tempId,
                validationError = null,
            )
        }
    }

    private fun removeDraftSubject(tempId: Long) {
        updateState {
            val remainingSubjects = draftSubjects.filterNot { it.tempId == tempId }
            val remainingGoals = draftGoals.filterNot { it.subjectTempId == tempId }
            val newSelectedSubject = if (selectedSubjectTempId == tempId) {
                remainingSubjects.firstOrNull()?.tempId
            } else {
                selectedSubjectTempId
            }
            copy(
                draftSubjects = remainingSubjects,
                draftGoals = remainingGoals,
                selectedSubjectTempId = newSelectedSubject,
                validationError = null,
            )
        }
    }

    private fun addDraftGoal() {
        val trimmedTitle = currentState.goalTitleInput.trim()
        val subjectId = currentState.selectedSubjectTempId
            ?: currentState.draftSubjects.firstOrNull()?.tempId

        if (subjectId == null) {
            updateState { copy(validationError = "Adicione pelo menos uma matéria no passo anterior.") }
            return
        }
        if (trimmedTitle.isEmpty()) {
            updateState { copy(validationError = "Informe o tópico ou título da meta.") }
            return
        }

        val created = DraftGoal(
            tempId = nextTempId++,
            subjectTempId = subjectId,
            title = trimmedTitle,
            scheduledDate = currentState.goalDate,
        )
        updateState {
            copy(
                draftGoals = draftGoals + created,
                goalTitleInput = "",
                selectedSubjectTempId = subjectId,
                validationError = null,
            )
        }
    }

    private fun handleNextStep() {
        val state = currentState
        val error = when (state.currentStep) {
            OnboardingStep.GOAL_INFO -> {
                if (state.planTitle.trim().isEmpty()) {
                    "Dê um nome para o seu plano de estudos."
                } else {
                    null
                }
            }

            OnboardingStep.DAILY_ROUTINE -> {
                if (state.selectedDaysOfWeek.isEmpty()) {
                    "Selecione pelo menos um dia da semana para estudar."
                } else {
                    null
                }
            }

            OnboardingStep.SUBJECTS -> {
                if (state.draftSubjects.isEmpty()) {
                    "Adicione pelo menos uma matéria para continuar."
                } else {
                    null
                }
            }

            OnboardingStep.INITIAL_GOALS -> null
        }

        if (error != null) {
            updateState { copy(validationError = error) }
            return
        }

        if (state.currentStep == OnboardingStep.INITIAL_GOALS) {
            finishOnboarding()
        } else {
            val next = OnboardingStep.fromIndex(state.currentStep.index + 1)
            updateState {
                copy(
                    currentStep = next,
                    selectedSubjectTempId = selectedSubjectTempId ?: draftSubjects.firstOrNull()?.tempId,
                    validationError = null,
                )
            }
        }
    }

    private fun handlePreviousStep() {
        val prevIndex = currentState.currentStep.index - 1
        if (prevIndex >= 0) {
            updateState {
                copy(
                    currentStep = OnboardingStep.fromIndex(prevIndex),
                    validationError = null,
                )
            }
        }
    }

    private fun finishOnboarding() {
        val state = currentState
        if (state.isSaving) return

        if (state.planTitle.trim().isEmpty()) {
            updateState {
                copy(
                    currentStep = OnboardingStep.GOAL_INFO,
                    validationError = "Dê um nome para o seu plano de estudos.",
                )
            }
            return
        }
        if (state.draftSubjects.isEmpty()) {
            updateState {
                copy(
                    currentStep = OnboardingStep.SUBJECTS,
                    validationError = "Adicione pelo menos uma matéria antes de finalizar.",
                )
            }
            return
        }

        updateState { copy(isSaving = true, validationError = null) }

        viewModelScope.launch {
            try {
                val plan = StudyPlan(
                    title = state.planTitle.trim(),
                    subtitle = state.planSubtitle.trim(),
                    examDate = if (state.hasExamDate) state.examDate else null,
                    defaultDailyTargetMinutes = state.dailyTargetMinutes,
                    studyDaysOfWeek = state.selectedDaysOfWeek,
                    onboardingCompleted = true,
                    isActive = true,
                )
                val planId = studyRepository.createPlan(plan, activate = true)

                val tempToRealSubjectId = mutableMapOf<Long, Long>()
                state.draftSubjects.forEach { draft ->
                    val realId = studyRepository.saveSubject(
                        Subject(
                            planId = planId,
                            name = draft.name,
                            cardColorHex = draft.palette.cardColorHex,
                            accentColorHex = draft.palette.accentColorHex,
                        )
                    )
                    tempToRealSubjectId[draft.tempId] = realId
                }

                state.draftGoals.forEach { draftGoal ->
                    val realSubjectId = tempToRealSubjectId[draftGoal.subjectTempId]
                    if (realSubjectId != null) {
                        studyRepository.createGoal(
                            planId = planId,
                            subjectId = realSubjectId,
                            title = draftGoal.title,
                            scheduledDate = draftGoal.scheduledDate,
                        )
                    }
                }

                updateState { copy(isSaving = false) }
                emitEffect(OnboardingEffect.NavigateToDashboard)
            } catch (e: Exception) {
                updateState {
                    copy(
                        isSaving = false,
                        validationError = "Não foi possível salvar seu plano. Tente novamente.",
                    )
                }
            }
        }
    }
}
