package com.studyshelf.app.feature.onboarding

import com.studyshelf.app.core.time.TimeProvider
import com.studyshelf.app.domain.model.StudyPlan
import com.studyshelf.app.testing.FakeStudyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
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
class OnboardingViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeStudyRepository
    private lateinit var fakeTime: FakeTimeProvider
    private lateinit var viewModel: OnboardingViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeStudyRepository()
        fakeTime = FakeTimeProvider(LocalDate.of(2026, 12, 29))
        viewModel = OnboardingViewModel(repository, fakeTime)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `nextStep blocks progression when plan title is blank`() {
        viewModel.onIntent(OnboardingIntent.NextStep)

        assertEquals(OnboardingStep.GOAL_INFO, viewModel.state.value.currentStep)
        assertNotNull(viewModel.state.value.validationError)
    }

    @Test
    fun `adding duplicate subject shows validation error`() {
        viewModel.onIntent(OnboardingIntent.UpdateSubjectNameInput("Filosofia"))
        viewModel.onIntent(OnboardingIntent.AddDraftSubject)
        viewModel.onIntent(OnboardingIntent.UpdateSubjectNameInput("filosofia"))
        viewModel.onIntent(OnboardingIntent.AddDraftSubject)

        assertEquals(1, viewModel.state.value.draftSubjects.size)
        assertNotNull(viewModel.state.value.validationError)
    }

    @Test
    fun `completing full onboarding persists plan, subjects, and initial goals`() = runTest(testDispatcher) {
        val examDate = LocalDate.of(2027, 1, 10)
        val goalDate = LocalDate.of(2026, 12, 29)

        viewModel.onIntent(OnboardingIntent.UpdatePlanTitle("Meu Plano Personalizado"))
        viewModel.onIntent(OnboardingIntent.UpdatePlanSubtitle("Ciclo intensivo"))
        viewModel.onIntent(OnboardingIntent.SelectExamDate(examDate))
        viewModel.onIntent(OnboardingIntent.NextStep)
        assertEquals(OnboardingStep.DAILY_ROUTINE, viewModel.state.value.currentStep)

        viewModel.onIntent(OnboardingIntent.AdjustDailyTarget(120))
        assertEquals(360, viewModel.state.value.dailyTargetMinutes)
        viewModel.onIntent(OnboardingIntent.NextStep)
        assertEquals(OnboardingStep.SUBJECTS, viewModel.state.value.currentStep)

        viewModel.onIntent(OnboardingIntent.UpdateSubjectNameInput("Direito Administrativo"))
        viewModel.onIntent(OnboardingIntent.AddDraftSubject)
        viewModel.onIntent(OnboardingIntent.NextStep)
        assertEquals(OnboardingStep.INITIAL_GOALS, viewModel.state.value.currentStep)

        viewModel.onIntent(OnboardingIntent.UpdateGoalTitleInput("Agentes Públicos"))
        viewModel.onIntent(OnboardingIntent.SelectGoalDate(goalDate))
        viewModel.onIntent(OnboardingIntent.AddDraftGoal)

        var navigated = false
        val job = launch {
            val effect = viewModel.effect.first()
            navigated = effect == OnboardingEffect.NavigateToDashboard
        }

        viewModel.onIntent(OnboardingIntent.FinishOnboarding)
        advanceUntilIdle()
        job.cancel()

        assertTrue(navigated)
        assertNull(viewModel.state.value.validationError)
        assertEquals("Meu Plano Personalizado", repository.savedPlan?.title)
        assertEquals(examDate, repository.savedPlan?.examDate)
        assertEquals(360, repository.savedPlan?.defaultDailyTargetMinutes)
        assertTrue(repository.savedPlan?.onboardingCompleted == true)
        assertTrue(repository.savedPlan?.isActive == true)
        assertEquals(1, repository.savedSubjects.size)
        assertEquals(repository.savedPlan?.id, repository.savedSubjects.first().planId)
        assertEquals("Direito Administrativo", repository.savedSubjects.first().name)
        assertEquals(1, repository.savedGoals.size)
        assertEquals(repository.savedPlan?.id, repository.savedGoals.first().planId)
        assertEquals("Agentes Públicos", repository.savedGoals.first().title)
        assertEquals(goalDate, repository.savedGoals.first().scheduledDate)
    }

    @Test
    fun `creating an additional plan preserves existing plans and activates the new one`() = runTest(testDispatcher) {
        repository.createPlan(
            StudyPlan(
                title = "Plano Existente",
                subtitle = "",
                examDate = null,
                defaultDailyTargetMinutes = 180,
                studyDaysOfWeek = setOf(DayOfWeek.MONDAY),
                onboardingCompleted = true,
            ),
            activate = true,
        )

        viewModel.onIntent(OnboardingIntent.UpdatePlanTitle("Segundo Plano"))
        viewModel.onIntent(OnboardingIntent.NextStep)
        viewModel.onIntent(OnboardingIntent.NextStep)
        viewModel.onIntent(OnboardingIntent.UpdateSubjectNameInput("Matemática"))
        viewModel.onIntent(OnboardingIntent.AddDraftSubject)
        viewModel.onIntent(OnboardingIntent.NextStep)
        viewModel.onIntent(OnboardingIntent.FinishOnboarding)
        advanceUntilIdle()

        assertEquals(2, repository.savedPlans.size)
        assertEquals("Segundo Plano", repository.savedPlan?.title)
        assertTrue(repository.savedPlan?.isActive == true)
    }

    private class FakeTimeProvider(
        private val todayDate: LocalDate,
    ) : TimeProvider {
        override fun today(): LocalDate = todayDate
        override fun currentTimeMillis(): Long = 1_700_000_000_000L
        override fun elapsedRealtimeMillis(): Long = 1_000L
    }
}
