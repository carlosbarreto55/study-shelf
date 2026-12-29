package com.studyshelf.app.core.di

import android.content.Context
import androidx.room.Room
import com.studyshelf.app.data.local.StudyShelfDatabase
import com.studyshelf.app.data.local.dao.QuestionLogDao
import com.studyshelf.app.data.local.dao.StudyGoalDao
import com.studyshelf.app.data.local.dao.StudyPlanDao
import com.studyshelf.app.data.local.dao.StudySessionDao
import com.studyshelf.app.data.local.dao.SubjectDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): StudyShelfDatabase =
        Room.databaseBuilder(
            context,
            StudyShelfDatabase::class.java,
            StudyShelfDatabase.DATABASE_NAME,
        )
            .addMigrations(StudyShelfDatabase.MIGRATION_1_2)
            .build()

    @Provides
    fun provideStudyPlanDao(db: StudyShelfDatabase): StudyPlanDao = db.studyPlanDao()

    @Provides
    fun provideSubjectDao(db: StudyShelfDatabase): SubjectDao = db.subjectDao()

    @Provides
    fun provideStudyGoalDao(db: StudyShelfDatabase): StudyGoalDao = db.studyGoalDao()

    @Provides
    fun provideStudySessionDao(db: StudyShelfDatabase): StudySessionDao = db.studySessionDao()

    @Provides
    fun provideQuestionLogDao(db: StudyShelfDatabase): QuestionLogDao = db.questionLogDao()
}
