package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.SiriSmsDatabase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SiriSmsDatabaseMigrationTest {

    private fun createLegacyV1Database(
        context: Context,
        dbName: String,
        withLegacyIndexes: Boolean,
        omitRecentSmsColumns: Boolean = false
    ) {
        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()
        if (dbFile.exists()) dbFile.delete()

        SQLiteDatabase.openOrCreateDatabase(dbFile, null).use { db ->
            if (omitRecentSmsColumns) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `sms_messages` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `contactName` TEXT NOT NULL,
                        `phoneNumber` TEXT NOT NULL,
                        `encryptedBody` TEXT NOT NULL,
                        `direction` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `statusNote` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `sms_messages` (`id`, `contactName`, `phoneNumber`, `encryptedBody`, `direction`, `status`, `statusNote`, `timestamp`)
                    VALUES (1, 'Amina', '+255712345678', 'ENC_BODY', 'INCOMING', 'RECEIVED', '', 1700000000000)
                    """.trimIndent()
                )
            } else {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `sms_messages` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `contactName` TEXT NOT NULL,
                        `phoneNumber` TEXT NOT NULL,
                        `encryptedBody` TEXT NOT NULL,
                        `direction` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `statusNote` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL,
                        `scheduledFor` INTEGER,
                        `simSlotLabel` TEXT NOT NULL,
                        `simSubId` INTEGER NOT NULL,
                        `partCount` INTEGER NOT NULL,
                        `isUnknownSender` INTEGER NOT NULL,
                        `isSilentIntercepted` INTEGER NOT NULL,
                        `isSecretBurnAfterRead` INTEGER NOT NULL,
                        `isRead` INTEGER NOT NULL,
                        `isDeleted` INTEGER NOT NULL,
                        `deletedAt` INTEGER
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `sms_messages` (
                        `id`, `contactName`, `phoneNumber`, `encryptedBody`, `direction`, `status`,
                        `statusNote`, `timestamp`, `scheduledFor`, `simSlotLabel`, `simSubId`,
                        `partCount`, `isUnknownSender`, `isSilentIntercepted`, `isSecretBurnAfterRead`,
                        `isRead`, `isDeleted`, `deletedAt`
                    ) VALUES (
                        1, 'Amina', '+255712345678', 'ENC_BODY', 'INCOMING', 'RECEIVED',
                        '', 1700000000000, NULL, 'SIM 1', 1,
                        1, 0, 0, 0,
                        1, 0, NULL
                    )
                    """.trimIndent()
                )
            }

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `message_templates` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `title` TEXT NOT NULL,
                    `category` TEXT NOT NULL,
                    `encryptedBody` TEXT NOT NULL,
                    `usageCount` INTEGER NOT NULL,
                    `updatedAt` INTEGER NOT NULL,
                    `isDeleted` INTEGER NOT NULL,
                    `deletedAt` INTEGER
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `saved_contacts` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `name` TEXT NOT NULL,
                    `phoneNumber` TEXT NOT NULL,
                    `isFavorite` INTEGER NOT NULL,
                    `createdAt` INTEGER NOT NULL
                )
                """.trimIndent()
            )

            if (withLegacyIndexes && !omitRecentSmsColumns) {
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_sms_active_timestamp ON sms_messages(isDeleted, status, timestamp DESC)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_sms_phone ON sms_messages(phoneNumber)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_sms_deleted ON sms_messages(isDeleted, deletedAt DESC)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_contacts_phone ON saved_contacts(phoneNumber)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_templates_active ON message_templates(isDeleted, usageCount DESC, updatedAt DESC)")
            }

            db.version = 1
        }
    }

    private fun createLegacyV2Database(
        context: Context,
        dbName: String,
        withLegacyIndexes: Boolean
    ) {
        createLegacyV1Database(context, dbName, withLegacyIndexes = withLegacyIndexes)
        val dbFile = context.getDatabasePath(dbName)
        SQLiteDatabase.openOrCreateDatabase(dbFile, null).use { db ->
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
            db.version = 2
        }
    }

    private fun openMigratedRoomDb(context: Context, dbName: String): SiriSmsDatabase {
        return Room.databaseBuilder(context, SiriSmsDatabase::class.java, dbName)
            .allowMainThreadQueries()
            .addMigrations(
                SiriSmsDatabase.MIGRATION_1_2,
                SiriSmsDatabase.MIGRATION_2_3,
                SiriSmsDatabase.MIGRATION_1_3,
                SiriSmsDatabase.MIGRATION_3_4,
                SiriSmsDatabase.MIGRATION_2_4,
                SiriSmsDatabase.MIGRATION_1_4,
                SiriSmsDatabase.MIGRATION_4_5,
                SiriSmsDatabase.MIGRATION_3_5,
                SiriSmsDatabase.MIGRATION_2_5,
                SiriSmsDatabase.MIGRATION_1_5,
                SiriSmsDatabase.MIGRATION_5_6,
                SiriSmsDatabase.MIGRATION_4_6,
                SiriSmsDatabase.MIGRATION_3_6,
                SiriSmsDatabase.MIGRATION_2_6,
                SiriSmsDatabase.MIGRATION_1_6
            )
            .build()
    }

    @Test
    fun `migrates v1 database with legacy indexes to v3 without throwing`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_mig_v1_with_indexes.db"
        createLegacyV1Database(context, dbName, withLegacyIndexes = true)

        val db = openMigratedRoomDb(context, dbName)
        try {
            val messages = db.dao().getAllMessagesOnce()
            assertEquals(1, messages.size)
            assertEquals("Amina", messages.first().contactName)
        } finally {
            db.close()
        }
    }

    @Test
    fun `migrates v1 database without indexes and with older columns to v3`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_mig_v1_old_cols.db"
        createLegacyV1Database(context, dbName, withLegacyIndexes = false, omitRecentSmsColumns = true)

        val db = openMigratedRoomDb(context, dbName)
        try {
            val messages = db.dao().getAllMessagesOnce()
            assertEquals(1, messages.size)
            assertEquals("+255712345678", messages.first().phoneNumber)
        } finally {
            db.close()
        }
    }

    @Test
    fun `migrates v2 databases with and without indexes to v3`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        listOf(false, true).forEach { withIndexes ->
            val dbName = "test_mig_v2_${withIndexes}.db"
            createLegacyV2Database(context, dbName, withLegacyIndexes = withIndexes)
            val db = openMigratedRoomDb(context, dbName)
            try {
                val messages = db.dao().getAllMessagesOnce()
                assertEquals(1, messages.size)
                assertEquals("Amina", messages.first().contactName)
            } finally {
                db.close()
            }
        }
    }

    @Test
    fun `getInstance initializes and passes maintenance integrity check`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val report = SiriSmsDatabase.runMaintenanceOptimize(context)
        assertTrue(report.integrityOk)
    }
}
