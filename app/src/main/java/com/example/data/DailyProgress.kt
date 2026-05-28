package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_progress")
data class DailyProgress(
    @PrimaryKey val date: String, // Format: yyyy-MM-dd
    
    // Gym / Workout Progress
    val gymCompleted: Boolean = false,
    val gymWeight: Float = 0.0f,
    val gymExercises: String = "", // Comma-separated or text notes of exercises
    val gymDuration: Int = 0, // In minutes
    val gymNotes: String = "",
    
    // YouTube Journey Tracker
    val ytCompleted: Boolean = false,
    val ytVideoTitle: String = "",
    val ytViews: Int = 0,
    val ytSubscribers: Int = 0,
    val ytStage: String = "None", // None, Scripting, Recording, Editing, Uploading, Published
    val ytNotes: String = "",
    
    // MPC (Math, Physics, Chemistry) Studies
    val mpcHoursStudied: Float = 0.0f,
    val mpcMathsCompleted: Boolean = false,
    val mpcMathsTopics: String = "",
    val mpcPhysicsCompleted: Boolean = false,
    val mpcPhysicsTopics: String = "",
    val mpcChemistryCompleted: Boolean = false,
    val mpcChemistryTopics: String = "",
    val mpcNotes: String = ""
)
