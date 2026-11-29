package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.system.DevicePerformanceEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class DbMaintenanceReport(
    val totalSizeBytes: Long,
    val walSizeBytes: Long,
    val integrityOk: Boolean,
    val journalMode: String,
    val durationMs: Long,
    val totalMessages: Int,
    val totalTemplates: Int,
    val totalLocalContacts: Int
)

@Database(
    entities = [
        SmsMessageEntity::class,
        MessageTemplateEntity::class,
        SavedContactEntity::class,
        SystemSyncStateEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class SiriSmsDatabase : RoomDatabase() {
    abstract fun dao(): SiriSmsDao

    companion object {
        const val DATABASE_NAME = "sirisms_encrypted_vault.db"

        @Volatile
        private var INSTANCE: SiriSmsDatabase? = null

        /**
         * Non-destructive migration from schema v1 -> v2:
         * Preserves 100% of existing messages, templates, and contacts while adding the
         * Android System Sync state table and composite performance indexes.
         */
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `system_sync_state` (
                        `id` INTEGER NOT NULL,
                        `lastSmsSyncTimestamp` INTEGER NOT NULL,
                        `lastContactsSyncTimestamp` INTEGER NOT NULL,
                        `lastDbOptimizeTimestamp` INTEGER NOT NULL,
                        `syncedSmsCount` INTEGER NOT NULL,
                        `syncedContactsCount` INTEGER NOT NULL,
                        `performanceTier` TEXT NOT NULL,
                        `dbSizeBytes` INTEGER NOT NULL,
                        `integrityStatus` TEXT NOT NULL,
                        `androidApiLevel` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                ensurePerformanceIndexes(db)
            }
        }

        private fun ensurePerformanceIndexes(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS idx_sms_active_timestamp ON sms_messages(isDeleted, status, timestamp DESC)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS idx_sms_phone ON sms_messages(phoneNumber)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS idx_sms_deleted ON sms_messages(isDeleted, deletedAt DESC)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS idx_contacts_phone ON saved_contacts(phoneNumber)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS idx_templates_active ON message_templates(isDeleted, usageCount DESC, updatedAt DESC)"
            )
        }

        private fun applyAdaptiveSqlitePragmas(db: SupportSQLiteDatabase, appCtx: Context) {
            val profile = DevicePerformanceEngine.profile(appCtx)
            // Safe hardware-scaled SQLite WAL tuning:
            // - Low-RAM phones use 4MB cache and 0 mmap to prevent OOM
            // - High-RAM phones unlock 16-32MB cache and 64-128MB mmap for instant queries
            db.execSQL("PRAGMA busy_timeout = ${profile.sqliteBusyTimeoutMs}")
            db.execSQL("PRAGMA synchronous = NORMAL")
            db.execSQL("PRAGMA temp_store = MEMORY")
            db.execSQL("PRAGMA cache_size = ${profile.sqliteCacheSizeKb}")
            db.execSQL("PRAGMA mmap_size = ${profile.sqliteMmapBytes}")
            db.execSQL("PRAGMA wal_autocheckpoint = ${profile.walAutoCheckpointPages}")
            db.execSQL("PRAGMA foreign_keys = ON")
        }

        fun getInstance(context: Context): SiriSmsDatabase {
            val appCtx = context.applicationContext
            com.example.security.VaultCryptoManager.registerContextOnly(appCtx)
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    appCtx,
                    SiriSmsDatabase::class.java,
                    DATABASE_NAME
                )
                    .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                    .addMigrations(MIGRATION_1_2)
                    .addCallback(object : Callback() {
                        override fun onDestructiveMigration(db: SupportSQLiteDatabase) {
                            super.onDestructiveMigration(db)
                            runCatching {
                                appCtx.getSharedPreferences("mengitex_db_meta", Context.MODE_PRIVATE)
                                    .edit().putBoolean("db_indexes_v2_ready", false).apply()
                            }
                        }

                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            runCatching {
                                applyAdaptiveSqlitePragmas(db, appCtx)
                                val dbMeta = appCtx.getSharedPreferences("mengitex_db_meta", Context.MODE_PRIVATE)
                                if (!dbMeta.getBoolean("db_indexes_v2_ready", false)) {
                                    ensurePerformanceIndexes(db)
                                    dbMeta.edit().putBoolean("db_indexes_v2_ready", true).apply()
                                }
                            }
                        }
                    })
                    .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        /**
         * Computes real on-disk SQLite footprint (main .db + -wal + -shm files).
         */
        fun getDatabaseDiskStats(context: Context): Pair<Long, Long> {
            val appCtx = context.applicationContext
            val mainFile = appCtx.getDatabasePath(DATABASE_NAME)
            val walFile = File("${mainFile.path}-wal")
            val shmFile = File("${mainFile.path}-shm")
            val mainSize = if (mainFile.exists()) mainFile.length() else 0L
            val walSize = if (walFile.exists()) walFile.length() else 0L
            val shmSize = if (shmFile.exists()) shmFile.length() else 0L
            return (mainSize + walSize + shmSize) to walSize
        }

        /**
         * Performs real SQLite maintenance: re-applies hardware-adaptive PRAGMAs,
         * checkpoints WAL safely (PASSIVE), runs PRAGMA optimize + quick_check,
         * and returns live storage & integrity metrics.
         */
        suspend fun runMaintenanceOptimize(context: Context): DbMaintenanceReport = withContext(Dispatchers.IO) {
            val started = System.currentTimeMillis()
            val appCtx = context.applicationContext
            val dbInstance = getInstance(appCtx)
            val sqliteDb = dbInstance.openHelper.writableDatabase

            var integrityOk = true
            var journalMode = "WAL"

            runCatching {
                applyAdaptiveSqlitePragmas(sqliteDb, appCtx)
                ensurePerformanceIndexes(sqliteDb)

                sqliteDb.query("PRAGMA journal_mode").use { cursor ->
                    if (cursor.moveToFirst()) {
                        journalMode = cursor.getString(0)?.uppercase() ?: "WAL"
                    }
                }
                sqliteDb.query("PRAGMA wal_checkpoint(PASSIVE)").use { cursor ->
                    cursor.moveToFirst()
                }
                sqliteDb.execSQL("PRAGMA optimize")
                sqliteDb.query("PRAGMA quick_check").use { cursor ->
                    if (cursor.moveToFirst()) {
                        integrityOk = cursor.getString(0).equals("ok", ignoreCase = true)
                    }
                }
            }.onFailure {
                integrityOk = false
            }

            val dao = dbInstance.dao()
            val totalMessages = runCatching { dao.countAllMessagesOnce() }.getOrDefault(0)
            val totalTemplates = runCatching { dao.countAllTemplates() }.getOrDefault(0)
            val totalLocalContacts = runCatching { dao.countLocalContactsOnce() }.getOrDefault(0)
            val (totalSize, walSize) = getDatabaseDiskStats(appCtx)
            val durationMs = (System.currentTimeMillis() - started).coerceAtLeast(1L)

            DbMaintenanceReport(
                totalSizeBytes = totalSize,
                walSizeBytes = walSize,
                integrityOk = integrityOk,
                journalMode = journalMode,
                durationMs = durationMs,
                totalMessages = totalMessages,
                totalTemplates = totalTemplates,
                totalLocalContacts = totalLocalContacts
            )
        }
    }
}
