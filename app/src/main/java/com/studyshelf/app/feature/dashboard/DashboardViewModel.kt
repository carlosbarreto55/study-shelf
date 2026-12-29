package com.studyshelf.app.feature.dashboard

import androidx.lifecycle.viewModelScope
import com.studyshelf.app.core.designsystem.DefaultSubjectPalette
import com.studyshelf.app.core.mvi.MviViewModel
import com.studyshelf.app.core.time.TimeProvider
import com.studyshelf.app.domain.model.GoalStatus
import com.studyshelf.app.domain.model.QuestionLog
import com.studyshelf.app.domain.model.QuestionSummary
import com.studyshelf.app.domain.model.StudyGoalWithSubject
import com.studyshelf.app.domain.model.StudyPlan
import com.studyshelf.app.domain.model.StudySession
import com.studyshelf.app.domain.model.Subject
import com.studyshelf.app.domain.model.SubjectTimeSlice
import com.studyshelf.app.domain.model.SummaryPeriod
import com.studyshelf.app.domain.repository.StudyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val studyRepository: StudyRepository,
    private val timeProvider: TimeProvider,
) : MviViewModel<DashboardState, DashboardIntent, DashboardEffect>(
    initialState = run {
        val today = timeProvider.today()
        DashboardState(
            today = today,
            selectedDate = today,
            weekStartDate = sundayOfWeek(today),
        )
    },
) {
    private val selectedDateFlow = MutableStateFlow(currentState.selectedDate)
    private val weekStartFlow = MutableStateFlow(currentState.weekStartDate)
    private val summaryPeriodFlow = MutableStateFlow(SummaryPeriod.DAY)
    private val activePlanIdFlow = studyRepository.observeActivePlan()
        .map { it?.id }
        .distinctUntilChanged()
    private var timerTickerJob: Job? = null

    init {
        observePlans()
        observeCoreData()
        observeSelectedDateData()
        observeWeekIndicators()
        observeSummaryAnalytics()
    }

    private fun observePlans() {
        viewModelScope.launch {
            combine(
                studyRepository.observePlans(),
                studyRepository.observeActivePlan(),
            ) { plans, activePlan ->
                plans to activePlan
            }.collect { (plans, activePlan) ->
                updateState {
                    copy(
                        plans = plans,
                        plan = activePlan,
                    )
                }
            }
        }
    }

    private fun observeCoreData() {
        viewModelScope.launch {
            activePlanIdFlow.flatMapLatest { planId ->
                if (planId == null) {
                    flowOf(CoreSnapshot(emptyList(), emptyList(), emptyList()))
                } else {
                    combine(
                        studyRepository.observeSubjects(planId),
                        studyRepository.observeAllGoals(planId),
                        studyRepository.observePendingGoals(planId),
                    ) { subjects, allGoals, pendingGoals ->
                        CoreSnapshot(subjects, allGoals, pendingGoals)
                    }
                }
            }.collect { snap ->
                updateState {
                    copy(
                        subjects = snap.subjects,
                        pendingGoals = snap.pendingGoals,
                        totalGoalsCount = snap.allGoals.size,
                        completedGoalsCount = snap.allGoals.count { it.goal.status == GoalStatus.COMPLETED },
                    )
                }
            }
        }
    }

    private fun observeSelectedDateData() {
        viewModelScope.launch {
            combine(activePlanIdFlow, selectedDateFlow) { planId, date -> planId to date }
                .flatMapLatest { (planId, date) ->
                    if (planId == null) {
                        flowOf(Triple(emptyList(), StudyPlan.DEFAULT_DAILY_TARGET_MINUTES, 0L))
                    } else {
                        combine(
                            studyRepository.observeGoalsForDate(planId, date),
                            studyRepository.observeDailyTargetMinutes(planId, date),
                            studyRepository.observeSessionsForDate(planId, date),
                        ) { goals, targetMinutes, sessions ->
                            Triple(goals, targetMinutes, sessions.sumOf { it.durationSeconds })
                        }
                    }
                }.collect { (goals, targetMinutes, studiedSeconds) ->
                    updateState {
                        copy(
                            scheduledGoalsForSelectedDate = goals,
                            dailyTargetMinutes = targetMinutes,
                            studiedSelectedDateSeconds = studiedSeconds,
                        )
                    }
                }
        }
    }

    private fun observeWeekIndicators() {
        viewModelScope.launch {
            combine(activePlanIdFlow, weekStartFlow) { planId, weekStart -> planId to weekStart }
                .flatMapLatest { (planId, weekStart) ->
                    if (planId == null) {
                        flowOf(emptySet())
                    } else {
                        studyRepository.observeScheduledDatesInRange(
                            planId = planId,
                            start = weekStart,
                            end = weekStart.plusDays(6),
                        )
                    }
                }.collect { dates ->
                    updateState { copy(datesWithGoalsInWeek = dates) }
                }
        }
    }

    private fun observeSummaryAnalytics() {
        viewModelScope.launch {
            combine(
                activePlanIdFlow,
                selectedDateFlow,
                summaryPeriodFlow,
            ) { planId, date, period ->
                Triple(planId, date, period)
            }.flatMapLatest { (planId, date, period) ->
                if (planId == null) {
                    flowOf(Triple(emptyList(), emptyList(), emptyList()))
                } else {
                    val sessionsFlow = when (period) {
                        SummaryPeriod.DAY -> studyRepository.observeSessionsForDate(planId, date)
                        SummaryPeriod.WEEK -> {
                            val start = sundayOfWeek(date)
                            studyRepository.observeSessionsInRange(planId, start, start.plusDays(6))
                        }
                        SummaryPeriod.ALL_PLAN -> studyRepository.observeAllSessions(planId)
                    }
                    val questionsFlow = when (period) {
                        SummaryPeriod.DAY -> studyRepository.observeQuestionLogsForDate(planId, date)
                        SummaryPeriod.WEEK -> {
                            val start = sundayOfWeek(date)
                            studyRepository.observeQuestionLogsInRange(planId, start, start.plusDays(6))
                        }
                        SummaryPeriod.ALL_PLAN -> studyRepository.observeAllQuestionLogs(planId)
                    }
                    combine(
                        sessionsFlow,
                        questionsFlow,
                        studyRepository.observeSubjects(planId),
                    ) { sessions, questions, subjects ->
                        Triple(sessions, questions, subjects)
                    }
                }
            }.collect { (sessions, questions, subjects) ->
                val subjectById = subjects.associateBy { it.id }
                val durationBySubjectId = sessions
                    .groupBy { it.subjectId }
                    .mapValues { (_, list) -> list.sumOf { it.durationSeconds } }
                val questionsBySubjectId = questions
                    .filter { it.subjectId != null }
                    .groupBy { it.subjectId!! }
                    .mapValues { (_, list) ->
                        QuestionSummary(
                            totalCount = list.sumOf { it.totalCount },
                            correctCount = list.sumOf { it.correctCount },
                            wrongCount = list.sumOf { it.wrongCount },
                        )
                    }

                val relevantSubjectIds = durationBySubjectId.keys + questionsBySubjectId.keys
                val slices = relevantSubjectIds
                    .mapNotNull { subjectId ->
                        val subject = subjectById[subjectId] ?: return@mapNotNull null
                        val seconds = durationBySubjectId[subjectId] ?: 0L
                        val subjectQuestions = questionsBySubjectId[subjectId] ?: QuestionSummary()
                        if (seconds > 0L || subjectQuestions.totalCount > 0) {
                            SubjectTimeSlice(
                                subject = subject,
                                durationSeconds = seconds,
                                questionSummary = subjectQuestions,
                            )
                        } else {
                            null
                        }
                    }
                    .sortedWith(
                        compareByDescending<SubjectTimeSlice> { it.durationSeconds }
                            .thenByDescending { it.questionSummary.totalCount }
                            .thenBy { it.subject.name.lowercase() }
                    )

                val questionSummary = QuestionSummary(
                    totalCount = questions.sumOf { it.totalCount },
                    correctCount = questions.sumOf { it.correctCount },
                    wrongCount = questions.sumOf { it.wrongCount },
                )

                val questionBreakdown = questions
                    .groupBy { it.subjectId }
                    .map { (subjectId, logs) ->
                        val subject = subjectId?.let { subjectById[it] }
                        SubjectQuestionBreakdown(
                            subjectName = subject?.name ?: "Geral",
                            accentColorHex = subject?.accentColorHex ?: 0xFF9E2A5B,
                            totalCount = logs.sumOf { it.totalCount },
                            correctCount = logs.sumOf { it.correctCount },
                            wrongCount = logs.sumOf { it.wrongCount },
                        )
                    }
                    .filter { it.totalCount > 0 }
                    .sortedByDescending { it.totalCount }

                updateState {
                    copy(
                        subjectTimeSlices = slices,
                        summaryTotalStudySeconds = slices.sumOf { it.durationSeconds },
                        questionSummary = questionSummary,
                        questionBreakdownBySubject = questionBreakdown,
                    )
                }
            }
        }
    }

    override fun onIntent(intent: DashboardIntent) {
        when (intent) {
            DashboardIntent.RefreshCurrentDate -> refreshCurrentDate()
            DashboardIntent.JumpToToday -> jumpToToday()
            is DashboardIntent.SelectDate -> selectDate(intent.date)
            DashboardIntent.PreviousWeek -> shiftWeek(-7)
            DashboardIntent.NextWeek -> shiftWeek(7)
            is DashboardIntent.AdjustDailyTarget -> adjustDailyTarget(intent.deltaMinutes)

            DashboardIntent.OpenPlansDialog -> updateState { copy(showPlansDialog = true) }
            DashboardIntent.DismissPlansDialog -> updateState { copy(showPlansDialog = false) }
            is DashboardIntent.SelectPlan -> selectPlan(intent.planId)
            is DashboardIntent.OpenEditPlanDialog -> openEditPlanDialog(intent.plan)
            is DashboardIntent.UpdatePlanEditorTitle -> updatePlanEditor {
                copy(title = intent.value, error = null)
            }
            is DashboardIntent.UpdatePlanEditorSubtitle -> updatePlanEditor {
                copy(subtitle = intent.value)
            }
            is DashboardIntent.TogglePlanEditorHasExamDate -> updatePlanEditor {
                copy(hasExamDate = intent.enabled, error = null)
            }
            is DashboardIntent.SelectPlanEditorExamDate -> updatePlanEditor {
                copy(examDate = intent.date, hasExamDate = true, error = null)
            }
            is DashboardIntent.AdjustPlanEditorDailyTarget -> updatePlanEditor {
                val updated = (defaultDailyTargetMinutes + intent.deltaMinutes).coerceIn(30, 16 * 60)
                copy(defaultDailyTargetMinutes = updated, error = null)
            }
            is DashboardIntent.TogglePlanEditorDayOfWeek -> updatePlanEditor {
                val updated = if (intent.day in selectedDaysOfWeek) {
                    selectedDaysOfWeek - intent.day
                } else {
                    selectedDaysOfWeek + intent.day
                }
                copy(selectedDaysOfWeek = updated, error = null)
            }
            DashboardIntent.SavePlanEditor -> savePlanEditor()
            DashboardIntent.DismissPlanEditor -> updateState { copy(planEditorDialog = null) }
            is DashboardIntent.DeletePlan -> deletePlan(intent.planId)

            is DashboardIntent.StartSession -> startSession(intent.goalWithSubject)
            DashboardIntent.TogglePauseSession -> togglePauseSession()
            DashboardIntent.DiscardActiveSession -> discardActiveSession()
            DashboardIntent.RequestFinishSession -> requestFinishSession()

            is DashboardIntent.SelectFinishOutcome -> updateFinishDialog {
                copy(outcome = intent.outcome, error = null)
            }
            is DashboardIntent.UpdateFinishPendingNote -> updateFinishDialog {
                copy(pendingNote = intent.note)
            }
            is DashboardIntent.ToggleIncludeQuestionsOnFinish -> updateFinishDialog {
                copy(includeQuestions = intent.enabled, error = null)
            }
            is DashboardIntent.UpdateFinishCorrectQuestions -> updateFinishDialog {
                copy(correctQuestionsInput = intent.value.filter(Char::isDigit).take(4), error = null)
            }
            is DashboardIntent.UpdateFinishWrongQuestions -> updateFinishDialog {
                copy(wrongQuestionsInput = intent.value.filter(Char::isDigit).take(4), error = null)
            }
            DashboardIntent.DismissFinishDialog -> updateState { copy(finishSessionDialog = null) }
            DashboardIntent.ConfirmFinishSession -> confirmFinishSession()

            is DashboardIntent.OpenNewGoalDialog -> openNewGoalDialog(intent.presetDate)
            is DashboardIntent.OpenEditGoalDialog -> openEditGoalDialog(intent.goalWithSubject)
            is DashboardIntent.UpdateGoalEditorTitle -> updateGoalEditor {
                copy(title = intent.title, error = null)
            }
            is DashboardIntent.SelectGoalEditorSubject -> updateGoalEditor {
                copy(selectedSubjectId = intent.subjectId, error = null)
            }
            is DashboardIntent.SelectGoalEditorDate -> updateGoalEditor {
                copy(scheduledDate = intent.date)
            }
            is DashboardIntent.ToggleInlineNewSubject -> updateGoalEditor {
                copy(showNewSubjectInline = intent.show, error = null)
            }
            is DashboardIntent.UpdateInlineSubjectName -> updateGoalEditor {
                copy(newSubjectName = intent.name, error = null)
            }
            is DashboardIntent.SelectInlineSubjectPalette -> updateGoalEditor {
                copy(newSubjectPalette = intent.palette)
            }
            DashboardIntent.CreateInlineSubject -> createInlineSubject()
            DashboardIntent.SaveGoalEditor -> saveGoalEditor()
            is DashboardIntent.DeleteGoal -> deleteGoal(intent.goalId)
            DashboardIntent.DismissGoalEditor -> updateState { copy(goalEditorDialog = null) }

            DashboardIntent.OpenQuestionLogDialog -> openQuestionLogDialog()
            is DashboardIntent.SelectQuestionLogSubject -> updateQuestionLogDialog {
                copy(selectedSubjectId = intent.subjectId, error = null)
            }
            is DashboardIntent.UpdateQuestionLogTotal -> handleQuestionLogTotalChange(intent.value)
            is DashboardIntent.UpdateQuestionLogCorrect -> handleQuestionLogCorrectChange(intent.value)
            is DashboardIntent.UpdateQuestionLogWrong -> handleQuestionLogWrongChange(intent.value)
            DashboardIntent.SaveQuestionLog -> saveQuestionLog()
            DashboardIntent.DismissQuestionLogDialog -> updateState { copy(questionLogDialog = null) }

            DashboardIntent.OpenPlanSettingsDialog -> openPlanSettingsDialog()
            is DashboardIntent.UpdatePlanSettingsTitle -> updatePlanSettings {
                copy(title = intent.value, error = null)
            }
            is DashboardIntent.UpdatePlanSettingsSubtitle -> updatePlanSettings {
                copy(subtitle = intent.value)
            }
            is DashboardIntent.TogglePlanSettingsExamDate -> updatePlanSettings {
                copy(hasExamDate = intent.enabled)
            }
            is DashboardIntent.SelectPlanSettingsExamDate -> updatePlanSettings {
                copy(examDate = intent.date, hasExamDate = true)
            }
            is DashboardIntent.AdjustPlanSettingsDefaultTarget -> updatePlanSettings {
                copy(defaultDailyTargetMinutes = (defaultDailyTargetMinutes + intent.deltaMinutes).coerceIn(30, 16 * 60))
            }
            is DashboardIntent.UpdatePlanSettingsNewSubjectName -> updatePlanSettings {
                copy(newSubjectName = intent.value, error = null)
            }
            is DashboardIntent.SelectPlanSettingsNewSubjectPalette -> updatePlanSettings {
                copy(newSubjectPalette = intent.palette)
            }
            DashboardIntent.AddSubjectFromPlanSettings -> addSubjectFromPlanSettings()
            is DashboardIntent.DeleteSubjectFromPlanSettings -> deleteSubjectFromPlanSettings(intent.subjectId)
            DashboardIntent.SavePlanSettings -> savePlanSettings()
            DashboardIntent.DismissPlanSettingsDialog -> updateState { copy(planSettingsDialog = null) }

            is DashboardIntent.SelectSummaryPeriod -> {
                summaryPeriodFlow.value = intent.period
                updateState { copy(summaryPeriod = intent.period) }
            }
        }
    }

    private fun refreshCurrentDate() {
        val latestToday = timeProvider.today()
        val previousToday = currentState.today
        if (latestToday == previousToday) return

        val wasViewingOldToday = currentState.selectedDate == previousToday
        if (wasViewingOldToday) {
            val newWeekStart = sundayOfWeek(latestToday)
            selectedDateFlow.value = latestToday
            weekStartFlow.value = newWeekStart
            updateState {
                copy(
                    today = latestToday,
                    selectedDate = latestToday,
                    weekStartDate = newWeekStart,
                )
            }
        } else {
            updateState { copy(today = latestToday) }
        }
    }

    private fun jumpToToday() {
        val latestToday = timeProvider.today()
        val newWeekStart = sundayOfWeek(latestToday)
        selectedDateFlow.value = latestToday
        weekStartFlow.value = newWeekStart
        updateState {
            copy(
                today = latestToday,
                selectedDate = latestToday,
                weekStartDate = newWeekStart,
            )
        }
    }

    private fun selectDate(date: LocalDate) {
        val latestToday = timeProvider.today()
        val newWeekStart = sundayOfWeek(date)
        selectedDateFlow.value = date
        weekStartFlow.value = newWeekStart
        updateState {
            copy(
                today = latestToday,
                selectedDate = date,
                weekStartDate = newWeekStart,
            )
        }
    }

    private fun shiftWeek(days: Long) {
        val newSelected = currentState.selectedDate.plusDays(days)
        selectDate(newSelected)
    }

    private fun adjustDailyTarget(deltaMinutes: Int) {
        val planId = currentState.plan?.id ?: return
        val date = currentState.selectedDate
        val updated = (currentState.dailyTargetMinutes + deltaMinutes).coerceIn(30, 16 * 60)
        viewModelScope.launch {
            studyRepository.setDailyTargetMinutes(planId, date, updated)
        }
    }

    private fun selectPlan(planId: Long) {
        if (currentState.plan?.id == planId) {
            updateState { copy(showPlansDialog = false) }
            return
        }
        if (currentState.activeSession != null) {
            emitEffect(DashboardEffect.ShowMessage("Finalize ou descarte a sessão atual antes de trocar de plano."))
            return
        }
        viewModelScope.launch {
            studyRepository.setActivePlan(planId)
            updateState { copy(showPlansDialog = false) }
        }
    }

    private fun openEditPlanDialog(plan: StudyPlan) {
        val today = timeProvider.today()
        updateState {
            copy(
                showPlansDialog = false,
                planEditorDialog = PlanEditorDialogState(
                    editingPlanId = plan.id,
                    title = plan.title,
                    subtitle = plan.subtitle,
                    hasExamDate = plan.examDate != null,
                    examDate = plan.examDate ?: today.plusDays(60),
                    defaultDailyTargetMinutes = plan.defaultDailyTargetMinutes,
                    selectedDaysOfWeek = plan.studyDaysOfWeek,
                    isActive = plan.isActive,
                ),
            )
        }
    }

    private fun savePlanEditor() {
        val dialog = currentState.planEditorDialog ?: return
        val trimmedTitle = dialog.title.trim()
        if (trimmedTitle.isEmpty()) {
            updatePlanEditor { copy(error = "Dê um nome para o plano de estudos.") }
            return
        }
        if (dialog.selectedDaysOfWeek.isEmpty()) {
            updatePlanEditor { copy(error = "Selecione pelo menos um dia da semana.") }
            return
        }

        viewModelScope.launch {
            studyRepository.updatePlan(
                StudyPlan(
                    id = dialog.editingPlanId,
                    title = trimmedTitle,
                    subtitle = dialog.subtitle.trim(),
                    examDate = if (dialog.hasExamDate) dialog.examDate else null,
                    defaultDailyTargetMinutes = dialog.defaultDailyTargetMinutes,
                    studyDaysOfWeek = dialog.selectedDaysOfWeek,
                    onboardingCompleted = true,
                    isActive = dialog.isActive,
                )
            )
            updateState { copy(planEditorDialog = null) }
            emitEffect(DashboardEffect.ShowMessage("Plano atualizado."))
        }
    }

    private fun deletePlan(planId: Long) {
        if (currentState.plans.size <= 1) {
            emitEffect(DashboardEffect.ShowMessage("Você precisa manter pelo menos um plano de estudos."))
            return
        }
        if (currentState.activeSession != null && currentState.plan?.id == planId) {
            emitEffect(DashboardEffect.ShowMessage("Finalize ou descarte a sessão atual antes de excluir este plano."))
            return
        }
        viewModelScope.launch {
            studyRepository.deletePlan(planId)
            emitEffect(DashboardEffect.ShowMessage("Plano removido."))
        }
    }

    private fun startSession(goalWithSubject: StudyGoalWithSubject) {
        val active = currentState.activeSession
        if (active != null && active.goalWithSubject.goal.id == goalWithSubject.goal.id) {
            if (active.isPaused) {
                togglePauseSession()
            }
            return
        }
        if (active != null) {
            emitEffect(DashboardEffect.ShowMessage("Finalize ou descarte a sessão atual antes de iniciar outra meta."))
            return
        }

        val nowElapsed = timeProvider.elapsedRealtimeMillis()
        val session = ActiveStudySession(
            goalWithSubject = goalWithSubject,
            startedAtMillis = timeProvider.currentTimeMillis(),
            accumulatedSeconds = 0L,
            lastResumedElapsedMillis = nowElapsed,
            isPaused = false,
            displayedElapsedSeconds = 0L,
        )
        updateState { copy(activeSession = session) }
        startTimerTicker()
    }

    private fun togglePauseSession() {
        val active = currentState.activeSession ?: return
        val nowElapsed = timeProvider.elapsedRealtimeMillis()

        if (active.isPaused) {
            updateState {
                copy(
                    activeSession = active.copy(
                        isPaused = false,
                        lastResumedElapsedMillis = nowElapsed,
                    )
                )
            }
            startTimerTicker()
        } else {
            val totalSeconds = computeElapsedSeconds(active, nowElapsed)
            stopTimerTicker()
            updateState {
                copy(
                    activeSession = active.copy(
                        isPaused = true,
                        accumulatedSeconds = totalSeconds,
                        lastResumedElapsedMillis = null,
                        displayedElapsedSeconds = totalSeconds,
                    )
                )
            }
        }
    }

    private fun discardActiveSession() {
        stopTimerTicker()
        updateState {
            copy(
                activeSession = null,
                finishSessionDialog = null,
            )
        }
    }

    private fun requestFinishSession() {
        val active = currentState.activeSession ?: return
        val nowElapsed = timeProvider.elapsedRealtimeMillis()
        val totalSeconds = computeElapsedSeconds(active, nowElapsed)
        stopTimerTicker()

        val pausedSession = active.copy(
            isPaused = true,
            accumulatedSeconds = totalSeconds,
            lastResumedElapsedMillis = null,
            displayedElapsedSeconds = totalSeconds,
        )
        updateState {
            copy(
                activeSession = pausedSession,
                finishSessionDialog = FinishSessionDialogState(
                    goalWithSubject = active.goalWithSubject,
                    durationSeconds = totalSeconds,
                    pendingNote = active.goalWithSubject.goal.pendingNote.orEmpty(),
                ),
            )
        }
    }

    private fun confirmFinishSession() {
        val dialog = currentState.finishSessionDialog ?: return
        val active = currentState.activeSession ?: return
        val planId = dialog.goalWithSubject.goal.planId.takeIf { it > 0L }
            ?: currentState.plan?.id
            ?: return

        val correctCount = dialog.correctQuestionsInput.toIntOrNull() ?: 0
        val wrongCount = dialog.wrongQuestionsInput.toIntOrNull() ?: 0
        val totalQuestions = correctCount + wrongCount

        if (dialog.includeQuestions && totalQuestions <= 0) {
            updateFinishDialog {
                copy(error = "Informe ao menos 1 acerto ou erro, ou desmarque o registro de questões.")
            }
            return
        }

        val sessionDate = timeProvider.today()
        val nowMillis = timeProvider.currentTimeMillis()
        val recordedDuration = dialog.durationSeconds.coerceAtLeast(1L)

        viewModelScope.launch {
            studyRepository.recordSession(
                StudySession(
                    planId = planId,
                    goalId = dialog.goalWithSubject.goal.id,
                    subjectId = dialog.goalWithSubject.subject.id,
                    date = sessionDate,
                    startedAtMillis = active.startedAtMillis,
                    durationSeconds = recordedDuration,
                )
            )

            val newStatus = when (dialog.outcome) {
                FinishSessionOutcome.COMPLETED_ALL -> GoalStatus.COMPLETED
                FinishSessionOutcome.PARTIAL_LEFT_SOMETHING -> GoalStatus.PARTIAL
            }
            studyRepository.updateGoalStatus(
                goalId = dialog.goalWithSubject.goal.id,
                status = newStatus,
                pendingNote = if (newStatus == GoalStatus.PARTIAL) dialog.pendingNote.trim() else null,
                completedAtMillis = if (newStatus == GoalStatus.COMPLETED) nowMillis else null,
            )

            if (dialog.includeQuestions && totalQuestions > 0) {
                studyRepository.recordQuestionLog(
                    QuestionLog(
                        planId = planId,
                        subjectId = dialog.goalWithSubject.subject.id,
                        goalId = dialog.goalWithSubject.goal.id,
                        date = sessionDate,
                        totalCount = totalQuestions,
                        correctCount = correctCount,
                        wrongCount = wrongCount,
                        createdAtMillis = nowMillis,
                    )
                )
            }

            stopTimerTicker()
            updateState {
                copy(
                    activeSession = null,
                    finishSessionDialog = null,
                )
            }

            val feedback = if (newStatus == GoalStatus.COMPLETED) {
                "Sessão salva! Meta concluída."
            } else {
                "Sessão salva! Meta movida para \"Ficou faltando\"."
            }
            emitEffect(DashboardEffect.ShowMessage(feedback))
        }
    }

    private fun openNewGoalDialog(presetDate: LocalDate?) {
        refreshCurrentDate()
        val defaultSubjectId = currentState.subjects.firstOrNull()?.id
        updateState {
            copy(
                goalEditorDialog = GoalEditorDialogState(
                    editingGoalId = null,
                    title = "",
                    selectedSubjectId = defaultSubjectId,
                    scheduledDate = presetDate ?: selectedDate,
                    showNewSubjectInline = defaultSubjectId == null,
                )
            )
        }
    }

    private fun openEditGoalDialog(goalWithSubject: StudyGoalWithSubject) {
        refreshCurrentDate()
        updateState {
            copy(
                goalEditorDialog = GoalEditorDialogState(
                    editingGoalId = goalWithSubject.goal.id,
                    title = goalWithSubject.goal.title,
                    selectedSubjectId = goalWithSubject.subject.id,
                    scheduledDate = goalWithSubject.goal.scheduledDate,
                )
            )
        }
    }

    private fun createInlineSubject() {
        val dialog = currentState.goalEditorDialog ?: return
        val planId = currentState.plan?.id ?: return
        val name = dialog.newSubjectName.trim()
        if (name.isEmpty()) {
            updateGoalEditor { copy(error = "Digite o nome da nova matéria.") }
            return
        }
        val duplicate = currentState.subjects.any { it.name.equals(name, ignoreCase = true) }
        if (duplicate) {
            updateGoalEditor { copy(error = "Já existe uma matéria com esse nome.") }
            return
        }

        viewModelScope.launch {
            val newId = studyRepository.saveSubject(
                Subject(
                    planId = planId,
                    name = name,
                    cardColorHex = dialog.newSubjectPalette.cardColorHex,
                    accentColorHex = dialog.newSubjectPalette.accentColorHex,
                )
            )
            updateGoalEditor {
                copy(
                    selectedSubjectId = newId,
                    showNewSubjectInline = false,
                    newSubjectName = "",
                    error = null,
                )
            }
        }
    }

    private fun saveGoalEditor() {
        val dialog = currentState.goalEditorDialog ?: return
        val planId = currentState.plan?.id ?: return
        val title = dialog.title.trim()
        val subjectId = dialog.selectedSubjectId

        if (subjectId == null) {
            updateGoalEditor { copy(error = "Selecione ou crie uma matéria.") }
            return
        }
        if (title.isEmpty()) {
            updateGoalEditor { copy(error = "Informe o título ou tópico da meta.") }
            return
        }

        viewModelScope.launch {
            val editingId = dialog.editingGoalId
            if (editingId == null) {
                studyRepository.createGoal(
                    planId = planId,
                    subjectId = subjectId,
                    title = title,
                    scheduledDate = dialog.scheduledDate,
                )
                emitEffect(DashboardEffect.ShowMessage("Meta adicionada ao cronograma."))
            } else {
                val existing = (currentState.scheduledGoalsForSelectedDate + currentState.pendingGoals)
                    .firstOrNull { it.goal.id == editingId }
                    ?.goal
                if (existing != null) {
                    studyRepository.updateGoal(
                        existing.copy(
                            subjectId = subjectId,
                            title = title,
                            scheduledDate = dialog.scheduledDate,
                        )
                    )
                    emitEffect(DashboardEffect.ShowMessage("Meta atualizada."))
                }
            }
            updateState { copy(goalEditorDialog = null) }
        }
    }

    private fun deleteGoal(goalId: Long) {
        viewModelScope.launch {
            if (currentState.activeSession?.goalWithSubject?.goal?.id == goalId) {
                discardActiveSession()
            }
            studyRepository.deleteGoal(goalId)
            updateState { copy(goalEditorDialog = null) }
            emitEffect(DashboardEffect.ShowMessage("Meta removida."))
        }
    }

    private fun openQuestionLogDialog() {
        refreshCurrentDate()
        updateState {
            copy(
                questionLogDialog = QuestionLogDialogState(
                    date = selectedDate,
                    selectedSubjectId = subjects.firstOrNull()?.id,
                )
            )
        }
    }

    private fun handleQuestionLogTotalChange(raw: String) {
        val digits = raw.filter(Char::isDigit).take(4)
        updateQuestionLogDialog {
            val newTotal = digits.toIntOrNull()
            val curCorrect = correctInput.toIntOrNull()
            val updatedWrong = if (newTotal != null && curCorrect != null && curCorrect <= newTotal) {
                (newTotal - curCorrect).toString()
            } else {
                wrongInput
            }
            copy(totalInput = digits, wrongInput = updatedWrong, error = null)
        }
    }

    private fun handleQuestionLogCorrectChange(raw: String) {
        val digits = raw.filter(Char::isDigit).take(4)
        updateQuestionLogDialog {
            val newCorrect = digits.toIntOrNull()
            val curTotal = totalInput.toIntOrNull()
            val curWrong = wrongInput.toIntOrNull()
            when {
                newCorrect == null -> copy(correctInput = digits, error = null)
                curTotal != null && curTotal >= newCorrect && wrongInput.isEmpty() -> copy(
                    correctInput = digits,
                    wrongInput = (curTotal - newCorrect).toString(),
                    error = null,
                )
                curTotal != null && curTotal >= newCorrect && curWrong != null && (newCorrect + curWrong != curTotal) -> copy(
                    correctInput = digits,
                    wrongInput = (curTotal - newCorrect).toString(),
                    error = null,
                )
                curWrong != null -> copy(
                    correctInput = digits,
                    totalInput = (newCorrect + curWrong).toString(),
                    error = null,
                )
                else -> copy(
                    correctInput = digits,
                    totalInput = digits,
                    wrongInput = "0",
                    error = null,
                )
            }
        }
    }

    private fun handleQuestionLogWrongChange(raw: String) {
        val digits = raw.filter(Char::isDigit).take(4)
        updateQuestionLogDialog {
            val newWrong = digits.toIntOrNull()
            val curCorrect = correctInput.toIntOrNull()
            val curTotal = totalInput.toIntOrNull()
            when {
                newWrong == null -> copy(wrongInput = digits, error = null)
                curCorrect != null -> copy(
                    wrongInput = digits,
                    totalInput = (curCorrect + newWrong).toString(),
                    error = null,
                )
                curTotal != null && curTotal >= newWrong -> copy(
                    wrongInput = digits,
                    correctInput = (curTotal - newWrong).toString(),
                    error = null,
                )
                else -> copy(
                    wrongInput = digits,
                    totalInput = digits,
                    correctInput = "0",
                    error = null,
                )
            }
        }
    }

    private fun saveQuestionLog() {
        val dialog = currentState.questionLogDialog ?: return
        val planId = currentState.plan?.id ?: return
        val total = dialog.parsedTotal
        val correct = dialog.parsedCorrect
        val wrong = dialog.parsedWrong

        if (total <= 0) {
            updateQuestionLogDialog { copy(error = "Informe quantas questões você fez.") }
            return
        }
        if (correct + wrong != total) {
            updateQuestionLogDialog {
                copy(error = "A soma de acertos ($correct) + erros ($wrong) precisa ser igual ao total ($total).")
            }
            return
        }

        viewModelScope.launch {
            studyRepository.recordQuestionLog(
                QuestionLog(
                    planId = planId,
                    subjectId = dialog.selectedSubjectId,
                    goalId = null,
                    date = dialog.date,
                    totalCount = total,
                    correctCount = correct,
                    wrongCount = wrong,
                    createdAtMillis = timeProvider.currentTimeMillis(),
                )
            )
            updateState { copy(questionLogDialog = null) }
            emitEffect(DashboardEffect.ShowMessage("$total questões registradas!"))
        }
    }

    private fun openPlanSettingsDialog() {
        val plan = currentState.plan
        val nextPalette = DefaultSubjectPalette[currentState.subjects.size % DefaultSubjectPalette.size]
        updateState {
            copy(
                planSettingsDialog = PlanSettingsDialogState(
                    title = plan?.title.orEmpty(),
                    subtitle = plan?.subtitle.orEmpty(),
                    hasExamDate = plan?.examDate != null,
                    examDate = plan?.examDate ?: today.plusDays(60),
                    defaultDailyTargetMinutes = plan?.defaultDailyTargetMinutes ?: StudyPlan.DEFAULT_DAILY_TARGET_MINUTES,
                    newSubjectPalette = nextPalette,
                )
            )
        }
    }

    private fun addSubjectFromPlanSettings() {
        val dialog = currentState.planSettingsDialog ?: return
        val planId = currentState.plan?.id ?: return
        val trimmed = dialog.newSubjectName.trim()
        if (trimmed.isEmpty()) {
            updatePlanSettings { copy(error = "Digite o nome da matéria.") }
            return
        }
        if (currentState.subjects.any { it.name.equals(trimmed, ignoreCase = true) }) {
            updatePlanSettings { copy(error = "Essa matéria já existe no seu plano.") }
            return
        }
        viewModelScope.launch {
            studyRepository.saveSubject(
                Subject(
                    planId = planId,
                    name = trimmed,
                    cardColorHex = dialog.newSubjectPalette.cardColorHex,
                    accentColorHex = dialog.newSubjectPalette.accentColorHex,
                )
            )
            val nextPalette = DefaultSubjectPalette[(currentState.subjects.size + 1) % DefaultSubjectPalette.size]
            updatePlanSettings {
                copy(newSubjectName = "", newSubjectPalette = nextPalette, error = null)
            }
        }
    }

    private fun deleteSubjectFromPlanSettings(subjectId: Long) {
        if (currentState.subjects.size <= 1) {
            updatePlanSettings { copy(error = "Mantenha ao menos 1 matéria no plano.") }
            return
        }
        viewModelScope.launch {
            if (currentState.activeSession?.goalWithSubject?.subject?.id == subjectId) {
                discardActiveSession()
            }
            studyRepository.deleteSubject(subjectId)
        }
    }

    private fun savePlanSettings() {
        val dialog = currentState.planSettingsDialog ?: return
        val trimmedTitle = dialog.title.trim()
        if (trimmedTitle.isEmpty()) {
            updatePlanSettings { copy(error = "O nome do plano não pode ficar vazio.") }
            return
        }
        val existingPlan = currentState.plan ?: return
        viewModelScope.launch {
            studyRepository.updatePlan(
                existingPlan.copy(
                    title = trimmedTitle,
                    subtitle = dialog.subtitle.trim(),
                    examDate = if (dialog.hasExamDate) dialog.examDate else null,
                    defaultDailyTargetMinutes = dialog.defaultDailyTargetMinutes,
                )
            )
            updateState { copy(planSettingsDialog = null) }
            emitEffect(DashboardEffect.ShowMessage("Plano atualizado!"))
        }
    }

    private fun startTimerTicker() {
        timerTickerJob?.cancel()
        timerTickerJob = viewModelScope.launch {
            while (true) {
                val active = currentState.activeSession ?: break
                if (active.isPaused) break
                val elapsed = computeElapsedSeconds(active, timeProvider.elapsedRealtimeMillis())
                if (elapsed != active.displayedElapsedSeconds) {
                    updateState {
                        copy(activeSession = activeSession?.copy(displayedElapsedSeconds = elapsed))
                    }
                }
                delay(1_000L)
            }
        }
    }

    private fun stopTimerTicker() {
        timerTickerJob?.cancel()
        timerTickerJob = null
    }

    private fun computeElapsedSeconds(active: ActiveStudySession, nowElapsedMillis: Long): Long {
        val resumedAt = active.lastResumedElapsedMillis ?: return active.accumulatedSeconds
        val deltaSeconds = ((nowElapsedMillis - resumedAt).coerceAtLeast(0L)) / 1_000L
        return active.accumulatedSeconds + deltaSeconds
    }

    private fun updateFinishDialog(transform: FinishSessionDialogState.() -> FinishSessionDialogState) {
        updateState {
            copy(finishSessionDialog = finishSessionDialog?.transform())
        }
    }

    private fun updateGoalEditor(transform: GoalEditorDialogState.() -> GoalEditorDialogState) {
        updateState {
            copy(goalEditorDialog = goalEditorDialog?.transform())
        }
    }

    private fun updateQuestionLogDialog(transform: QuestionLogDialogState.() -> QuestionLogDialogState) {
        updateState {
            copy(questionLogDialog = questionLogDialog?.transform())
        }
    }

    private fun updatePlanSettings(transform: PlanSettingsDialogState.() -> PlanSettingsDialogState) {
        updateState {
            copy(planSettingsDialog = planSettingsDialog?.transform())
        }
    }

    private fun updatePlanEditor(transform: PlanEditorDialogState.() -> PlanEditorDialogState) {
        updateState {
            copy(planEditorDialog = planEditorDialog?.transform())
        }
    }

    override fun onCleared() {
        stopTimerTicker()
        super.onCleared()
    }

    private data class CoreSnapshot(
        val subjects: List<Subject>,
        val allGoals: List<StudyGoalWithSubject>,
        val pendingGoals: List<StudyGoalWithSubject>,
    )

    companion object {
        fun sundayOfWeek(date: LocalDate): LocalDate =
            date.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
    }
}
