package com.studyshelf.app.data.local

import androidx.room.TypeConverter
import com.studyshelf.app.domain.model.GoalStatus

class StudyShelfConverters {
    @TypeConverter
    fun fromGoalStatus(status: GoalStatus): String = status.name

    @TypeConverter
    fun toGoalStatus(value: String): GoalStatus = GoalStatus.valueOf(value)
}
