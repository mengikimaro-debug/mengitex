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
    version = 4,
    exportSchema = false
)
abstract class SiriSmsDatabase : RoomDatabase() {
    abstract fun dao(): SiriSmsDao

    companion object {
        const val DATABASE_NAME = "sirisms_encrypted_vault.db"

        @Volatile
        private var INSTANCE: SiriSmsDatabase? = null

        /**
         * Non-destructive migration helpers (v1..v4):
         * Preserves 100% of existing messages, templates, and contacts while reconciling
         * any legacy columns, the `system_sync_state` table, and covering Room indexes.
         */
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                migrateSchemaToLatest(db)
            }
        }

        val MIGRATION_2_3: Migration = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                migrateSchemaToLatest(db)
            }
        }

        val MIGRATION_1_3: Migration = object : Migration(1, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                migrateSchemaToLatest(db)
            }
        }

        val MIGRATION_3_4: Migration = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                migrateSchemaToLatest(db)
            }
        }

        val MIGRATION_2_4: Migration = object : Migration(2, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                migrateSchemaToLatest(db)
            }
        }

        val MIGRATION_1_4: Migration = object : Migration(1, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                migrateSchemaToLatest(db)
            }
        }

        private fun migrateSchemaToLatest(db: SupportSQLiteDatabase) {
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

            ensureTableColumns(
                db = db,
                tableName = "sms_messages",
                requiredColumns = listOf(
                    "contactName" to "TEXT NOT NULL DEFAULT ''",
                    "phoneNumber" to "TEXT NOT NULL DEFAULT ''",
                    "encryptedBody" to "TEXT NOT NULL DEFAULT ''",
                    "direction" to "TEXT NOT NULL DEFAULT 'OUTGOING'",
                    "status" to "TEXT NOT NULL DEFAULT 'SENDING'",
                    "statusNote" to "TEXT NOT NULL DEFAULT ''",
                    "timestamp" to "INTEGER NOT NULL DEFAULT 0",
                    "scheduledFor" to "INTEGER",
                    "simSlotLabel" to "TEXT NOT NULL DEFAULT 'SIM Chaguo-msingi'",
                    "simSubId" to "INTEGER NOT NULL DEFAULT -1",
                    "partCount" to "INTEGER NOT NULL DEFAULT 1",
                    "isUnknownSender" to "INTEGER NOT NULL DEFAULT 0",
                    "isSilentIntercepted" to "INTEGER NOT NULL DEFAULT 0",
                    "isSecretBurnAfterRead" to "INTEGER NOT NULL DEFAULT 0",
                    "isRead" to "INTEGER NOT NULL DEFAULT 1",
                    "isDeleted" to "INTEGER NOT NULL DEFAULT 0",
                    "deletedAt" to "INTEGER"
                )
            )

            ensureTableColumns(
                db = db,
                tableName = "message_templates",
                requiredColumns = listOf(
                    "title" to "TEXT NOT NULL DEFAULT ''",
                    "category" to "TEXT NOT NULL DEFAULT ''",
                    "encryptedBody" to "TEXT NOT NULL DEFAULT ''",
                    "usageCount" to "INTEGER NOT NULL DEFAULT 0",
                    "updatedAt" to "INTEGER NOT NULL DEFAULT 0",
                    "isDeleted" to "INTEGER NOT NULL DEFAULT 0",
                    "deletedAt" to "INTEGER"
                )
            )

            ensureTableColumns(
                db = db,
                tableName = "saved_contacts",
                requiredColumns = listOf(
                    "name" to "TEXT NOT NULL DEFAULT ''",
                    "phoneNumber" to "TEXT NOT NULL DEFAULT ''",
                    "isFavorite" to "INTEGER NOT NULL DEFAULT 0",
                    "createdAt" to "INTEGER NOT NULL DEFAULT 0"
                )
            )

            // Recreate indexes so names, columns, and ASC/DESC orders match Room's @Entity metadata
            db.execSQL("DROP INDEX IF EXISTS `idx_sms_active_timestamp`")
            db.execSQL("DROP INDEX IF EXISTS `idx_sms_thread_latest`")
            db.execSQL("DROP INDEX IF EXISTS `idx_sms_phone`")
            db.execSQL("DROP INDEX IF EXISTS `idx_sms_contact_name`")
            db.execSQL("DROP INDEX IF EXISTS `idx_sms_deleted`")
            db.execSQL("DROP INDEX IF EXISTS `idx_contacts_phone`")
            db.execSQL("DROP INDEX IF EXISTS `idx_templates_active`")
            ensurePerformanceIndexes(db)
        }

        private fun ensureTableColumns(
            db: SupportSQLiteDatabase,
            tableName: String,
            requiredColumns: List<Pair<String, String>>
        ) {
            val existingColumns = HashSet<String>()
            db.query("PRAGMA table_info(`$tableName`)").use { cursor ->
                val nameIndex = cursor.getColumnIndex("name")
                while (cursor.moveToNext()) {
                    if (nameIndex >= 0) {
                        existingColumns.add(cursor.getString(nameIndex))
                    }
                }
            }
            if (existingColumns.isEmpty()) return
            for ((columnName, columnDef) in requiredColumns) {
                if (columnName !in existingColumns) {
                    db.execSQL("ALTER TABLE `$tableName` ADD COLUMN `$columnName` $columnDef")
                }
            }
        }

        private fun ensurePerformanceIndexes(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `idx_sms_active_timestamp` ON `sms_messages` (`isDeleted` ASC, `status` ASC, `timestamp` DESC)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `idx_sms_thread_latest` ON `sms_messages` (`isDeleted` ASC, `status` ASC, `phoneNumber` ASC, `timestamp` DESC)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `idx_sms_phone` ON `sms_messages` (`phoneNumber`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `idx_sms_contact_name` ON `sms_messages` (`contactName`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `idx_sms_deleted` ON `sms_messages` (`isDeleted` ASC, `deletedAt` DESC)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `idx_contacts_phone` ON `saved_contacts` (`phoneNumber`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `idx_templates_active` ON `message_templates` (`isDeleted` ASC, `usageCount` DESC, `updatedAt` DESC)"
            )
        }

        private fun execPragmaSafe(db: SupportSQLiteDatabase, pragmaSql: String) {
            runCatching {
                db.query(pragmaSql).use { cursor ->
                    cursor.moveToFirst()
                }
            }
        }

        private fun applyAdaptiveSqlitePragmas(db: SupportSQLiteDatabase, appCtx: Context) {
            val profile = DevicePerformanceEngine.profile(appCtx)
            // High-throughput durable SQLite WAL tuning:
            // - PRAGMA synchronous = NORMAL in WAL mode is crash-safe and eliminates per-commit fsync stalls (5-10x faster)
            // - Adaptive wal_autocheckpoint + cache/mmap scale cleanly to device RAM
            execPragmaSafe(db, "PRAGMA busy_timeout = ${profile.sqliteBusyTimeoutMs}")
            execPragmaSafe(db, "PRAGMA synchronous = NORMAL")
            execPragmaSafe(db, "PRAGMA temp_store = MEMORY")
            execPragmaSafe(db, "PRAGMA cache_size = ${profile.sqliteCacheSizeKb}")
            execPragmaSafe(db, "PRAGMA mmap_size = ${profile.sqliteMmapBytes}")
            execPragmaSafe(db, "PRAGMA wal_autocheckpoint = ${profile.walAutoCheckpointPages.coerceIn(400, 4000)}")
            execPragmaSafe(db, "PRAGMA foreign_keys = ON")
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
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_1_3,
                        MIGRATION_3_4,
                        MIGRATION_2_4,
                        MIGRATION_1_4
                    )
                    .addCallback(object : Callback() {
                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            runCatching {
                                applyAdaptiveSqlitePragmas(db, appCtx)
                            }
                        }
                    })
                    .build()
                    .also { INSTANCE = it }
            }
        }

        /**
         * Safely checkpoints pending WAL frames into the main SQLite database file without
         * blocking readers, ensuring all recently sent/received SMS are flushed durably on disk.
         */
        fun checkpointWalSafely(context: Context) {
            val db = INSTANCE ?: return
            runCatching {
                val sqlDb = db.openHelper.writableDatabase
                execPragmaSafe(sqlDb, "PRAGMA wal_checkpoint(PASSIVE)")
            }
        }

        /**
         * Flushes 100% of pending WAL frames durably into the main SQLite database file
         * after bulk XML/backup imports so records survive immediate process kills or restarts.
         */
        fun checkpointWalTruncateSafely(context: Context) {
            val db = INSTANCE ?: return
            runCatching {
                val sqlDb = db.openHelper.writableDatabase
                sqlDb.query("PRAGMA wal_checkpoint(TRUNCATE)").use { cursor ->
                    cursor.moveToFirst()
                }
            }.onFailure {
                checkpointWalSafely(context)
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
                val (_, preWalSize) = getDatabaseDiskStats(appCtx)
                val checkpointMode = if (preWalSize >= 4L * 1024L * 1024L) "TRUNCATE" else "PASSIVE"
                sqliteDb.query("PRAGMA wal_checkpoint($checkpointMode)").use { cursor ->
                    cursor.moveToFirst()
                }
                execPragmaSafe(sqliteDb, "PRAGMA analysis_limit = 400")
                execPragmaSafe(sqliteDb, "PRAGMA optimize")
                execPragmaSafe(sqliteDb, "PRAGMA incremental_vacuum(64)")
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
