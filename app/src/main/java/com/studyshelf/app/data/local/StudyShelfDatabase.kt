package com.studyshelf.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    version = 2,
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

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val existingPlanId: Long? = db.query(
                    "SELECT id FROM study_plans ORDER BY id ASC LIMIT 1"
                ).use { cursor ->
                    if (cursor.moveToFirst()) cursor.getLong(0) else null
                }

                // 1. Migrate study_plans (add AUTOINCREMENT id and isActive column)
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `study_plans_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `subtitle` TEXT NOT NULL,
                        `examDateEpochDay` INTEGER,
                        `defaultDailyTargetMinutes` INTEGER NOT NULL,
                        `studyDaysCsv` TEXT NOT NULL,
                        `onboardingCompleted` INTEGER NOT NULL,
                        `isActive` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                if (existingPlanId != null) {
                    db.execSQL(
                        """
                        INSERT INTO `study_plans_new` (
                            `id`, `title`, `subtitle`, `examDateEpochDay`,
                            `defaultDailyTargetMinutes`, `studyDaysCsv`, `onboardingCompleted`, `isActive`
                        )
                        SELECT `id`, `title`, `subtitle`, `examDateEpochDay`,
                               `defaultDailyTargetMinutes`, `studyDaysCsv`, `onboardingCompleted`,
                               CASE WHEN `id` = $existingPlanId THEN 1 ELSE 0 END
                        FROM `study_plans`
                        """.trimIndent()
                    )
                }
                db.execSQL("DROP TABLE `study_plans`")
                db.execSQL("ALTER TABLE `study_plans_new` RENAME TO `study_plans`")

                // 2. Migrate daily_target_overrides (composite PK with planId)
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `daily_target_overrides_new` (
                        `planId` INTEGER NOT NULL,
                        `dateEpochDay` INTEGER NOT NULL,
                        `targetMinutes` INTEGER NOT NULL,
                        PRIMARY KEY(`planId`, `dateEpochDay`),
                        FOREIGN KEY(`planId`) REFERENCES `study_plans`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                if (existingPlanId != null) {
                    db.execSQL(
                        """
                        INSERT INTO `daily_target_overrides_new` (`planId`, `dateEpochDay`, `targetMinutes`)
                        SELECT $existingPlanId, `dateEpochDay`, `targetMinutes`
                        FROM `daily_target_overrides`
                        """.trimIndent()
                    )
                }
                db.execSQL("DROP TABLE `daily_target_overrides`")
                db.execSQL("ALTER TABLE `daily_target_overrides_new` RENAME TO `daily_target_overrides`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_daily_target_overrides_planId` ON `daily_target_overrides` (`planId`)")

                // 3. Migrate question_logs (scope to planId)
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `question_logs_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `planId` INTEGER NOT NULL,
                        `subjectId` INTEGER,
                        `goalId` INTEGER,
                        `dateEpochDay` INTEGER NOT NULL,
                        `totalCount` INTEGER NOT NULL,
                        `correctCount` INTEGER NOT NULL,
                        `wrongCount` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        FOREIGN KEY(`planId`) REFERENCES `study_plans`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                if (existingPlanId != null) {
                    db.execSQL(
                        """
                        INSERT INTO `question_logs_new` (
                            `id`, `planId`, `subjectId`, `goalId`, `dateEpochDay`,
                            `totalCount`, `correctCount`, `wrongCount`, `createdAtMillis`
                        )
                        SELECT `id`, $existingPlanId, `subjectId`, `goalId`, `dateEpochDay`,
                               `totalCount`, `correctCount`, `wrongCount`, `createdAtMillis`
                        FROM `question_logs`
                        """.trimIndent()
                    )
                }
                db.execSQL("DROP TABLE `question_logs`")
                db.execSQL("ALTER TABLE `question_logs_new` RENAME TO `question_logs`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_question_logs_planId` ON `question_logs` (`planId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_question_logs_dateEpochDay` ON `question_logs` (`dateEpochDay`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_question_logs_subjectId` ON `question_logs` (`subjectId`)")

                // 4. Rename FK-chained tables (child -> parent) so recreated tables use final names cleanly
                db.execSQL("ALTER TABLE `study_sessions` RENAME TO `study_sessions_old`")
                db.execSQL("ALTER TABLE `study_goals` RENAME TO `study_goals_old`")
                db.execSQL("ALTER TABLE `subjects` RENAME TO `subjects_old`")

                // 5. Recreate subjects
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `subjects` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `planId` INTEGER NOT NULL,
                        `name` TEXT NOT NULL,
                        `cardColorHex` INTEGER NOT NULL,
                        `accentColorHex` INTEGER NOT NULL,
                        FOREIGN KEY(`planId`) REFERENCES `study_plans`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                if (existingPlanId != null) {
                    db.execSQL(
                        """
                        INSERT INTO `subjects` (`id`, `planId`, `name`, `cardColorHex`, `accentColorHex`)
                        SELECT `id`, $existingPlanId, `name`, `cardColorHex`, `accentColorHex`
                        FROM `subjects_old`
                        """.trimIndent()
                    )
                }

                // 6. Recreate study_goals
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `study_goals` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `planId` INTEGER NOT NULL,
                        `subjectId` INTEGER NOT NULL,
                        `goalNumber` INTEGER NOT NULL,
                        `title` TEXT NOT NULL,
                        `scheduledDateEpochDay` INTEGER NOT NULL,
                        `status` TEXT NOT NULL,
                        `pendingNote` TEXT,
                        `completedAtMillis` INTEGER,
                        FOREIGN KEY(`planId`) REFERENCES `study_plans`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                if (existingPlanId != null) {
                    db.execSQL(
                        """
                        INSERT INTO `study_goals` (
                            `id`, `planId`, `subjectId`, `goalNumber`, `title`,
                            `scheduledDateEpochDay`, `status`, `pendingNote`, `completedAtMillis`
                        )
                        SELECT `id`, $existingPlanId, `subjectId`, `goalNumber`, `title`,
                               `scheduledDateEpochDay`, `status`, `pendingNote`, `completedAtMillis`
                        FROM `study_goals_old`
                        """.trimIndent()
                    )
                }

                // 7. Recreate study_sessions
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `study_sessions` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `planId` INTEGER NOT NULL,
                        `goalId` INTEGER NOT NULL,
                        `subjectId` INTEGER NOT NULL,
                        `dateEpochDay` INTEGER NOT NULL,
                        `startedAtMillis` INTEGER NOT NULL,
                        `durationSeconds` INTEGER NOT NULL,
                        FOREIGN KEY(`planId`) REFERENCES `study_plans`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`goalId`) REFERENCES `study_goals`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                if (existingPlanId != null) {
                    db.execSQL(
                        """
                        INSERT INTO `study_sessions` (
                            `id`, `planId`, `goalId`, `subjectId`,
                            `dateEpochDay`, `startedAtMillis`, `durationSeconds`
                        )
                        SELECT `id`, $existingPlanId, `goalId`, `subjectId`,
                               `dateEpochDay`, `startedAtMillis`, `durationSeconds`
                        FROM `study_sessions_old`
                        """.trimIndent()
                    )
                }

                // 8. Drop old temporary tables (child -> parent) before creating indices to avoid name collisions
                db.execSQL("DROP TABLE `study_sessions_old`")
                db.execSQL("DROP TABLE `study_goals_old`")
                db.execSQL("DROP TABLE `subjects_old`")

                // 9. Create indices on recreated tables
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_subjects_planId` ON `subjects` (`planId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_study_goals_planId` ON `study_goals` (`planId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_study_goals_subjectId` ON `study_goals` (`subjectId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_study_goals_scheduledDateEpochDay` ON `study_goals` (`scheduledDateEpochDay`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_study_goals_status` ON `study_goals` (`status`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_study_sessions_planId` ON `study_sessions` (`planId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_study_sessions_goalId` ON `study_sessions` (`goalId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_study_sessions_subjectId` ON `study_sessions` (`subjectId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_study_sessions_dateEpochDay` ON `study_sessions` (`dateEpochDay`)")
            }
        }
    }
}
