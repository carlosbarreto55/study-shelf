package com.studyshelf.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.studyshelf.app.data.local.dao.QuestionLogDao
import com.studyshelf.app.data.local.dao.StudyGoalDao
import com.studyshelf.app.data.local.dao.StudyPlanDao
import com.studyshelf.app.data.local.dao.StudySessionDao
import com.studyshelf.app.data.local.dao.SubjectDao
import com.studyshelf.app.data.local.entity.DailyTargetOverrideEntity
import com.studyshelf.app.data.local.entity.QuestionLogEntity
import com.studyshelf.app.data.local.entity.StudyGoalEntity
import com.studyshelf.app.data.local.entity.StudyPlanEntity
import com.studyshelf.app.data.local.entity.StudySessionEntity
import com.studyshelf.app.data.local.entity.SubjectEntity

@Database(
    entities = [
        StudyPlanEntity::class,
        DailyTargetOverrideEntity::class,
        SubjectEntity::class,
        StudyGoalEntity::class,
        StudySessionEntity::class,
        QuestionLogEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(StudyShelfConverters::class)
abstract class StudyShelfDatabase : RoomDatabase() {
    abstract fun studyPlanDao(): StudyPlanDao
    abstract fun subjectDao(): SubjectDao
    abstract fun studyGoalDao(): StudyGoalDao
    abstract fun studySessionDao(): StudySessionDao
    abstract fun questionLogDao(): QuestionLogDao

    companion object {
        const val DATABASE_NAME = "studyshelf.db"
    }
}
