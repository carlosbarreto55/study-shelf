package com.studyshelf.app.feature.dashboard

import com.studyshelf.app.core.time.TimeProvider
import com.studyshelf.app.domain.model.GoalStatus
import com.studyshelf.app.domain.model.StudyPlan
import com.studyshelf.app.domain.model.StudySession
import com.studyshelf.app.domain.model.Subject
import com.studyshelf.app.domain.model.SummaryPeriod
import com.studyshelf.app.testing.FakeStudyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeStudyRepository
    private lateinit var fakeTime: FakeTimeProvider

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeStudyRepository()
        fakeTime = FakeTimeProvider(
            todayDate = LocalDate.of(2026, 12, 14),
            nowMillis = 1_700_000_000_000L,
            elapsedMillis = 10_000L,
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private suspend fun seedPlanAndGoal(): DashboardViewModel {
        repository.savePlan(
            StudyPlan(
                title = "Plano Custom",
                subtitle = "1ª etapa",
                examDate = LocalDate.of(2027, 1, 10),
                defaultDailyTargetMinutes = 360,
                studyDaysOfWeek = setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY),
                onboardingCompleted = true,
            )
        )
        val subjectId = repository.saveSubject(
            Subject(
                name = "Filosofia",
                cardColorHex = 0xFFECE5F8,
                accentColorHex = 0xFF7A63C9,
            )
        )
        repository.createGoal(
            subjectId = subjectId,
            title = "Hermenêutica",
            scheduledDate = fakeTime.today(),
        )
        return DashboardViewModel(repository, fakeTime)
    }

    @Test
    fun `starting, pausing, and finishing session as completed records time and updates remaining target`() = runTest(testDispatcher) {
        val viewModel = seedPlanAndGoal()
        runCurrent()

        val goalItem = viewModel.state.value.scheduledGoalsForSelectedDate.first()
        viewModel.onIntent(DashboardIntent.StartSession(goalItem))
        runCurrent()

        fakeTime.elapsedMillis += 45 * 60 * 1_000L
        viewModel.onIntent(DashboardIntent.TogglePauseSession)
        assertTrue(viewModel.state.value.activeSession?.isPaused == true)
        assertEquals(45 * 60L, viewModel.state.value.activeSession?.displayedElapsedSeconds)

        viewModel.onIntent(DashboardIntent.RequestFinishSession)
        assertNotNull(viewModel.state.value.finishSessionDialog)

        viewModel.onIntent(DashboardIntent.SelectFinishOutcome(FinishSessionOutcome.COMPLETED_ALL))
        viewModel.onIntent(DashboardIntent.ConfirmFinishSession)
        advanceUntilIdle()

        assertNull(viewModel.state.value.activeSession)
        assertEquals(1, repository.savedSessions.size)
        assertEquals(45 * 60L, repository.savedSessions.first().durationSeconds)
        assertEquals(GoalStatus.COMPLETED, repository.savedGoals.first().status)
        assertEquals(1, viewModel.state.value.completedGoalsCount)
        assertEquals(360 * 60L - 45 * 60L, viewModel.state.value.remainingSecondsForDailyTarget)
    }

    @Test
    fun `finishing session as partial moves goal to pending list with note`() = runTest(testDispatcher) {
        val viewModel = seedPlanAndGoal()
        runCurrent()

        val goalItem = viewModel.state.value.scheduledGoalsForSelectedDate.first()
        viewModel.onIntent(DashboardIntent.StartSession(goalItem))
        runCurrent()

        fakeTime.elapsedMillis += 20 * 60 * 1_000L
        viewModel.onIntent(DashboardIntent.RequestFinishSession)
        viewModel.onIntent(DashboardIntent.SelectFinishOutcome(FinishSessionOutcome.PARTIAL_LEFT_SOMETHING))
        viewModel.onIntent(DashboardIntent.UpdateFinishPendingNote("Faltaram os exercícios finais"))
        viewModel.onIntent(DashboardIntent.ToggleIncludeQuestionsOnFinish(true))
        viewModel.onIntent(DashboardIntent.UpdateFinishCorrectQuestions("12"))
        viewModel.onIntent(DashboardIntent.UpdateFinishWrongQuestions("3"))
        viewModel.onIntent(DashboardIntent.ConfirmFinishSession)
        advanceUntilIdle()

        assertEquals(1, viewModel.state.value.pendingGoals.size)
        assertEquals("Faltaram os exercícios finais", viewModel.state.value.pendingGoals.first().goal.pendingNote)
        assertEquals(15, viewModel.state.value.questionSummary.totalCount)
        assertEquals(12, viewModel.state.value.questionSummary.correctCount)
        assertEquals(3, viewModel.state.value.questionSummary.wrongCount)
    }

    @Test
    fun `standalone question log dialog auto calculates wrong count and updates summary`() = runTest(testDispatcher) {
        val viewModel = seedPlanAndGoal()
        runCurrent()

        viewModel.onIntent(DashboardIntent.OpenQuestionLogDialog)
        viewModel.onIntent(DashboardIntent.UpdateQuestionLogTotal("30"))
        viewModel.onIntent(DashboardIntent.UpdateQuestionLogCorrect("24"))

        val dialog = viewModel.state.value.questionLogDialog
        assertNotNull(dialog)
        assertEquals("6", dialog?.wrongInput)
        assertEquals(80, dialog?.previewAccuracyPercent)

        viewModel.onIntent(DashboardIntent.SaveQuestionLog)
        advanceUntilIdle()

        assertNull(viewModel.state.value.questionLogDialog)
        assertEquals(30, viewModel.state.value.questionSummary.totalCount)
        assertEquals(24, viewModel.state.value.questionSummary.correctCount)
        assertEquals(6, viewModel.state.value.questionSummary.wrongCount)
        assertEquals(80, viewModel.state.value.questionSummary.accuracyPercent)
        assertEquals(1, viewModel.state.value.questionBreakdownBySubject.size)
        assertEquals("Filosofia", viewModel.state.value.questionBreakdownBySubject.first().subjectName)
    }

    @Test
    fun `summary period filter switches between day, week, and all plan slices`() = runTest(testDispatcher) {
        val viewModel = seedPlanAndGoal()
        runCurrent()

        val philosophyId = repository.savedSubjects.first().id
        val ethicsId = repository.saveSubject(
            Subject(
                name = "Ética",
                cardColorHex = 0xFFF8DDD5,
                accentColorHex = 0xFFD97254,
            )
        )
        val goalId = repository.savedGoals.first().id

        // Today (Monday 2026-12-14): 1h Philosophy
        repository.recordSession(
            StudySession(
                goalId = goalId,
                subjectId = philosophyId,
                date = LocalDate.of(2026, 12, 14),
                startedAtMillis = 1L,
                durationSeconds = 3600L,
            )
        )
        // Same week (Wednesday 2026-12-16): 2h Ethics
        repository.recordSession(
            StudySession(
                goalId = goalId,
                subjectId = ethicsId,
                date = LocalDate.of(2026, 12, 16),
                startedAtMillis = 2L,
                durationSeconds = 7200L,
            )
        )
        // Earlier week (2026-12-01): 30min Philosophy
        repository.recordSession(
            StudySession(
                goalId = goalId,
                subjectId = philosophyId,
                date = LocalDate.of(2026, 12, 1),
                startedAtMillis = 3L,
                durationSeconds = 1800L,
            )
        )
        runCurrent()

        // DAY
        assertEquals(3600L, viewModel.state.value.summaryTotalStudySeconds)
        assertEquals(1, viewModel.state.value.subjectTimeSlices.size)

        // WEEK
        viewModel.onIntent(DashboardIntent.SelectSummaryPeriod(SummaryPeriod.WEEK))
        runCurrent()
        assertEquals(10800L, viewModel.state.value.summaryTotalStudySeconds)
        assertEquals(2, viewModel.state.value.subjectTimeSlices.size)
        assertEquals("Ética", viewModel.state.value.subjectTimeSlices.first().subject.name)

        // ALL_PLAN
        viewModel.onIntent(DashboardIntent.SelectSummaryPeriod(SummaryPeriod.ALL_PLAN))
        runCurrent()
        assertEquals(12600L, viewModel.state.value.summaryTotalStudySeconds)
    }

    @Test
    fun `plan settings dialog updates plan title and adds subjects`() = runTest(testDispatcher) {
        val viewModel = seedPlanAndGoal()
        runCurrent()

        viewModel.onIntent(DashboardIntent.OpenPlanSettingsDialog)
        viewModel.onIntent(DashboardIntent.UpdatePlanSettingsTitle("Residência Médica 2027"))
        viewModel.onIntent(DashboardIntent.UpdatePlanSettingsNewSubjectName("Clínica Médica"))
        viewModel.onIntent(DashboardIntent.AddSubjectFromPlanSettings)
        viewModel.onIntent(DashboardIntent.SavePlanSettings)
        advanceUntilIdle()

        assertNull(viewModel.state.value.planSettingsDialog)
        assertEquals("Residência Médica 2027", repository.savedPlan?.title)
        assertEquals(2, repository.savedSubjects.size)
    }

    @Test
    fun `adjusting daily target updates target minutes and remaining time`() = runTest(testDispatcher) {
        val viewModel = seedPlanAndGoal()
        runCurrent()

        assertEquals(360, viewModel.state.value.dailyTargetMinutes)
        viewModel.onIntent(DashboardIntent.AdjustDailyTarget(-60))
        advanceUntilIdle()

        assertEquals(300, viewModel.state.value.dailyTargetMinutes)
        assertEquals(300 * 60L, viewModel.state.value.remainingSecondsForDailyTarget)
    }

    private class FakeTimeProvider(
        private val todayDate: LocalDate,
        var nowMillis: Long,
        var elapsedMillis: Long,
    ) : TimeProvider {
        override fun today(): LocalDate = todayDate
        override fun currentTimeMillis(): Long = nowMillis
        override fun elapsedRealtimeMillis(): Long = elapsedMillis
    }
}
