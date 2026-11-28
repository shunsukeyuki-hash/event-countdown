package com.example.eventcountdown.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "date")
    val dateString: String // "YYYY-MM-DD" 形式
) {
    fun toLocalDate(): LocalDate {
        return LocalDate.parse(dateString)
    }

    companion object {
        fun from(id: Long = 0, title: String, date: LocalDate): EventEntity {
            return EventEntity(
                id = id,
                title = title,
                dateString = date.toString() // ISO-8601 "YYYY-MM-DD"
            )
        }
    }
}
