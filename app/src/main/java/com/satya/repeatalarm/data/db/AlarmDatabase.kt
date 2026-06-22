package com.satya.repeatalarm.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

class AlarmTemplateConverter {
    @TypeConverter
    fun fromTemplate(t: AlarmTemplate?): String? = t?.name

    @TypeConverter
    fun toTemplate(s: String?): AlarmTemplate? = s?.let {
        runCatching { AlarmTemplate.valueOf(it) }.getOrNull()
    }
}

class LogActionConverter {
    @TypeConverter
    fun fromAction(a: LogAction?): String? = a?.name

    @TypeConverter
    fun toAction(s: String?): LogAction? = s?.let {
        runCatching { LogAction.valueOf(it) }.getOrNull()
    }
}

private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE alarms ADD COLUMN activeDaysBitmask INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE alarms ADD COLUMN windowEnabled INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE alarms ADD COLUMN windowStartMinute INTEGER NOT NULL DEFAULT 540")
        db.execSQL("ALTER TABLE alarms ADD COLUMN windowEndMinute INTEGER NOT NULL DEFAULT 1020")
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS alarm_logs (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                alarmId INTEGER NOT NULL,
                template TEXT,
                firedAtEpochMs INTEGER NOT NULL,
                action TEXT NOT NULL,
                snoozeMinutes INTEGER NOT NULL DEFAULT 0
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_alarm_logs_alarmId ON alarm_logs(alarmId)")
    }
}

@Database(
    entities = [AlarmEntity::class, AlarmLog::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(AlarmTemplateConverter::class, LogActionConverter::class)
abstract class AlarmDatabase : RoomDatabase() {
    abstract fun alarmDao(): AlarmDao
    abstract fun alarmLogDao(): AlarmLogDao

    companion object {
        @Volatile private var INSTANCE: AlarmDatabase? = null

        fun get(context: Context): AlarmDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                AlarmDatabase::class.java,
                "alarms.db"
            )
                .addMigrations(MIGRATION_1_2)
                .build()
                .also { INSTANCE = it }
        }
    }
}
