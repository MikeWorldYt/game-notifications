// Local SQLite store so the app and its alarms work fully offline.
package com.gamenotif.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import java.time.Instant

@Database(
    entities = [TaskEntity::class, TemplateEntity::class, NotificationPrefsEntity::class],
    version = 8,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    abstract fun notificationPrefsDao(): NotificationPrefsDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `templates` (`id` TEXT NOT NULL, `game` TEXT NOT NULL, " +
                        "`name` TEXT NOT NULL, `type` TEXT NOT NULL, `params` TEXT NOT NULL, " +
                        "`updated_at` INTEGER NOT NULL, PRIMARY KEY(`id`))",
                )
            }
        }

        // Version 2 stored create-form strings as template params; templates are not user-edited yet, so reseed.
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DELETE FROM `templates`")
                TemplateSeed.defaults(Instant.now()).forEach { t ->
                    val values = ContentValues().apply {
                        put("id", t.id)
                        put("game", t.game)
                        put("name", t.name)
                        put("type", t.type)
                        put("params", t.params)
                        put("updated_at", t.updatedAt)
                    }
                    db.insert("templates", SQLiteDatabase.CONFLICT_REPLACE, values)
                }
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE `templates` SET `name` = 'Daily tasks' WHERE `id` = 'blue-archive-reset'")
                db.execSQL("UPDATE `templates` SET `name` = 'Pixels' WHERE `id` = 'wplace-recharge'")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `notification_prefs` (`task_id` TEXT NOT NULL, `sound_uri` TEXT, " +
                        "`silent` INTEGER NOT NULL, `title_template` TEXT, `body_template` TEXT, " +
                        "`use_banner_image` INTEGER NOT NULL, PRIMARY KEY(`task_id`))",
                )
            }
        }

        // Local-only column: the image is never synced, so it is nullable and absent from the server model.
        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `tasks` ADD COLUMN `image_path` TEXT")
            }
        }

        // The image became opt-out; rows saved under the old opt-in default switch it on.
        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE `notification_prefs` SET `use_banner_image` = 1")
            }
        }

        // Local-only flag: a skipped card stays hidden from the main list while its cycle is done.
        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `tasks` ADD COLUMN `skipped` INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "gamenotif.db")
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8)
                .build()
    }
}
