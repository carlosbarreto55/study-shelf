package com.studyshelf.app.feature.dashboard

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studyshelf.app.core.designsystem.StudyShelfPalette

@Composable
fun DashboardRoute(
    onCreateNewPlan: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current

    // Keep "today" accurate whenever the app resumes or crosses midnight
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onIntent(DashboardIntent.RefreshCurrentDate)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(context, viewModel) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                viewModel.onIntent(DashboardIntent.RefreshCurrentDate)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_TIME_TICK)
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        onDispose {
            context.unregisterReceiver(receiver)
        }
    }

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
        onCreateNewPlan = onCreateNewPlan,
    )
}

@Composable
fun DashboardScreen(
    state: DashboardState,
    snackbarHostState: SnackbarHostState,
    onIntent: (DashboardIntent) -> Unit,
    onCreateNewPlan: () -> Unit,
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
                    onOpenPlansClick = { onIntent(DashboardIntent.OpenPlansDialog) },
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

    if (state.showPlansDialog) {
        StudyPlansDialog(
            plans = state.plans,
            activePlanId = state.plan?.id,
            today = state.today,
            onIntent = onIntent,
            onCreateNewPlan = {
                onIntent(DashboardIntent.DismissPlansDialog)
                onCreateNewPlan()
            },
        )
    }

    state.planEditorDialog?.let { dialogState ->
        PlanEditorDialog(
            dialogState = dialogState,
            today = state.today,
            onIntent = onIntent,
        )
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
            today = state.today,
            selectedDate = state.selectedDate,
            datesWithGoals = state.datesWithGoalsInWeek,
            onSelectDate = { onIntent(DashboardIntent.SelectDate(it)) },
            onPreviousWeek = { onIntent(DashboardIntent.PreviousWeek) },
            onNextWeek = { onIntent(DashboardIntent.NextWeek) },
        )

        SelectedDaySectionHeader(
            state = state,
            onJumpToTodayClick = { onIntent(DashboardIntent.JumpToToday) },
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
