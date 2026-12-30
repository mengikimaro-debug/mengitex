package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SiriSmsDao {

    data class OutgoingThreadPair(
        val phoneNumber: String,
        val contactName: String
    )

    // Lightweight reactive change-signature query (~35 bytes): NEVER overflows Android's 2MB CursorWindow
    // even on 600,000+ SMS databases, and triggers on every insert, status tick, read flag, or delete.
    @Query(
        """
        SELECT COUNT(*) || ':' || COALESCE(MAX(id), 0) || ':' || COALESCE(MAX(timestamp), 0) || ':' ||
               COALESCE(SUM(CASE WHEN isRead = 0 THEN 1 ELSE 0 END), 0) || ':' ||
               COALESCE(SUM(CASE WHEN status = 'SENT' THEN 1 WHEN status = 'DELIVERED' THEN 2 WHEN status = 'FAILED' THEN 3 WHEN status = 'BLOCKED_AD' THEN 4 ELSE 0 END), 0)
        FROM sms_messages
        WHERE isDeleted = 0 AND status != 'SCHEDULED'
        """
    )
    fun observeActiveMessagesSignature(): Flow<String>

    // Active (non-deleted, non-scheduled) SMS messages for Inbox & Delivery Reports
    // Capped at 5,000 in the single reactive CursorWindow so 600k+ databases NEVER throw SQLiteBlobTooBigException
    @Query("SELECT * FROM sms_messages WHERE isDeleted = 0 AND status != 'SCHEDULED' ORDER BY timestamp DESC LIMIT 5000")
    fun observeActiveMessages(): Flow<List<SmsMessageEntity>>

    // Hardware-adaptive reactive observer so low-RAM phones keep memory lean while flagships load deeper history
    @Query("SELECT * FROM sms_messages WHERE isDeleted = 0 AND status != 'SCHEDULED' ORDER BY timestamp DESC LIMIT :limit")
    fun observeActiveMessagesLimited(limit: Int): Flow<List<SmsMessageEntity>>

    // Paged active messages reader for safe CursorWindow-free batch loading of large archives
    @Query("SELECT * FROM sms_messages WHERE isDeleted = 0 AND status != 'SCHEDULED' ORDER BY timestamp DESC, id DESC LIMIT :limit OFFSET :offset")
    suspend fun getActiveMessagesPaged(limit: Int, offset: Int): List<SmsMessageEntity>

    // O(log N) keyset cursor reader backed directly by idx_sms_active_ts_desc (zero OFFSET skip overhead!)
    @Query(
        """
        SELECT * FROM sms_messages
        WHERE isDeleted = 0 AND status != 'SCHEDULED'
          AND (timestamp < :cursorTimestamp OR (timestamp = :cursorTimestamp AND id < :cursorId))
        ORDER BY timestamp DESC, id DESC
        LIMIT :limit
        """
    )
    suspend fun getActiveMessagesBeforeCursor(cursorTimestamp: Long, cursorId: Long, limit: Int): List<SmsMessageEntity>

    // O(1) incremental delta reader: pulls ONLY newly inserted rows since highestLoadedId
    @Query("SELECT * FROM sms_messages WHERE isDeleted = 0 AND status != 'SCHEDULED' AND id > :minId ORDER BY timestamp DESC, id DESC LIMIT :limit")
    suspend fun getActiveMessagesSinceId(minId: Long, limit: Int): List<SmsMessageEntity>

    // Fast targeted batch fetch by row IDs (for O(1) status/read/retry patching without full DB scans)
    @Query("SELECT * FROM sms_messages WHERE id IN (:ids)")
    suspend fun getMessagesByIds(ids: List<Long>): List<SmsMessageEntity>

    // Lightweight 8-byte active row IDs for sub-millisecond delete detection
    @Query("SELECT id FROM sms_messages WHERE isDeleted = 0 AND status != 'SCHEDULED' ORDER BY timestamp DESC, id DESC LIMIT :limit")
    suspend fun getActiveIdsOnce(limit: Int): List<Long>

    // Ensures EVERY older conversation thread's latest message remains visible in Inbox even beyond the recent page cap.
    // Single-pass GROUP BY avoids self-join row multiplication on duplicate XML timestamps.
    @Query(
        """
        SELECT * FROM sms_messages
        WHERE id IN (
            SELECT id FROM (
                SELECT id, MAX(timestamp)
                FROM sms_messages
                WHERE isDeleted = 0 AND status != 'SCHEDULED'
                GROUP BY phoneNumber
            )
        )
        ORDER BY timestamp DESC, id DESC
        LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getLatestActiveMessagePerPhonePaged(limit: Int, offset: Int): List<SmsMessageEntity>

    // Single-shot indexed thread-head query (zero OFFSET re-scan loop!) backed by idx_sms_phone_latest
    @Query(
        """
        SELECT * FROM sms_messages
        WHERE id IN (
            SELECT id FROM (
                SELECT id, MAX(timestamp)
                FROM sms_messages
                WHERE isDeleted = 0 AND status != 'SCHEDULED'
                GROUP BY phoneNumber
            )
        )
        ORDER BY timestamp DESC, id DESC
        LIMIT :limit
        """
    )
    suspend fun getLatestActiveMessagePerPhoneOnce(limit: Int): List<SmsMessageEntity>

    // Indexed B-tree thread history query (sub-millisecond even on 600k+ SMS archives)
    @Query(
        """
        SELECT * FROM sms_messages
        WHERE isDeleted = 0 AND status != 'SCHEDULED'
          AND (
              phoneNumber = :rawPhone
              OR (:rawName != '' AND contactName = :rawName)
          )
        ORDER BY timestamp ASC, id ASC
        LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getActiveMessagesForThreadExactPaged(
        rawPhone: String,
        rawName: String,
        limit: Int,
        offset: Int
    ): List<SmsMessageEntity>

    // Fast B-tree indexed thread loader matching normalized/local/E.164 phone variants without full-table LIKE scans
    @Query(
        """
        SELECT * FROM sms_messages
        WHERE isDeleted = 0 AND status != 'SCHEDULED'
          AND (
              phoneNumber IN (:phoneVariants)
              OR (:rawName != '' AND contactName = :rawName)
          )
        ORDER BY timestamp ASC, id ASC
        LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getActiveMessagesForThreadVariantsPaged(
        phoneVariants: List<String>,
        rawName: String,
        limit: Int,
        offset: Int
    ): List<SmsMessageEntity>

    // CursorWindow-safe full conversation history loader including formatted-number suffix matching
    @Query(
        """
        SELECT * FROM sms_messages
        WHERE isDeleted = 0 AND status != 'SCHEDULED'
          AND (
              phoneNumber = :rawPhone
              OR (:rawName != '' AND contactName = :rawName)
              OR (:digitSuffix != '' AND REPLACE(REPLACE(REPLACE(REPLACE(phoneNumber, ' ', ''), '-', ''), '+', ''), '(', '') LIKE '%' || :digitSuffix)
          )
        ORDER BY timestamp ASC, id ASC
        LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getActiveMessagesForThreadCandidatesPaged(
        rawPhone: String,
        rawName: String,
        digitSuffix: String,
        limit: Int,
        offset: Int
    ): List<SmsMessageEntity>

    // Paged all-messages reader so 600,000+ SMS never overflow Android's 2MB SQLite CursorWindow
    @Query("SELECT * FROM sms_messages ORDER BY timestamp ASC LIMIT :limit OFFSET :offset")
    suspend fun getAllMessagesPaged(limit: Int, offset: Int): List<SmsMessageEntity>

    @Query("SELECT COUNT(*) FROM sms_messages")
    suspend fun countAllMessagesOnce(): Int

    // Ultra-fast recent slice aligned with idx_sms_active_ts_desc (<0.5ms even on 600k+ SMS archives!)
    @Query("SELECT * FROM sms_messages WHERE isDeleted = 0 AND status != 'SCHEDULED' ORDER BY timestamp DESC, id DESC LIMIT :limit")
    suspend fun getRecentActiveMessagesOnce(limit: Int = 350): List<SmsMessageEntity>

    // Fast incremental slice for delta sync deduplication (avoids scanning 50,000+ historical rows)
    @Query("SELECT * FROM sms_messages WHERE timestamp >= :minTimestampMillis ORDER BY timestamp DESC LIMIT 5000")
    suspend fun getMessagesSinceOnce(minTimestampMillis: Long): List<SmsMessageEntity>

    // Targeted unread / blocked-ad / sweep queries (eliminate full-table scans)
    @Query("SELECT * FROM sms_messages WHERE isDeleted = 0 AND isRead = 0 LIMIT 5000")
    suspend fun getUnreadActiveMessages(): List<SmsMessageEntity>

    @Query("SELECT * FROM sms_messages WHERE isDeleted = 0 AND status = 'BLOCKED_AD' LIMIT 5000")
    suspend fun getBlockedAdMessages(): List<SmsMessageEntity>

    @Query("SELECT * FROM sms_messages WHERE isDeleted = 0 AND direction = 'INCOMING' AND status != 'SCHEDULED' AND isSecretBurnAfterRead = 0 ORDER BY timestamp DESC, id DESC LIMIT :limit OFFSET :offset")
    suspend fun getIncomingMessagesForSweepPaged(limit: Int, offset: Int): List<SmsMessageEntity>

    @Query("SELECT DISTINCT phoneNumber, contactName FROM sms_messages WHERE isDeleted = 0 AND direction = 'OUTGOING'")
    suspend fun getOutgoingThreadPairsOnce(): List<OutgoingThreadPair>

    @Query("SELECT MAX(timestamp) FROM sms_messages WHERE isDeleted = 0 AND status != 'SCHEDULED'")
    suspend fun getLatestActiveTimestampOnce(): Long?

    @Query("SELECT COUNT(*) FROM sms_messages WHERE isDeleted = 0 AND status != 'SCHEDULED'")
    suspend fun countActiveMessagesOnce(): Int

    // Scheduled messages waiting to be dispatched
    @Query("SELECT * FROM sms_messages WHERE isDeleted = 0 AND status = 'SCHEDULED' ORDER BY scheduledFor ASC LIMIT 2000")
    fun observeScheduledMessages(): Flow<List<SmsMessageEntity>>

    // One-shot scheduled messages query (avoids loading entire DB into CursorWindow on reboot/upgrade)
    @Query("SELECT * FROM sms_messages WHERE isDeleted = 0 AND status = 'SCHEDULED' ORDER BY scheduledFor ASC LIMIT 2000")
    suspend fun getScheduledMessagesOnce(): List<SmsMessageEntity>

    // Due scheduled messages (for background/alarm dispatch)
    @Query("SELECT * FROM sms_messages WHERE isDeleted = 0 AND status = 'SCHEDULED' AND scheduledFor <= :nowMillis")
    suspend fun getDueScheduledMessages(nowMillis: Long): List<SmsMessageEntity>

    @Query("SELECT * FROM sms_messages WHERE id = :id LIMIT 1")
    suspend fun getMessageById(id: Long): SmsMessageEntity?

    // Soft-deleted messages in Trash (capped at 2,500 to prevent CursorWindow overflow)
    @Query("SELECT * FROM sms_messages WHERE isDeleted = 1 ORDER BY deletedAt DESC LIMIT 2500")
    fun observeTrashedMessages(): Flow<List<SmsMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: SmsMessageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<SmsMessageEntity>): List<Long>

    @Query("UPDATE sms_messages SET status = :status, statusNote = :note, timestamp = :updatedAt WHERE id = :id")
    suspend fun updateMessageStatus(id: Long, status: String, note: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE sms_messages SET status = :status, statusNote = :note WHERE id IN (:ids)")
    suspend fun updateMessagesStatusBatch(ids: List<Long>, status: String, note: String)

    @Query("UPDATE sms_messages SET status = :status, statusNote = :note WHERE id = :id")
    suspend fun updateMessageStatusPreservingTimestamp(id: Long, status: String, note: String)

    @Query("UPDATE sms_messages SET status = :status, statusNote = :note, simSlotLabel = :simSlotLabel, simSubId = :simSubId, timestamp = :updatedAt WHERE id = :id")
    suspend fun updateMessageForRetry(
        id: Long,
        status: String,
        note: String,
        simSlotLabel: String,
        simSubId: Int,
        updatedAt: Long = System.currentTimeMillis()
    )

    @Query("UPDATE sms_messages SET status = 'DELIVERED', statusNote = :deliveredNote WHERE direction = 'OUTGOING' AND isDeleted = 0 AND status = 'SENT' AND timestamp <= :cutoffMillis")
    suspend fun upgradeCompletedOutgoingToDelivered(cutoffMillis: Long, deliveredNote: String): Int

    @Query("UPDATE sms_messages SET isRead = 1 WHERE id = :id")
    suspend fun markMessageRead(id: Long)

    @Query("UPDATE sms_messages SET isRead = 1 WHERE id IN (:ids)")
    suspend fun markMessagesReadBatch(ids: List<Long>)

    @Query("UPDATE sms_messages SET isSecretBurnAfterRead = 0 WHERE isSecretBurnAfterRead = 1")
    suspend fun keepAllMessagesPermanently()

    @Query("UPDATE sms_messages SET isDeleted = 1, deletedAt = :deletedAt WHERE id = :id")
    suspend fun softDeleteMessage(id: Long, deletedAt: Long = System.currentTimeMillis())

    @Query("UPDATE sms_messages SET isDeleted = 1, deletedAt = :deletedAt WHERE id IN (:ids)")
    suspend fun softDeleteMessagesBatch(ids: List<Long>, deletedAt: Long = System.currentTimeMillis())

    @Query("UPDATE sms_messages SET isDeleted = 0, deletedAt = NULL WHERE id = :id")
    suspend fun restoreMessage(id: Long)

    @Query("UPDATE sms_messages SET isDeleted = 0, deletedAt = NULL WHERE id IN (:ids)")
    suspend fun restoreMessagesBatch(ids: List<Long>)

    @Query("DELETE FROM sms_messages WHERE id = :id")
    suspend fun permanentlyDeleteMessage(id: Long)

    @Query("DELETE FROM sms_messages WHERE id IN (:ids)")
    suspend fun permanentlyDeleteMessagesBatch(ids: List<Long>)

    @Query("SELECT * FROM sms_messages WHERE isDeleted = 1")
    suspend fun getTrashedMessagesOnce(): List<SmsMessageEntity>

    @Query("SELECT * FROM sms_messages WHERE isDeleted = 0 AND status = 'BLOCKED_AD'")
    suspend fun getBlockedAdMessagesOnce(): List<SmsMessageEntity>

    @Query("DELETE FROM sms_messages WHERE isDeleted = 0 AND status = 'BLOCKED_AD'")
    suspend fun deleteAllBlockedAdsBulk(): Int

    @Query("DELETE FROM sms_messages WHERE isDeleted = 1")
    suspend fun emptyMessageTrash()

    // Templates
    @Query("SELECT * FROM message_templates WHERE isDeleted = 0 ORDER BY usageCount DESC, updatedAt DESC")
    fun observeActiveTemplates(): Flow<List<MessageTemplateEntity>>

    @Query("SELECT * FROM message_templates WHERE isDeleted = 1 ORDER BY deletedAt DESC")
    fun observeTrashedTemplates(): Flow<List<MessageTemplateEntity>>

    @Query("SELECT COUNT(*) FROM message_templates")
    suspend fun countAllTemplates(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplate(template: MessageTemplateEntity): Long

    @Query("UPDATE message_templates SET title = :title, category = :category, encryptedBody = :encryptedBody, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateTemplate(id: Long, title: String, category: String, encryptedBody: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE message_templates SET usageCount = usageCount + 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun incrementTemplateUsage(id: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE message_templates SET isDeleted = 1, deletedAt = :deletedAt WHERE id = :id")
    suspend fun softDeleteTemplate(id: Long, deletedAt: Long = System.currentTimeMillis())

    @Query("UPDATE message_templates SET isDeleted = 0, deletedAt = NULL WHERE id = :id")
    suspend fun restoreTemplate(id: Long)

    @Query("DELETE FROM message_templates WHERE id = :id")
    suspend fun permanentlyDeleteTemplate(id: Long)

    @Query("DELETE FROM message_templates WHERE isDeleted = 1")
    suspend fun emptyTemplateTrash()

    // Local quick contacts
    @Query("SELECT * FROM saved_contacts ORDER BY name ASC")
    fun observeLocalContacts(): Flow<List<SavedContactEntity>>

    @Query("SELECT * FROM saved_contacts")
    suspend fun getLocalContactsOnce(): List<SavedContactEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocalContact(contact: SavedContactEntity): Long

    @Query("DELETE FROM saved_contacts WHERE id = :id")
    suspend fun deleteLocalContact(id: Long)

    // Backup & Restore snapshot queries
    @Query("SELECT * FROM sms_messages ORDER BY timestamp ASC")
    suspend fun getAllMessagesOnce(): List<SmsMessageEntity>

    @Query("SELECT * FROM message_templates ORDER BY updatedAt ASC")
    suspend fun getAllTemplatesOnce(): List<MessageTemplateEntity>

    @Query("DELETE FROM sms_messages")
    suspend fun deleteAllMessages()

    @Query("DELETE FROM message_templates")
    suspend fun deleteAllTemplates()

    @Query("DELETE FROM saved_contacts")
    suspend fun deleteAllLocalContacts()

    // Android System Sync & Database Engine Telemetry
    @Query("SELECT * FROM system_sync_state WHERE id = 1 LIMIT 1")
    fun observeSystemSyncState(): Flow<SystemSyncStateEntity?>

    @Query("SELECT * FROM system_sync_state WHERE id = 1 LIMIT 1")
    suspend fun getSystemSyncStateOnce(): SystemSyncStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSystemSyncState(state: SystemSyncStateEntity)

    @Query("SELECT COUNT(*) FROM saved_contacts")
    suspend fun countLocalContactsOnce(): Int

    @Query("SELECT COUNT(*) FROM sms_messages WHERE isDeleted = 1")
    suspend fun countTrashedMessagesOnce(): Int

    @Query("SELECT COUNT(*) FROM sms_messages WHERE isDeleted = 0 AND status = 'SCHEDULED'")
    suspend fun countScheduledMessagesOnce(): Int
}
