package com.studyshelf.app.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studyshelf.app.core.designsystem.StudyShelfPalette

@Composable
fun DashboardRoute(
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is DashboardEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    DashboardScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
    )
}

@Composable
fun DashboardScreen(
    state: DashboardState,
    snackbarHostState: SnackbarHostState,
    onIntent: (DashboardIntent) -> Unit,
) {
    Scaffold(
        containerColor = StudyShelfPalette.BlushBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(StudyShelfPalette.BlushBackground)
                .padding(innerPadding)
                .safeDrawingPadding(),
        ) {
            val isWideTablet = maxWidth >= 840.dp
            val horizontalPadding = if (isWideTablet) 40.dp else 18.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = horizontalPadding, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                DashboardHeader(
                    state = state,
                    isWideTablet = isWideTablet,
                    onOpenPlanSettings = { onIntent(DashboardIntent.OpenPlanSettingsDialog) },
                )

                if (isWideTablet) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        LeftScheduleColumn(
                            state = state,
                            onIntent = onIntent,
                            modifier = Modifier.weight(0.58f),
                        )
                        RightTimerColumn(
                            state = state,
                            onIntent = onIntent,
                            modifier = Modifier.weight(0.42f),
                        )
                    }
                } else {
                    RightTimerColumn(
                        state = state,
                        onIntent = onIntent,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    LeftScheduleColumn(
                        state = state,
                        onIntent = onIntent,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Spacer(Modifier.height(4.dp))

                DashboardSummarySection(
                    state = state,
                    isWideTablet = isWideTablet,
                    onSelectPeriod = { onIntent(DashboardIntent.SelectSummaryPeriod(it)) },
                    onOpenQuestionLog = { onIntent(DashboardIntent.OpenQuestionLogDialog) },
                )
            }
        }
    }

    state.finishSessionDialog?.let { dialogState ->
        FinishSessionDialog(
            dialogState = dialogState,
            onIntent = onIntent,
        )
    }

    state.goalEditorDialog?.let { dialogState ->
        GoalEditorDialog(
            dialogState = dialogState,
            subjects = state.subjects,
            today = state.today,
            onIntent = onIntent,
        )
    }

    state.questionLogDialog?.let { dialogState ->
        QuestionLogDialog(
            dialogState = dialogState,
            subjects = state.subjects,
            onIntent = onIntent,
        )
    }

    state.planSettingsDialog?.let { dialogState ->
        PlanSettingsDialog(
            dialogState = dialogState,
            subjects = state.subjects,
            onIntent = onIntent,
        )
    }
}

@Composable
private fun LeftScheduleColumn(
    state: DashboardState,
    onIntent: (DashboardIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        WeeklyCalendarStrip(
            weekStartDate = state.weekStartDate,
            selectedDate = state.selectedDate,
            datesWithGoals = state.datesWithGoalsInWeek,
            onSelectDate = { onIntent(DashboardIntent.SelectDate(it)) },
            onPreviousWeek = { onIntent(DashboardIntent.PreviousWeek) },
            onNextWeek = { onIntent(DashboardIntent.NextWeek) },
        )

        SelectedDaySectionHeader(
            state = state,
            onAddGoalClick = { onIntent(DashboardIntent.OpenNewGoalDialog(state.selectedDate)) },
        )

        val dayGoals = state.displayedDayGoals
        if (dayGoals.isEmpty()) {
            EmptyDayGoalsCard(
                onAddGoalClick = { onIntent(DashboardIntent.OpenNewGoalDialog(state.selectedDate)) },
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                dayGoals.forEach { item ->
                    val isActive = state.activeSession?.goalWithSubject?.goal?.id == item.goal.id
                    StudyGoalCard(
                        item = item,
                        isActiveSession = isActive,
                        activeElapsedSeconds = if (isActive) {
                            state.activeSession?.displayedElapsedSeconds ?: 0L
                        } else {
                            0L
                        },
                        onStartClick = { onIntent(DashboardIntent.StartSession(item)) },
                        onEditClick = { onIntent(DashboardIntent.OpenEditGoalDialog(item)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun RightTimerColumn(
    state: DashboardState,
    onIntent: (DashboardIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        DailyGoalTimerCard(
            state = state,
            onAdjustDailyTarget = { onIntent(DashboardIntent.AdjustDailyTarget(it)) },
            onTogglePause = { onIntent(DashboardIntent.TogglePauseSession) },
            onRequestFinish = { onIntent(DashboardIntent.RequestFinishSession) },
            onDiscardSession = { onIntent(DashboardIntent.DiscardActiveSession) },
        )

        PendingCarryOverCard(
            pendingGoals = state.pendingGoals,
            activeGoalId = state.activeSession?.goalWithSubject?.goal?.id,
            onResumeGoal = { onIntent(DashboardIntent.StartSession(it)) },
        )
    }
}
