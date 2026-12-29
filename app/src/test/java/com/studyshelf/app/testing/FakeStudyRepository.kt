package com.studyshelf.app.testing

import com.studyshelf.app.domain.model.GoalStatus
import com.studyshelf.app.domain.model.QuestionLog
import com.studyshelf.app.domain.model.StudyGoal
import com.studyshelf.app.domain.model.StudyGoalWithSubject
import com.studyshelf.app.domain.model.StudyPlan
import com.studyshelf.app.domain.model.StudySession
import com.studyshelf.app.domain.model.Subject
import com.studyshelf.app.domain.repository.StudyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class FakeStudyRepository : StudyRepository {
    private val plansFlow = MutableStateFlow<List<StudyPlan>>(emptyList())
    private val overridesFlow = MutableStateFlow<Map<Pair<Long, LocalDate>, Int>>(emptyMap())
    private val subjectsFlow = MutableStateFlow<List<Subject>>(emptyList())
    private val goalsFlow = MutableStateFlow<List<StudyGoal>>(emptyList())
    private val sessionsFlow = MutableStateFlow<List<StudySession>>(emptyList())
    private val questionLogsFlow = MutableStateFlow<List<QuestionLog>>(emptyList())

    private var nextPlanId = 1L
    private var nextSubjectId = 1L
    private var nextGoalId = 1L
    private val nextGoalNumberByPlan = mutableMapOf<Long, Int>()
    private var nextSessionId = 1L
    private var nextQuestionLogId = 1L

    val savedPlans: List<StudyPlan> get() = plansFlow.value
    val savedPlan: StudyPlan? get() = plansFlow.value.firstOrNull { it.isActive } ?: plansFlow.value.firstOrNull()
    val savedSubjects: List<Subject> get() = subjectsFlow.value
    val savedGoals: List<StudyGoal> get() = goalsFlow.value
    val savedSessions: List<StudySession> get() = sessionsFlow.value
    val savedQuestionLogs: List<QuestionLog> get() = questionLogsFlow.value

    override fun observePlans(): Flow<List<StudyPlan>> = plansFlow

    override fun observeActivePlan(): Flow<StudyPlan?> =
        plansFlow.map { plans ->
            plans.firstOrNull { it.isActive } ?: plans.firstOrNull()
        }

    override suspend fun createPlan(plan: StudyPlan, activate: Boolean): Long {
        val id = nextPlanId++
        val existing = if (activate) {
            plansFlow.value.map { it.copy(isActive = false) }
        } else {
            plansFlow.value
        }
        val created = plan.copy(id = id, isActive = activate || existing.isEmpty())
        plansFlow.value = existing + created
        return id
    }

    override suspend fun updatePlan(plan: StudyPlan) {
        plansFlow.value = plansFlow.value.map { if (it.id == plan.id) plan else it }
    }

    override suspend fun setActivePlan(planId: Long) {
        plansFlow.value = plansFlow.value.map { it.copy(isActive = it.id == planId) }
    }

    override suspend fun deletePlan(planId: Long) {
        val remaining = plansFlow.value.filterNot { it.id == planId }
        plansFlow.value = if (remaining.isNotEmpty() && remaining.none { it.isActive }) {
            remaining.mapIndexed { idx, p -> if (idx == 0) p.copy(isActive = true) else p }
        } else {
            remaining
        }
        overridesFlow.value = overridesFlow.value.filterKeys { it.first != planId }
        subjectsFlow.value = subjectsFlow.value.filterNot { it.planId == planId }
        goalsFlow.value = goalsFlow.value.filterNot { it.planId == planId }
        sessionsFlow.value = sessionsFlow.value.filterNot { it.planId == planId }
        questionLogsFlow.value = questionLogsFlow.value.filterNot { it.planId == planId }
    }

    override fun observeDailyTargetMinutes(planId: Long, date: LocalDate): Flow<Int> =
        combine(plansFlow, overridesFlow) { plans, overrides ->
            val plan = plans.firstOrNull { it.id == planId }
            overrides[planId to date] ?: plan?.defaultDailyTargetMinutes ?: StudyPlan.DEFAULT_DAILY_TARGET_MINUTES
        }

    override suspend fun setDailyTargetMinutes(planId: Long, date: LocalDate, targetMinutes: Int) {
        overridesFlow.value = overridesFlow.value + ((planId to date) to targetMinutes.coerceIn(30, 16 * 60))
    }

    override fun observeSubjects(planId: Long): Flow<List<Subject>> =
        subjectsFlow.map { list -> list.filter { it.planId == planId }.sortedBy { it.name.lowercase() } }

    override suspend fun saveSubject(subject: Subject): Long {
        val id = if (subject.id == 0L) nextSubjectId++ else subject.id
        val saved = subject.copy(id = id)
        subjectsFlow.value = subjectsFlow.value.filterNot { it.id == id } + saved
        return id
    }

    override suspend fun saveSubjects(subjects: List<Subject>): List<Long> =
        subjects.map { saveSubject(it) }

    override suspend fun deleteSubject(subjectId: Long) {
        subjectsFlow.value = subjectsFlow.value.filterNot { it.id == subjectId }
        goalsFlow.value = goalsFlow.value.filterNot { it.subjectId == subjectId }
    }

    private fun goalsWithSubjects(planId: Long): Flow<List<StudyGoalWithSubject>> =
        combine(goalsFlow, subjectsFlow) { goals, subjects ->
            val byId = subjects.filter { it.planId == planId }.associateBy { it.id }
            goals.filter { it.planId == planId }.mapNotNull { goal ->
                byId[goal.subjectId]?.let { subject -> StudyGoalWithSubject(goal, subject) }
            }
        }

    override fun observeGoalsForDate(planId: Long, date: LocalDate): Flow<List<StudyGoalWithSubject>> =
        goalsWithSubjects(planId).map { list -> list.filter { it.goal.scheduledDate == date } }

    override fun observePendingGoals(planId: Long): Flow<List<StudyGoalWithSubject>> =
        goalsWithSubjects(planId).map { list -> list.filter { it.goal.status == GoalStatus.PARTIAL } }

    override fun observeAllGoals(planId: Long): Flow<List<StudyGoalWithSubject>> =
        goalsWithSubjects(planId)

    override fun observeScheduledDatesInRange(
        planId: Long,
        start: LocalDate,
        end: LocalDate,
    ): Flow<Set<LocalDate>> =
        goalsFlow.map { goals ->
            goals.filter { it.planId == planId }
                .map { it.scheduledDate }
                .filter { !it.isBefore(start) && !it.isAfter(end) }
                .toSet()
        }

    override suspend fun createGoal(
        planId: Long,
        subjectId: Long,
        title: String,
        scheduledDate: LocalDate,
    ): Long {
        val id = nextGoalId++
        val nextNum = (nextGoalNumberByPlan[planId] ?: 0) + 1
        nextGoalNumberByPlan[planId] = nextNum
        val goal = StudyGoal(
            id = id,
            planId = planId,
            subjectId = subjectId,
            goalNumber = nextNum,
            title = title.trim(),
            scheduledDate = scheduledDate,
            status = GoalStatus.TODO,
        )
        goalsFlow.value = goalsFlow.value + goal
        return id
    }

    override suspend fun updateGoal(goal: StudyGoal) {
        goalsFlow.value = goalsFlow.value.map { if (it.id == goal.id) goal else it }
    }

    override suspend fun updateGoalStatus(
        goalId: Long,
        status: GoalStatus,
        pendingNote: String?,
        completedAtMillis: Long?,
    ) {
        goalsFlow.value = goalsFlow.value.map {
            if (it.id == goalId) {
                it.copy(
                    status = status,
                    pendingNote = pendingNote?.takeIf { n -> n.isNotBlank() },
                    completedAtMillis = completedAtMillis,
                )
            } else {
                it
            }
        }
    }

    override suspend fun deleteGoal(goalId: Long) {
        goalsFlow.value = goalsFlow.value.filterNot { it.id == goalId }
    }

    override fun observeSessionsForDate(planId: Long, date: LocalDate): Flow<List<StudySession>> =
        sessionsFlow.map { list -> list.filter { it.planId == planId && it.date == date } }

    override fun observeSessionsInRange(
        planId: Long,
        start: LocalDate,
        end: LocalDate,
    ): Flow<List<StudySession>> =
        sessionsFlow.map { list ->
            list.filter { it.planId == planId && !it.date.isBefore(start) && !it.date.isAfter(end) }
        }

    override fun observeAllSessions(planId: Long): Flow<List<StudySession>> =
        sessionsFlow.map { list -> list.filter { it.planId == planId } }

    override suspend fun recordSession(session: StudySession): Long {
        val id = nextSessionId++
        sessionsFlow.value = sessionsFlow.value + session.copy(id = id)
        return id
    }

    override fun observeQuestionLogsForDate(planId: Long, date: LocalDate): Flow<List<QuestionLog>> =
        questionLogsFlow.map { list -> list.filter { it.planId == planId && it.date == date } }

    override fun observeQuestionLogsInRange(
        planId: Long,
        start: LocalDate,
        end: LocalDate,
    ): Flow<List<QuestionLog>> =
        questionLogsFlow.map { list ->
            list.filter { it.planId == planId && !it.date.isBefore(start) && !it.date.isAfter(end) }
        }

    override fun observeAllQuestionLogs(planId: Long): Flow<List<QuestionLog>> =
        questionLogsFlow.map { list -> list.filter { it.planId == planId } }

    override suspend fun recordQuestionLog(log: QuestionLog): Long {
        val id = nextQuestionLogId++
        questionLogsFlow.value = questionLogsFlow.value + log.copy(id = id)
        return id
    }
}
