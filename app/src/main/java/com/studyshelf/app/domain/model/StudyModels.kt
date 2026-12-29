package com.studyshelf.app.domain.model

import java.time.DayOfWeek
import java.time.LocalDate

data class StudyPlan(
    val id: Long = 0L,
    val title: String,
    val subtitle: String,
    val examDate: LocalDate?,
    val defaultDailyTargetMinutes: Int,
    val studyDaysOfWeek: Set<DayOfWeek>,
    val onboardingCompleted: Boolean,
    val isActive: Boolean = false,
) {
    companion object {
        const val DEFAULT_PLAN_ID = 1L
        const val DEFAULT_DAILY_TARGET_MINUTES = 240
    }
}

data class Subject(
    val id: Long = 0L,
    val planId: Long = 0L,
    val name: String,
    val cardColorHex: Long,
    val accentColorHex: Long,
)

enum class GoalStatus {
    TODO,
    PARTIAL,
    COMPLETED,
}

data class StudyGoal(
    val id: Long = 0L,
    val planId: Long = 0L,
    val subjectId: Long,
    val goalNumber: Int,
    val title: String,
    val scheduledDate: LocalDate,
    val status: GoalStatus = GoalStatus.TODO,
    val pendingNote: String? = null,
    val completedAtMillis: Long? = null,
)

data class StudyGoalWithSubject(
    val goal: StudyGoal,
    val subject: Subject,
)

data class StudySession(
    val id: Long = 0L,
    val planId: Long = 0L,
    val goalId: Long,
    val subjectId: Long,
    val date: LocalDate,
    val startedAtMillis: Long,
    val durationSeconds: Long,
)

data class QuestionLog(
    val id: Long = 0L,
    val planId: Long = 0L,
    val subjectId: Long?,
    val goalId: Long?,
    val date: LocalDate,
    val totalCount: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val createdAtMillis: Long,
)

enum class SummaryPeriod {
    DAY,
    WEEK,
    ALL_PLAN,
}

data class SubjectTimeSlice(
    val subject: Subject,
    val durationSeconds: Long,
    val questionSummary: QuestionSummary = QuestionSummary(),
)

data class QuestionSummary(
    val totalCount: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
) {
    val accuracyPercent: Int?
        get() = if (totalCount > 0) ((correctCount * 100.0) / totalCount).toInt() else null
}
