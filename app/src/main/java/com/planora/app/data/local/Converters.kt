package com.planora.app.data.local

import androidx.room.TypeConverter
import com.planora.app.data.local.entity.Priority
import com.planora.app.data.local.entity.TaskType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

/**
 * Convertisseurs Room : SQLite ne connaît que les nombres et le texte.
 * Ces fonctions traduisent les types Kotlin (dates, heures, énumérations) en colonnes simples.
 *
 * - [LocalDate] est stocké en nombre de jours depuis le 1er janvier 1970 (facile à trier et comparer).
 * - [LocalTime] est stocké en minutes depuis minuit (0 à 1439).
 * - [DayOfWeek] est stocké de 1 (lundi) à 7 (dimanche).
 * - Les énumérations sont stockées par leur nom (lisible dans la base de données).
 */
class Converters {
    @TypeConverter
    fun localDateToEpochDay(date: LocalDate?): Long? = date?.toEpochDay()

    @TypeConverter
    fun epochDayToLocalDate(epochDay: Long?): LocalDate? = epochDay?.let(LocalDate::ofEpochDay)

    @TypeConverter
    fun localTimeToMinutes(time: LocalTime?): Int? = time?.let { it.hour * 60 + it.minute }

    @TypeConverter
    fun minutesToLocalTime(minutes: Int?): LocalTime? = minutes?.let { LocalTime.of(it / 60, it % 60) }

    @TypeConverter
    fun dayOfWeekToInt(day: DayOfWeek?): Int? = day?.value

    @TypeConverter
    fun intToDayOfWeek(value: Int?): DayOfWeek? = value?.let(DayOfWeek::of)

    @TypeConverter
    fun taskTypeToString(type: TaskType?): String? = type?.name

    @TypeConverter
    fun stringToTaskType(value: String?): TaskType? =
        value?.let { runCatching { TaskType.valueOf(it) }.getOrDefault(TaskType.OTHER) }

    @TypeConverter
    fun priorityToString(priority: Priority?): String? = priority?.name

    @TypeConverter
    fun stringToPriority(value: String?): Priority? =
        value?.let { runCatching { Priority.valueOf(it) }.getOrDefault(Priority.MEDIUM) }
}
