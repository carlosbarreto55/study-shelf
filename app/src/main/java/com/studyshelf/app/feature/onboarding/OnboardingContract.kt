package com.studyshelf.app.feature.onboarding

import com.studyshelf.app.core.designsystem.DefaultSubjectPalette
import com.studyshelf.app.core.designsystem.SubjectPaletteOption
import java.time.DayOfWeek
import java.time.LocalDate

enum class OnboardingStep(val index: Int, val label: String) {
    GOAL_INFO(0, "Objetivo"),
    DAILY_ROUTINE(1, "Meta diária"),
    SUBJECTS(2, "Matérias"),
    INITIAL_GOALS(3, "Primeiras metas"),
    ;

    val stepNumber: Int get() = index + 1

    companion object {
        val totalSteps: Int = entries.size
        fun fromIndex(index: Int): OnboardingStep =
            entries.getOrElse(index.coerceIn(0, entries.lastIndex)) { GOAL_INFO }
    }
}

data class DraftSubject(
    val tempId: Long,
    val name: String,
    val palette: SubjectPaletteOption,
)

data class DraftGoal(
    val tempId: Long,
    val subjectTempId: Long,
    val title: String,
    val scheduledDate: LocalDate,
)

data class OnboardingState(
    val today: LocalDate = LocalDate.now(),
    val currentStep: OnboardingStep = OnboardingStep.GOAL_INFO,
    val planTitle: String = "",
    val planSubtitle: String = "",
    val hasExamDate: Boolean = true,
    val examDate: LocalDate = today.plusDays(60),
    val dailyTargetMinutes: Int = 240,
    val selectedDaysOfWeek: Set<DayOfWeek> = setOf(
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
        DayOfWeek.FRIDAY,
        DayOfWeek.SATURDAY,
    ),
    val subjectNameInput: String = "",
    val selectedPalette: SubjectPaletteOption = DefaultSubjectPalette.first(),
    val draftSubjects: List<DraftSubject> = emptyList(),
    val goalTitleInput: String = "",
    val selectedSubjectTempId: Long? = null,
    val goalDate: LocalDate = today,
    val draftGoals: List<DraftGoal> = emptyList(),
    val validationError: String? = null,
    val isSaving: Boolean = false,
) {
    val progressFraction: Float
        get() = currentStep.stepNumber.toFloat() / OnboardingStep.totalSteps.toFloat()
}

sealed interface OnboardingIntent {
    data class UpdatePlanTitle(val value: String) : OnboardingIntent
    data class UpdatePlanSubtitle(val value: String) : OnboardingIntent
    data class ToggleHasExamDate(val enabled: Boolean) : OnboardingIntent
    data class SelectExamDate(val date: LocalDate) : OnboardingIntent

    data class AdjustDailyTarget(val deltaMinutes: Int) : OnboardingIntent
    data class ToggleDayOfWeek(val day: DayOfWeek) : OnboardingIntent

    data class UpdateSubjectNameInput(val value: String) : OnboardingIntent
    data class SelectSubjectPalette(val palette: SubjectPaletteOption) : OnboardingIntent
    data object AddDraftSubject : OnboardingIntent
    data class RemoveDraftSubject(val tempId: Long) : OnboardingIntent

    data class UpdateGoalTitleInput(val value: String) : OnboardingIntent
    data class SelectGoalSubject(val subjectTempId: Long) : OnboardingIntent
    data class SelectGoalDate(val date: LocalDate) : OnboardingIntent
    data object AddDraftGoal : OnboardingIntent
    data class RemoveDraftGoal(val tempId: Long) : OnboardingIntent

    data object NextStep : OnboardingIntent
    data object PreviousStep : OnboardingIntent
    data object FinishOnboarding : OnboardingIntent
}

sealed interface OnboardingEffect {
    data object NavigateToDashboard : OnboardingEffect
}
