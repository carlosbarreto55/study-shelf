package com.studyshelf.app.feature.dashboard

import com.studyshelf.app.core.designsystem.DefaultSubjectPalette
import com.studyshelf.app.core.designsystem.SubjectPaletteOption
import com.studyshelf.app.domain.model.QuestionSummary
import com.studyshelf.app.domain.model.StudyGoalWithSubject
import com.studyshelf.app.domain.model.StudyPlan
import com.studyshelf.app.domain.model.Subject
import com.studyshelf.app.domain.model.SubjectTimeSlice
import com.studyshelf.app.domain.model.SummaryPeriod
import java.time.DayOfWeek
import java.time.LocalDate

data class ActiveStudySession(
    val goalWithSubject: StudyGoalWithSubject,
    val startedAtMillis: Long,
    val accumulatedSeconds: Long = 0L,
    val lastResumedElapsedMillis: Long? = null,
    val isPaused: Boolean = false,
    val displayedElapsedSeconds: Long = 0L,
)

enum class FinishSessionOutcome {
    COMPLETED_ALL,
    PARTIAL_LEFT_SOMETHING,
}

data class FinishSessionDialogState(
    val goalWithSubject: StudyGoalWithSubject,
    val durationSeconds: Long,
    val outcome: FinishSessionOutcome = FinishSessionOutcome.COMPLETED_ALL,
    val pendingNote: String = "",
    val includeQuestions: Boolean = false,
    val correctQuestionsInput: String = "",
    val wrongQuestionsInput: String = "",
    val error: String? = null,
)

data class GoalEditorDialogState(
    val editingGoalId: Long? = null,
    val title: String = "",
    val selectedSubjectId: Long? = null,
    val scheduledDate: LocalDate = LocalDate.now(),
    val showNewSubjectInline: Boolean = false,
    val newSubjectName: String = "",
    val newSubjectPalette: SubjectPaletteOption = DefaultSubjectPalette.first(),
    val error: String? = null,
)

data class QuestionLogDialogState(
    val date: LocalDate = LocalDate.now(),
    val selectedSubjectId: Long? = null,
    val totalInput: String = "",
    val correctInput: String = "",
    val wrongInput: String = "",
    val error: String? = null,
) {
    val parsedTotal: Int get() = totalInput.toIntOrNull() ?: 0
    val parsedCorrect: Int get() = correctInput.toIntOrNull() ?: 0
    val parsedWrong: Int get() = wrongInput.toIntOrNull() ?: 0

    val previewAccuracyPercent: Int?
        get() = if (parsedTotal > 0 && parsedCorrect + parsedWrong == parsedTotal) {
            ((parsedCorrect * 100.0) / parsedTotal).toInt()
        } else {
            null
        }
}

data class PlanSettingsDialogState(
    val title: String = "",
    val subtitle: String = "",
    val hasExamDate: Boolean = false,
    val examDate: LocalDate = LocalDate.now().plusDays(60),
    val defaultDailyTargetMinutes: Int = StudyPlan.DEFAULT_DAILY_TARGET_MINUTES,
    val newSubjectName: String = "",
    val newSubjectPalette: SubjectPaletteOption = DefaultSubjectPalette.first(),
    val error: String? = null,
)

data class PlanEditorDialogState(
    val editingPlanId: Long,
    val title: String,
    val subtitle: String,
    val hasExamDate: Boolean,
    val examDate: LocalDate,
    val defaultDailyTargetMinutes: Int,
    val selectedDaysOfWeek: Set<DayOfWeek>,
    val isActive: Boolean,
    val error: String? = null,
)

data class SubjectQuestionBreakdown(
    val subjectName: String,
    val accentColorHex: Long,
    val totalCount: Int,
    val correctCount: Int,
    val wrongCount: Int,
)

data class DashboardState(
    val plan: StudyPlan? = null,
    val plans: List<StudyPlan> = emptyList(),
    val today: LocalDate = LocalDate.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val weekStartDate: LocalDate = LocalDate.now(),
    val datesWithGoalsInWeek: Set<LocalDate> = emptySet(),
    val subjects: List<Subject> = emptyList(),
    val scheduledGoalsForSelectedDate: List<StudyGoalWithSubject> = emptyList(),
    val pendingGoals: List<StudyGoalWithSubject> = emptyList(),
    val totalGoalsCount: Int = 0,
    val completedGoalsCount: Int = 0,
    val dailyTargetMinutes: Int = StudyPlan.DEFAULT_DAILY_TARGET_MINUTES,
    val studiedSelectedDateSeconds: Long = 0L,
    val activeSession: ActiveStudySession? = null,
    val summaryPeriod: SummaryPeriod = SummaryPeriod.DAY,
    val subjectTimeSlices: List<SubjectTimeSlice> = emptyList(),
    val summaryTotalStudySeconds: Long = 0L,
    val questionSummary: QuestionSummary = QuestionSummary(),
    val questionBreakdownBySubject: List<SubjectQuestionBreakdown> = emptyList(),
    val finishSessionDialog: FinishSessionDialogState? = null,
    val goalEditorDialog: GoalEditorDialogState? = null,
    val questionLogDialog: QuestionLogDialogState? = null,
    val planSettingsDialog: PlanSettingsDialogState? = null,
    val showPlansDialog: Boolean = false,
    val planEditorDialog: PlanEditorDialogState? = null,
) {
    val displayedDayGoals: List<StudyGoalWithSubject>
        get() {
            val scheduledIds = scheduledGoalsForSelectedDate.map { it.goal.id }.toSet()
            val carriedOver = if (selectedDate == today) {
                pendingGoals.filter { it.goal.id !in scheduledIds }
            } else {
                emptyList()
            }
            return scheduledGoalsForSelectedDate + carriedOver
        }

    val carriedOverPendingCount: Int
        get() {
            if (selectedDate != today) return 0
            val scheduledIds = scheduledGoalsForSelectedDate.map { it.goal.id }.toSet()
            return pendingGoals.count { it.goal.id !in scheduledIds }
        }

    val effectiveStudiedSecondsForSelectedDate: Long
        get() {
            val liveExtra = if (selectedDate == today) {
                activeSession?.displayedElapsedSeconds ?: 0L
            } else {
                0L
            }
            return studiedSelectedDateSeconds + liveExtra
        }

    val dailyTargetSeconds: Long
        get() = dailyTargetMinutes * 60L

    val remainingSecondsForDailyTarget: Long
        get() = (dailyTargetSeconds - effectiveStudiedSecondsForSelectedDate).coerceAtLeast(0L)

    val dailyProgressFraction: Float
        get() = if (dailyTargetSeconds > 0L) {
            (effectiveStudiedSecondsForSelectedDate.toFloat() / dailyTargetSeconds.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
}

sealed interface DashboardIntent {
    data object RefreshCurrentDate : DashboardIntent
    data object JumpToToday : DashboardIntent
    data class SelectDate(val date: LocalDate) : DashboardIntent
    data object PreviousWeek : DashboardIntent
    data object NextWeek : DashboardIntent
    data class AdjustDailyTarget(val deltaMinutes: Int) : DashboardIntent

    data object OpenPlansDialog : DashboardIntent
    data object DismissPlansDialog : DashboardIntent
    data class SelectPlan(val planId: Long) : DashboardIntent
    data class OpenEditPlanDialog(val plan: StudyPlan) : DashboardIntent
    data class UpdatePlanEditorTitle(val value: String) : DashboardIntent
    data class UpdatePlanEditorSubtitle(val value: String) : DashboardIntent
    data class TogglePlanEditorHasExamDate(val enabled: Boolean) : DashboardIntent
    data class SelectPlanEditorExamDate(val date: LocalDate) : DashboardIntent
    data class AdjustPlanEditorDailyTarget(val deltaMinutes: Int) : DashboardIntent
    data class TogglePlanEditorDayOfWeek(val day: DayOfWeek) : DashboardIntent
    data object SavePlanEditor : DashboardIntent
    data object DismissPlanEditor : DashboardIntent
    data class DeletePlan(val planId: Long) : DashboardIntent

    data class StartSession(val goalWithSubject: StudyGoalWithSubject) : DashboardIntent
    data object TogglePauseSession : DashboardIntent
    data object DiscardActiveSession : DashboardIntent
    data object RequestFinishSession : DashboardIntent

    data class SelectFinishOutcome(val outcome: FinishSessionOutcome) : DashboardIntent
    data class UpdateFinishPendingNote(val note: String) : DashboardIntent
    data class ToggleIncludeQuestionsOnFinish(val enabled: Boolean) : DashboardIntent
    data class UpdateFinishCorrectQuestions(val value: String) : DashboardIntent
    data class UpdateFinishWrongQuestions(val value: String) : DashboardIntent
    data object DismissFinishDialog : DashboardIntent
    data object ConfirmFinishSession : DashboardIntent

    data class OpenNewGoalDialog(val presetDate: LocalDate? = null) : DashboardIntent
    data class OpenEditGoalDialog(val goalWithSubject: StudyGoalWithSubject) : DashboardIntent
    data class UpdateGoalEditorTitle(val title: String) : DashboardIntent
    data class SelectGoalEditorSubject(val subjectId: Long) : DashboardIntent
    data class SelectGoalEditorDate(val date: LocalDate) : DashboardIntent
    data class ToggleInlineNewSubject(val show: Boolean) : DashboardIntent
    data class UpdateInlineSubjectName(val name: String) : DashboardIntent
    data class SelectInlineSubjectPalette(val palette: SubjectPaletteOption) : DashboardIntent
    data object CreateInlineSubject : DashboardIntent
    data object SaveGoalEditor : DashboardIntent
    data class DeleteGoal(val goalId: Long) : DashboardIntent
    data object DismissGoalEditor : DashboardIntent

    data object OpenQuestionLogDialog : DashboardIntent
    data class SelectQuestionLogSubject(val subjectId: Long?) : DashboardIntent
    data class UpdateQuestionLogTotal(val value: String) : DashboardIntent
    data class UpdateQuestionLogCorrect(val value: String) : DashboardIntent
    data class UpdateQuestionLogWrong(val value: String) : DashboardIntent
    data object SaveQuestionLog : DashboardIntent
    data object DismissQuestionLogDialog : DashboardIntent

    data object OpenPlanSettingsDialog : DashboardIntent
    data class UpdatePlanSettingsTitle(val value: String) : DashboardIntent
    data class UpdatePlanSettingsSubtitle(val value: String) : DashboardIntent
    data class TogglePlanSettingsExamDate(val enabled: Boolean) : DashboardIntent
    data class SelectPlanSettingsExamDate(val date: LocalDate) : DashboardIntent
    data class AdjustPlanSettingsDefaultTarget(val deltaMinutes: Int) : DashboardIntent
    data class UpdatePlanSettingsNewSubjectName(val value: String) : DashboardIntent
    data class SelectPlanSettingsNewSubjectPalette(val palette: SubjectPaletteOption) : DashboardIntent
    data object AddSubjectFromPlanSettings : DashboardIntent
    data class DeleteSubjectFromPlanSettings(val subjectId: Long) : DashboardIntent
    data object SavePlanSettings : DashboardIntent
    data object DismissPlanSettingsDialog : DashboardIntent

    data class SelectSummaryPeriod(val period: SummaryPeriod) : DashboardIntent
}

sealed interface DashboardEffect {
    data class ShowMessage(val message: String) : DashboardEffect
}
