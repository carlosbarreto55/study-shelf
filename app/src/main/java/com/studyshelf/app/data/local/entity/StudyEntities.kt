package com.studyshelf.app.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.studyshelf.app.domain.model.GoalStatus

@Entity(tableName = "study_plans")
data class StudyPlanEntity(
    @PrimaryKey val id: Long = 1L,
    val title: String,
    val subtitle: String,
    val examDateEpochDay: Long?,
    val defaultDailyTargetMinutes: Int,
    val studyDaysCsv: String,
    val onboardingCompleted: Boolean,
)

@Entity(tableName = "daily_target_overrides")
data class DailyTargetOverrideEntity(
    @PrimaryKey val dateEpochDay: Long,
    val targetMinutes: Int,
)

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val cardColorHex: Long,
    val accentColorHex: Long,
)

@Entity(
    tableName = "study_goals",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["subjectId"]),
        Index(value = ["scheduledDateEpochDay"]),
        Index(value = ["status"]),
    ],
)
data class StudyGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val subjectId: Long,
    val goalNumber: Int,
    val title: String,
    val scheduledDateEpochDay: Long,
    val status: GoalStatus = GoalStatus.TODO,
    val pendingNote: String? = null,
    val completedAtMillis: Long? = null,
)

data class StudyGoalWithSubjectRelation(
    @Embedded val goal: StudyGoalEntity,
    @Relation(
        parentColumn = "subjectId",
        entityColumn = "id",
    )
    val subject: SubjectEntity,
)

@Entity(
    tableName = "study_sessions",
    foreignKeys = [
        ForeignKey(
            entity = StudyGoalEntity::class,
            parentColumns = ["id"],
            childColumns = ["goalId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["goalId"]),
        Index(value = ["subjectId"]),
        Index(value = ["dateEpochDay"]),
    ],
)
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val goalId: Long,
    val subjectId: Long,
    val dateEpochDay: Long,
    val startedAtMillis: Long,
    val durationSeconds: Long,
)

@Entity(
    tableName = "question_logs",
    indices = [
        Index(value = ["dateEpochDay"]),
        Index(value = ["subjectId"]),
    ],
)
data class QuestionLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val subjectId: Long?,
    val goalId: Long?,
    val dateEpochDay: Long,
    val totalCount: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val createdAtMillis: Long,
)
