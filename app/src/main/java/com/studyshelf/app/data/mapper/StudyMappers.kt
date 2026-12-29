package com.studyshelf.app.data.mapper

import com.studyshelf.app.data.local.entity.QuestionLogEntity
import com.studyshelf.app.data.local.entity.StudyGoalEntity
import com.studyshelf.app.data.local.entity.StudyGoalWithSubjectRelation
import com.studyshelf.app.data.local.entity.StudyPlanEntity
import com.studyshelf.app.data.local.entity.StudySessionEntity
import com.studyshelf.app.data.local.entity.SubjectEntity
import com.studyshelf.app.domain.model.QuestionLog
import com.studyshelf.app.domain.model.StudyGoal
import com.studyshelf.app.domain.model.StudyGoalWithSubject
import com.studyshelf.app.domain.model.StudyPlan
import com.studyshelf.app.domain.model.StudySession
import com.studyshelf.app.domain.model.Subject
import java.time.DayOfWeek
import java.time.LocalDate

fun StudyPlanEntity.toDomain(): StudyPlan = StudyPlan(
    id = id,
    title = title,
    subtitle = subtitle,
    examDate = examDateEpochDay?.let(LocalDate::ofEpochDay),
    defaultDailyTargetMinutes = defaultDailyTargetMinutes,
    studyDaysOfWeek = studyDaysCsv
        .split(",")
        .mapNotNull { it.trim().toIntOrNull() }
        .filter { it in 1..7 }
        .map(DayOfWeek::of)
        .toSet(),
    onboardingCompleted = onboardingCompleted,
    isActive = isActive,
)

fun StudyPlan.toEntity(): StudyPlanEntity = StudyPlanEntity(
    id = id,
    title = title,
    subtitle = subtitle,
    examDateEpochDay = examDate?.toEpochDay(),
    defaultDailyTargetMinutes = defaultDailyTargetMinutes,
    studyDaysCsv = studyDaysOfWeek
        .map { it.value }
        .sorted()
        .joinToString(","),
    onboardingCompleted = onboardingCompleted,
    isActive = isActive,
)

fun SubjectEntity.toDomain(): Subject = Subject(
    id = id,
    planId = planId,
    name = name,
    cardColorHex = cardColorHex,
    accentColorHex = accentColorHex,
)

fun Subject.toEntity(): SubjectEntity = SubjectEntity(
    id = id,
    planId = planId,
    name = name,
    cardColorHex = cardColorHex,
    accentColorHex = accentColorHex,
)

fun StudyGoalEntity.toDomain(): StudyGoal = StudyGoal(
    id = id,
    planId = planId,
    subjectId = subjectId,
    goalNumber = goalNumber,
    title = title,
    scheduledDate = LocalDate.ofEpochDay(scheduledDateEpochDay),
    status = status,
    pendingNote = pendingNote,
    completedAtMillis = completedAtMillis,
)

fun StudyGoal.toEntity(): StudyGoalEntity = StudyGoalEntity(
    id = id,
    planId = planId,
    subjectId = subjectId,
    goalNumber = goalNumber,
    title = title,
    scheduledDateEpochDay = scheduledDate.toEpochDay(),
    status = status,
    pendingNote = pendingNote,
    completedAtMillis = completedAtMillis,
)

fun StudyGoalWithSubjectRelation.toDomain(): StudyGoalWithSubject = StudyGoalWithSubject(
    goal = goal.toDomain(),
    subject = subject.toDomain(),
)

fun StudySessionEntity.toDomain(): StudySession = StudySession(
    id = id,
    planId = planId,
    goalId = goalId,
    subjectId = subjectId,
    date = LocalDate.ofEpochDay(dateEpochDay),
    startedAtMillis = startedAtMillis,
    durationSeconds = durationSeconds,
)

fun StudySession.toEntity(): StudySessionEntity = StudySessionEntity(
    id = id,
    planId = planId,
    goalId = goalId,
    subjectId = subjectId,
    dateEpochDay = date.toEpochDay(),
    startedAtMillis = startedAtMillis,
    durationSeconds = durationSeconds,
)

fun QuestionLogEntity.toDomain(): QuestionLog = QuestionLog(
    id = id,
    planId = planId,
    subjectId = subjectId,
    goalId = goalId,
    date = LocalDate.ofEpochDay(dateEpochDay),
    totalCount = totalCount,
    correctCount = correctCount,
    wrongCount = wrongCount,
    createdAtMillis = createdAtMillis,
)

fun QuestionLog.toEntity(): QuestionLogEntity = QuestionLogEntity(
    id = id,
    planId = planId,
    subjectId = subjectId,
    goalId = goalId,
    dateEpochDay = date.toEpochDay(),
    totalCount = totalCount,
    correctCount = correctCount,
    wrongCount = wrongCount,
    createdAtMillis = createdAtMillis,
)
