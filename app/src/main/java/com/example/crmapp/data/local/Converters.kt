package com.example.crmapp.data.local

import androidx.room.TypeConverter
import com.example.crmapp.data.model.ActionType
import com.example.crmapp.data.model.OpportunityStatus

class Converters {
    @TypeConverter
    fun fromOpportunityStatus(status: OpportunityStatus): String = status.name

    @TypeConverter
    fun toOpportunityStatus(value: String): OpportunityStatus = OpportunityStatus.valueOf(value)

    @TypeConverter
    fun fromActionType(type: ActionType): String = type.name

    @TypeConverter
    fun toActionType(value: String): ActionType = ActionType.valueOf(value)
}
