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
        val planId = repository.createPlan(
            StudyPlan(
                title = "Plano Custom",
                subtitle = "1ª etapa",
                examDate = LocalDate.of(2027, 1, 10),
                defaultDailyTargetMinutes = 360,
                studyDaysOfWeek = setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY),
                onboardingCompleted = true,
            ),
            activate = true,
        )
        val subjectId = repository.saveSubject(
            Subject(
                planId = planId,
                name = "Filosofia",
                cardColorHex = 0xFFECE5F8,
                accentColorHex = 0xFF7A63C9,
            )
        )
        repository.createGoal(
            planId = planId,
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
    fun `finishing session as partial moves goal to pending list with note and updates per-subject question stats`() = runTest(testDispatcher) {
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

        assertEquals(1, viewModel.state.value.subjectTimeSlices.size)
        val slice = viewModel.state.value.subjectTimeSlices.first()
        assertEquals("Filosofia", slice.subject.name)
        assertEquals(20 * 60L, slice.durationSeconds)
        assertEquals(15, slice.questionSummary.totalCount)
        assertEquals(12, slice.questionSummary.correctCount)
        assertEquals(3, slice.questionSummary.wrongCount)
        assertEquals(80, slice.questionSummary.accuracyPercent)
    }

    @Test
    fun `standalone question log auto-calculates wrong count and updates analytics`() = runTest(testDispatcher) {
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
        assertEquals(30, viewModel.state.value.subjectTimeSlices.first().questionSummary.totalCount)
    }

    @Test
    fun `summary period filter switches between day, week, and all plan slices`() = runTest(testDispatcher) {
        val viewModel = seedPlanAndGoal()
        runCurrent()

        val planId = repository.savedPlan!!.id
        val philosophyId = repository.savedSubjects.first().id
        val ethicsId = repository.saveSubject(
            Subject(
                planId = planId,
                name = "Ética",
                cardColorHex = 0xFFF8DDD5,
                accentColorHex = 0xFFD97254,
            )
        )
        val goalId = repository.savedGoals.first().id

        // Today (Monday 2026-12-14): 1h Philosophy
        repository.recordSession(
            StudySession(
                planId = planId,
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
                planId = planId,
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
                planId = planId,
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

    @Test
    fun `refreshCurrentDate advances today and selectedDate when day rolls over`() = runTest(testDispatcher) {
        fakeTime.todayDate = LocalDate.of(2026, 12, 27)
        val viewModel = seedPlanAndGoal()
        runCurrent()

        assertEquals(LocalDate.of(2026, 12, 27), viewModel.state.value.today)
        assertEquals(LocalDate.of(2026, 12, 27), viewModel.state.value.selectedDate)

        fakeTime.todayDate = LocalDate.of(2026, 12, 29)
        viewModel.onIntent(DashboardIntent.RefreshCurrentDate)
        advanceUntilIdle()

        assertEquals(LocalDate.of(2026, 12, 29), viewModel.state.value.today)
        assertEquals(LocalDate.of(2026, 12, 29), viewModel.state.value.selectedDate)
        assertEquals(LocalDate.of(2026, 12, 27), viewModel.state.value.weekStartDate)
    }

    @Test
    fun `refreshCurrentDate preserves manually selected date while updating today and jumpToToday snaps back`() = runTest(testDispatcher) {
        fakeTime.todayDate = LocalDate.of(2026, 12, 27)
        val viewModel = seedPlanAndGoal()
        runCurrent()

        val manualDate = LocalDate.of(2026, 12, 25)
        viewModel.onIntent(DashboardIntent.SelectDate(manualDate))
        runCurrent()

        fakeTime.todayDate = LocalDate.of(2026, 12, 29)
        viewModel.onIntent(DashboardIntent.RefreshCurrentDate)
        runCurrent()

        assertEquals(LocalDate.of(2026, 12, 29), viewModel.state.value.today)
        assertEquals(manualDate, viewModel.state.value.selectedDate)

        viewModel.onIntent(DashboardIntent.JumpToToday)
        runCurrent()

        assertEquals(LocalDate.of(2026, 12, 29), viewModel.state.value.selectedDate)
    }

    @Test
    fun `switching, editing, and deleting study plans scopes data cleanly per plan`() = runTest(testDispatcher) {
        val planAId = repository.createPlan(
            StudyPlan(
                title = "Concurso TRT",
                subtitle = "1ª fase",
                examDate = LocalDate.of(2027, 2, 15),
                defaultDailyTargetMinutes = 240,
                studyDaysOfWeek = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY),
                onboardingCompleted = true,
            ),
            activate = true,
        )
        val subjectAId = repository.saveSubject(
            Subject(planId = planAId, name = "Direito do Trabalho", cardColorHex = 0xFFECE5F8, accentColorHex = 0xFF7A63C9)
        )
        repository.createGoal(planId = planAId, subjectId = subjectAId, title = "CLT Art. 1-10", scheduledDate = fakeTime.today())

        val planBId = repository.createPlan(
            StudyPlan(
                title = "Residência Médica",
                subtitle = "Intensivo",
                examDate = LocalDate.of(2027, 3, 20),
                defaultDailyTargetMinutes = 360,
                studyDaysOfWeek = setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.FRIDAY),
                onboardingCompleted = true,
            ),
            activate = true,
        )
        val subjectBId = repository.saveSubject(
            Subject(planId = planBId, name = "Clínica Médica", cardColorHex = 0xFFDEF3EA, accentColorHex = 0xFF2D9B70)
        )
        repository.createGoal(planId = planBId, subjectId = subjectBId, title = "Cardiologia", scheduledDate = fakeTime.today())

        val viewModel = DashboardViewModel(repository, fakeTime)
        advanceUntilIdle()

        assertEquals(2, viewModel.state.value.plans.size)
        assertEquals("Residência Médica", viewModel.state.value.plan?.title)
        assertEquals(listOf("Clínica Médica"), viewModel.state.value.subjects.map { it.name })
        assertEquals(listOf("Cardiologia"), viewModel.state.value.scheduledGoalsForSelectedDate.map { it.goal.title })
        assertEquals(360, viewModel.state.value.dailyTargetMinutes)

        viewModel.onIntent(DashboardIntent.SelectPlan(planAId))
        advanceUntilIdle()

        assertEquals("Concurso TRT", viewModel.state.value.plan?.title)
        assertEquals(listOf("Direito do Trabalho"), viewModel.state.value.subjects.map { it.name })
        assertEquals(listOf("CLT Art. 1-10"), viewModel.state.value.scheduledGoalsForSelectedDate.map { it.goal.title })
        assertEquals(240, viewModel.state.value.dailyTargetMinutes)

        val planA = viewModel.state.value.plan!!
        viewModel.onIntent(DashboardIntent.OpenEditPlanDialog(planA))
        viewModel.onIntent(DashboardIntent.UpdatePlanEditorTitle("Concurso TRT Atualizado"))
        viewModel.onIntent(DashboardIntent.SavePlanEditor)
        advanceUntilIdle()

        assertEquals("Concurso TRT Atualizado", viewModel.state.value.plan?.title)

        viewModel.onIntent(DashboardIntent.DeletePlan(planBId))
        advanceUntilIdle()

        assertEquals(1, viewModel.state.value.plans.size)
        assertEquals(planAId, viewModel.state.value.plan?.id)

        viewModel.onIntent(DashboardIntent.DeletePlan(planAId))
        advanceUntilIdle()
        assertEquals(1, viewModel.state.value.plans.size)
    }

    private class FakeTimeProvider(
        var todayDate: LocalDate,
        var nowMillis: Long,
        var elapsedMillis: Long,
    ) : TimeProvider {
        override fun today(): LocalDate = todayDate
        override fun currentTimeMillis(): Long = nowMillis
        override fun elapsedRealtimeMillis(): Long = elapsedMillis
    }
}
