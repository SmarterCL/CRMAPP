package com.example.crmapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.crmapp.data.model.AIAction
import com.example.crmapp.data.model.Opportunity
import com.example.crmapp.data.model.Proposal

@Database(
    entities = [Opportunity::class, Proposal::class, AIAction::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun crmDao(): CrmDao
}
