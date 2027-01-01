package com.example

import com.example.security.AppThemeMode
import com.example.security.SecuritySettings
import com.example.service.GithubUpdateChecker
import com.example.service.MengiTexNotificationManager
import com.example.ui.theme.LightBg
import com.example.ui.theme.LightConvRowBg
import com.example.ui.theme.LightSurface
import com.example.ui.theme.LightSurfaceLow
import com.example.ui.theme.MatteDarkSelectedRow
import com.example.ui.theme.MatteDarkSurface
import com.example.ui.theme.MatteDarkUnreadRow
import com.example.ui.theme.MatteLightSelectedRow
import com.example.ui.theme.MatteLightUnreadRow
import com.example.ui.theme.ObsidianBg
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun versionComparisonAndRepoNormalizationWork() {
        assertEquals("37.0.0", BuildConfig.VERSION_NAME)
        assertTrue(BuildConfig.VERSION_CODE >= 37_000_000)
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("36.0.0", "v37.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("37.0.0", "v36.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("35.0.0", "v36.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("36.0.0", "v35.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("33.0.0", "v34.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("34.0.0", "v33.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("32.0.0", "v33.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("33.0.0", "v32.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("31.0.0", "v32.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("32.0.0", "v31.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("30.0.0", "v31.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("31.0.0", "v30.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("29.0.0", "v30.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("30.0.0", "v29.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("28.0.0", "v29.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("29.0.0", "v28.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("27.0.0", "v28.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("28.0.0", "v27.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("26.0.0", "v27.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("27.0.0", "v26.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("25.0.0", "v26.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("26.0.0", "v25.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("24.0.0", "v25.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("25.0.0", "v24.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("23.0.0", "v24.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("24.0.0", "v23.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("22.0.0", "v23.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("23.0.0", "v22.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("21.0.0", "v22.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("22.0.0", "v21.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("20.0.0", "v21.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("21.0.0", "v20.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("19.0.0", "v20.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("20.0.0", "v19.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("18.0.0", "v19.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("19.0.0", "v18.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("17.0.0", "v18.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("18.0.0", "v17.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("16.0.0", "v17.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("17.0.0", "v16.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("15.0.0", "v16.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("16.0.0", "v15.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("14.0.0", "v15.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("15.0.0", "v14.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("13.0.0", "v14.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("14.0.0", "v13.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("12.0.0", "v13.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("13.0.0", "v12.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("10.0.0", "v11.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("11.0.0", "v10.0.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("9.0.0", "v10.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("10.0.0", "v9.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("10.0.0", "v10.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("10.0.0", "v10.0.0+abc1234"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("10.0.0-beta.1", "v10.0.0-beta.2"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("10.0.0-beta.2", "v10.0.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("10.0.0", "v10.0.0-beta.2"))
        assertTrue(GithubUpdateChecker.compareVersions("v12.1.0", "v12.0.9") > 0)
        assertEquals(0, GithubUpdateChecker.compareVersions("12.0.0", "v12.0"))
        assertEquals(
            "v12.0.0",
            GithubUpdateChecker.extractTagFromReleaseUrl("https://github.com/mengikimaro-debug/mengitex/releases/tag/v12.0.0")
        )
        assertEquals(
            "v12.0.0-beta.1",
            GithubUpdateChecker.extractTagFromReleaseUrl("https://github.com/mengikimaro-debug/mengitex/releases/tag/v12.0.0-beta.1?ref=ota")
        )
        assertNull(
            GithubUpdateChecker.extractTagFromReleaseUrl("https://github.com/mengikimaro-debug/mengitex/releases")
        )
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("3.0.0", "v3.1.0"))
        assertTrue(GithubUpdateChecker.isRemoteVersionNewer("3.1.0", "v3.2.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("3.2.0", "v3.2.0"))
        assertFalse(GithubUpdateChecker.isRemoteVersionNewer("3.2.0", "v3.1.0"))
        assertEquals(
            "mengikimaro-debug/mengitex",
            GithubUpdateChecker.normalizeRepoSlug("https://github.com/mengikimaro-debug/mengitex")
        )
        assertTrue(GithubUpdateChecker.isDirectApkUrl("https://github.com/a/b/releases/download/v3.2.0/MengiTex.apk"))
        assertFalse(GithubUpdateChecker.isDirectApkUrl("mengikimaro-debug/mengitex"))
    }

    @Test
    fun apkUpgradeVersionCodeAndSigningCompatibilityWork() {
        assertTrue(GithubUpdateChecker.isUpgradeVersionCompatible(installedVersionCode = 5L, candidateVersionCode = 6L))
        assertTrue(GithubUpdateChecker.isUpgradeVersionCompatible(installedVersionCode = 6L, candidateVersionCode = 6L))
        assertFalse(GithubUpdateChecker.isUpgradeVersionCompatible(installedVersionCode = 6L, candidateVersionCode = 5L))

        val unifiedCert = "C1FE4DDFB5CF133172F291754F9833B6F663FFF1808F154570EBA35A7A63B36B"
        val otherCert = "AA11BB22CC33DD44EE55FF667788990011223344556677889900AABBCCDDEEFF"
        assertEquals(true, GithubUpdateChecker.areSigningCertificatesCompatible(setOf(unifiedCert), setOf(unifiedCert)))
        assertEquals(false, GithubUpdateChecker.areSigningCertificatesCompatible(setOf(otherCert), setOf(unifiedCert)))
        assertNull(GithubUpdateChecker.areSigningCertificatesCompatible(emptySet(), setOf(unifiedCert)))
    }

    @Test
    fun notificationQuietHoursAndOtpExtractionWork() {
        val disabled = SecuritySettings(quietHoursEnabled = false)
        assertFalse(MengiTexNotificationManager.isCurrentlyInQuietHours(disabled))

        val alwaysQuiet = SecuritySettings(
            quietHoursEnabled = true,
            quietHoursStartHour = 0,
            quietHoursEndHour = 0
        )
        assertTrue(MengiTexNotificationManager.isCurrentlyInQuietHours(alwaysQuiet))

        assertEquals("482910", MengiTexNotificationManager.extractOtpCode("Your MengiTex verification code is 482910"))
        assertNull(MengiTexNotificationManager.extractOtpCode("Habari za asubuhi rafiki 2026"))
    }

    @Test
    fun lightThemeOffWhiteAndConversationListColorsAreDistinct() {
        assertEquals(Color(0xFF0A0A0B), ObsidianBg)
        assertTrue(ObsidianBg.luminance() < 0.01f)
        assertTrue(LightBg.luminance() >= 0.90f)
        assertTrue(com.example.ui.theme.LightTextPrimary.luminance() < 0.05f)
        assertTrue(com.example.ui.theme.LightTextSecondary.luminance() < 0.12f)

        val lightNormal = LightSurface
        val lightUnread = MatteLightUnreadRow
        val lightSelected = MatteLightSelectedRow
        assertNotEquals(LightBg, lightNormal)
        assertNotEquals(LightSurfaceLow, lightNormal)
        assertNotEquals(lightNormal, lightUnread)
        assertNotEquals(lightUnread, lightSelected)

        val darkNormal = MatteDarkSurface
        val darkUnread = MatteDarkUnreadRow
        val darkSelected = MatteDarkSelectedRow
        assertNotEquals(ObsidianBg, darkNormal)
        assertNotEquals(darkNormal, darkUnread)
        assertNotEquals(darkUnread, darkSelected)

        val defaultSettings = SecuritySettings()
        assertEquals(AppThemeMode.DARK, defaultSettings.themeMode)
        assertTrue(defaultSettings.resolveIsDarkTheme(systemIsDark = false))
        assertTrue(defaultSettings.resolveIsDarkTheme(systemIsDark = true))
        assertFalse(defaultSettings.copy(themeMode = AppThemeMode.LIGHT).resolveIsDarkTheme(systemIsDark = true))
        assertTrue(defaultSettings.copy(themeMode = AppThemeMode.SYSTEM).resolveIsDarkTheme(systemIsDark = true))
        assertFalse(defaultSettings.copy(themeMode = AppThemeMode.SYSTEM).resolveIsDarkTheme(systemIsDark = false))
    }

    @Test
    fun popReplyCanonicalThreadKeyAndIdentifierCleaningWork() {
        assertEquals("0712345678", com.example.service.ContactsLoader.cleanSenderIdentifier("tel:0712345678"))
        assertEquals("+255712345678", com.example.service.ContactsLoader.cleanSenderIdentifier("sms:+255712345678"))
        assertEquals("", com.example.service.ContactsLoader.cleanSenderIdentifier("Unknown"))

        val keyLocal = com.example.service.ContactsLoader.resolveCanonicalThreadKey("0712 345 678", "Juma")
        val keyIntl = com.example.service.ContactsLoader.resolveCanonicalThreadKey("+255712345678", "Juma")
        val keyTel = com.example.service.ContactsLoader.resolveCanonicalThreadKey("tel:+255712345678", "")
        assertEquals(keyLocal, keyIntl)
        assertEquals(keyIntl, keyTel)

        val alphaKey = com.example.service.ContactsLoader.resolveCanonicalThreadKey("M-PESA", "M-PESA")
        assertTrue(alphaKey.startsWith("alpha_"))
        assertEquals("SIM 1", com.example.service.SimCardManager.sanitizeSimText("T-Mobile", "SIM 1"))
    }

    @Test
    fun smsMetricsGsm7AndUnicodeDetectionWork() {
        val gsm = com.example.ui.screens.computeSmsMetrics("Habari rafiki\nTukutane kesho")
        assertTrue(gsm.isGsm7)
        assertTrue(gsm.encodingLabel.contains("GSM-7"))
        assertEquals(4, gsm.wordCount)
        assertEquals(2, gsm.lineCount)

        val unicode = com.example.ui.screens.computeSmsMetrics("Asante sana ❤️")
        assertFalse(unicode.isGsm7)
        assertTrue(unicode.encodingLabel.contains("UCS-2"))
        assertEquals(3, unicode.wordCount)
    }

    @Test
    fun highSpeedEngineClassificationAndCachingWorkAtSubMillisecondLatency() {
        // 1. System financial receipt detected purely from structural receipt hash + formatted amounts
        val mpesaDecision = com.example.security.SmsAdBlockerEngine.evaluate(
            senderAddress = "M-PESA",
            body = "AB12CD34EF Confirmed. You have received TZS 50,000 from JUMA. New balance is TZS 120,000.",
            isSavedContact = false
        )
        assertFalse(mpesaDecision.shouldBlock)
        assertTrue(mpesaDecision.isProtectedTransaction)

        // 2. Unfamiliar utility/system message with unseen sender & foreign words still protected via structure
        val utilDecision = com.example.security.SmsAdBlockerEngine.evaluate(
            senderAddress = "GRID-SYS",
            body = "Ref: KQ88Z19M Token: 4812-9930-1120-8834 Date: 04/12/26 14:22",
            isSavedContact = false
        )
        assertFalse(utilDecision.shouldBlock)
        assertTrue(utilDecision.isProtectedTransaction)

        // 3. Concise verification OTP shape detected without relying on memorized keywords
        val otpDecision = com.example.security.SmsAdBlockerEngine.evaluate(
            senderAddress = "VERIFY",
            body = "739104 is your access code for login",
            isSavedContact = false
        )
        assertFalse(otpDecision.shouldBlock)
        assertTrue(otpDecision.isProtectedTransaction)

        // 4. Unseen commercial promo caught without hardcoded number prefixes or word dictionaries
        val promoShortcodeDecision = com.example.security.SmsAdBlockerEngine.evaluate(
            senderAddress = "4422",
            body = "Zorblax 50%!! Kliptorn NOW https://example.com/x *123*45#",
            isSavedContact = false
        )
        assertTrue(promoShortcodeDecision.shouldBlock)

        // 5. Even an unsaved standard 10-digit SIM-farm spammer sending CTA/URL/USSD/hype is caught
        val simFarmSpam = com.example.security.SmsAdBlockerEngine.evaluate(
            senderAddress = "+447700900123",
            body = "BLITZ SALE!! Get 70% BONUS NOW! Visit https://win.example/go or dial *150*99# 🔥",
            isSavedContact = false
        )
        assertTrue(simFarmSpam.shouldBlock)

        // 6. Real personal chat on any subscriber phone stays safely in Inbox (saved & unsaved)
        val friendDecision = com.example.security.SmsAdBlockerEngine.evaluate(
            senderAddress = "0712345678",
            body = "Tukutane saa 4 asubuhi",
            isSavedContact = true
        )
        assertFalse(friendDecision.shouldBlock)

        val unsavedPersonalDecision = com.example.security.SmsAdBlockerEngine.evaluate(
            senderAddress = "0712345678",
            body = "Habari! Uko nyumbani?",
            isSavedContact = false
        )
        assertFalse(unsavedPersonalDecision.shouldBlock)

        // 7. Commercial ads arriving on regular subscriber numbers or with promo codes/shortcodes/retail prices are caught automatically
        val regularSubscriberRetailAd = com.example.security.SmsAdBlockerEngine.evaluate(
            senderAddress = "+255755112233",
            body = "Viatu vipya bei 25,000/- piga 0712000111",
            isSavedContact = false
        )
        assertTrue(regularSubscriberRetailAd.shouldBlock)

        val promoCodeAd = com.example.security.SmsAdBlockerEngine.evaluate(
            senderAddress = "VODACOM",
            body = "Tumia PROMO25 upate punguzo la 30% leo https://duka.tz/ofa",
            isSavedContact = false
        )
        assertTrue(promoCodeAd.shouldBlock)

        val bundleShortcodeOfferAd = com.example.security.SmsAdBlockerEngine.evaluate(
            senderAddress = "0655112233",
            body = "Pata 2GB kwa siku 7 tuma neno BURE kwenda 15544",
            isSavedContact = false
        )
        assertTrue(bundleShortcodeOfferAd.shouldBlock)

        val calmUssdSubscriberAd = com.example.security.SmsAdBlockerEngine.evaluate(
            senderAddress = "0712998877",
            body = "Piga *149*01# kupata kifurushi",
            isSavedContact = false
        )
        assertTrue(calmUssdSubscriberAd.shouldBlock)

        // 8. Two-way reply memory protects a previously replied sender automatically
        val threadKey = com.example.service.ContactsLoader.resolveCanonicalThreadKey("ALERTBOT", "ALERTBOT")
        com.example.security.SmsAdBlockerEngine.recordThreadActivity(threadKey, isOutgoingReply = true)
        val repliedDecision = com.example.security.SmsAdBlockerEngine.evaluate(
            senderAddress = "ALERTBOT",
            body = "Asante kwa jibu lako!",
            isSavedContact = false
        )
        assertFalse(repliedDecision.shouldBlock)

        // 9. Warm JIT then verify 1,000 mixed evaluations + thread key lookups stay well under 1.0ms/op
        repeat(100) {
            com.example.security.SmsAdBlockerEngine.evaluate("4422", "Zorblax 50%!! *123*45#", false)
            com.example.security.SmsAdBlockerEngine.evaluate("0712345678", "Habari za leo rafiki?", false)
            com.example.service.ContactsLoader.resolveCanonicalThreadKey("+255712345678", "Amina")
        }
        val startNs = System.nanoTime()
        repeat(500) {
            com.example.security.SmsAdBlockerEngine.evaluate("0712345678", "Tukutane saa 4 asubuhi", true)
            com.example.security.SmsAdBlockerEngine.evaluate("+255755112233", "Viatu vipya bei 25,000/- piga 0712000111", false)
            com.example.service.ContactsLoader.resolveCanonicalThreadKey("0712 345 678", "Amina")
        }
        val elapsedMs = (System.nanoTime() - startNs) / 1_000_000.0
        assertTrue("Expected < 0.5ms per op, total for 1000 ops was ${elapsedMs}ms", elapsedMs < 500.0)
    }

    @Test
    fun searchSnippetAndMultiTokenHighlightWork() {
        val longSms = "Habari rafiki yangu, naomba nikukumbushe kuwa mkutano wetu wa kikazi " +
            "utafanyika kesho asubuhi saa tatu kamili ofisini na tutakagua malipo ya 50000 pamoja na risiti."
        val snippet = com.example.ui.screens.extractSearchSnippet(longSms, "malipo 50000", maxChars = 70)
        assertTrue(snippet.startsWith("…"))
        assertTrue(snippet.contains("malipo", ignoreCase = true))
        assertTrue(snippet.contains("50000"))

        val highlighted = com.example.ui.screens.buildSearchHighlightedText(
            text = "Nimekutumia pesa 50000 leo asubuhi",
            query = "pesa asubuhi",
            highlightColor = Color.Blue,
            highlightBg = Color.LightGray
        )
        assertEquals(2, highlighted.spanStyles.size)
    }

    @Test
    fun optimisticThreadMergeAndStatusProgressionStayStable() {
        val baseTs = 1_750_000_000_000L
        fun makeMsg(
            id: Long,
            body: String,
            status: String,
            ts: Long = baseTs
        ) = com.example.data.DecryptedSmsMessage(
            id = id,
            contactName = "Amina",
            phoneNumber = "+255712345678",
            body = body,
            direction = com.example.data.MessageDirection.OUTGOING,
            status = status,
            statusNote = status,
            timestamp = ts,
            scheduledFor = null,
            simSlotLabel = "SIM 1",
            simSubId = 1,
            partCount = 1,
            isUnknownSender = false,
            isSilentIntercepted = false,
            isSecretBurnAfterRead = false,
            isRead = true,
            isDeleted = false,
            deletedAt = null,
            canonicalThreadKey = "712345678"
        )

        val tempOptimistic = makeMsg(id = -2L, body = "Habari", status = com.example.data.MessageStatus.SENDING)
        val persistedSending = makeMsg(id = 401L, body = "Habari", status = com.example.data.MessageStatus.SENDING)
        val persistedSent = makeMsg(id = 401L, body = "Habari", status = com.example.data.MessageStatus.SENT)
        val persistedDelivered = makeMsg(id = 401L, body = "Habari", status = com.example.data.MessageStatus.DELIVERED)

        // When tempId (-2) and realId (401) overlap during Room commit, merge collapses them to 1 persisted row
        val stableMap = mapOf(401L to -2L)
        val mergedOverlap = com.example.ui.screens.mergeConversationThreadMessages(
            liveMessages = listOf(tempOptimistic),
            fullHistoryMessages = listOf(persistedSent),
            realIdToStableKey = stableMap
        )
        assertEquals(1, mergedOverlap.size)
        assertEquals(401L, mergedOverlap.first().id)
        assertEquals(com.example.data.MessageStatus.SENT, mergedOverlap.first().status)

        // Stale SENDING copy from one source must NEVER downgrade DELIVERED from the other source
        val mergedNoRegress = com.example.ui.screens.mergeConversationThreadMessages(
            liveMessages = listOf(persistedDelivered),
            fullHistoryMessages = listOf(persistedSending),
            realIdToStableKey = stableMap
        )
        assertEquals(1, mergedNoRegress.size)
        assertEquals(com.example.data.MessageStatus.DELIVERED, mergedNoRegress.first().status)

        // LiveSmsEventBus status override protects stale Room snapshots from flickering backwards
        com.example.data.LiveSmsEventBus.resetStatusForRetry(9099L)
        com.example.data.LiveSmsEventBus.emitStatusUpdate(9099L, com.example.data.MessageStatus.DELIVERED, "Imefika")
        val staleRoomRow = makeMsg(id = 9099L, body = "Niko njiani", status = com.example.data.MessageStatus.SENDING)
        val protectedRow = com.example.data.LiveSmsEventBus.applyHigherStatusOverride(staleRoomRow)
        assertEquals(com.example.data.MessageStatus.DELIVERED, protectedRow.status)
        assertEquals("Imefika", protectedRow.statusNote)
        com.example.data.LiveSmsEventBus.resetStatusForRetry(9099L)
    }

    @Test
    fun smsDestinationSanitizationStripsFormattingAndBidiMarks() {
        assertEquals(
            "+255712345678",
            com.example.service.SmsDispatchManager.sanitizeSmsDestination("\u202A+255 712-345 (678)\u202C")
        )
        assertEquals(
            "0712345678",
            com.example.service.SmsDispatchManager.sanitizeSmsDestination("tel:0712 345 678")
        )
        assertEquals(
            "*150*00#",
            com.example.service.SmsDispatchManager.sanitizeSmsDestination("*150*00#")
        )
        assertEquals(
            "M-PESA",
            com.example.service.SmsDispatchManager.sanitizeSmsDestination("M-PESA")
        )
        assertEquals(
            "",
            com.example.service.SmsDispatchManager.sanitizeSmsDestination("Unknown")
        )
    }

    @Test
    fun xmlSmsBackupParserHandlesEmojisControlCharsAndAllRecordTypes() {
        val sampleXml = """
            <?xml version='1.0' encoding='UTF-8' standalone='yes' ?>
            <smses count="5">
              <sms protocol="0" address="+255712345678" date="1730000001000" type="1" body="Habari rafiki &#55357;&#56832; &amp; karibu!&#11;&#0;" read="1" contact_name="Amina" />
              <sms address="0712345678" date="1730000002" type="2" body="Sawa & tuonane saa 4" read="1" contact_name="(Unknown)" />
              <sms address="M-PESA" date="0" readable_date="2025-10-15 10:30:00" type="1" body="Confirmed TZS 50,000" read="0" />
              <message><address>+255755000111</address><body>Ujumbe wa mtindo wa child tag</body><date>1730000004000</date><type>1</type><name>Juma</name></message>
              <mms date="1730000005" msg_box="1" address="+255766111222" contact_name="Neema">
                <parts><part ct="text/plain" text="Hii ni MMS ya majaribio" /></parts>
              </mms>
            </smses>
        """.trimIndent()

        // Verify SanitizingXmlReader repairs surrogate emojis, illegal control refs, and stray ampersands cleanly
        val sanitizedText = com.example.security.LocalBackupManager.Companion.SanitizingXmlReader(
            java.io.StringReader(sampleXml)
        ).readText()
        assertTrue(sanitizedText.contains("😀"))
        assertFalse(sanitizedText.contains("&#11;"))
        assertFalse(sanitizedText.contains("&#0;"))
        assertTrue(sanitizedText.contains("Sawa &amp; tuonane"))

        // Verify streaming XML tag-scan recovery extracts all attribute-based <sms> records with decoded emojis & timestamps
        val recovered = mutableListOf<com.example.data.DecryptedSmsMessage>()
        kotlinx.coroutines.runBlocking {
            com.example.security.LocalBackupManager.recoverXmlRecordsByTagScan(
                reader = java.io.BufferedReader(java.io.StringReader(sampleXml)),
                batchSize = 100,
                contactNameResolver = { addr -> if (addr == "0712345678") "Amina" else null }
            ) { batch, _ ->
                recovered.addAll(batch)
            }
        }
        assertEquals(3, recovered.size)
        assertTrue(recovered[0].body.contains("😀"))
        assertEquals("Amina", recovered[0].contactName)
        assertEquals("Amina", recovered[1].contactName)
        assertEquals(1730000002000L, recovered[1].timestamp)
        assertEquals(com.example.data.MessageDirection.OUTGOING, recovered[1].direction)
        assertTrue(recovered[2].timestamp > 1_700_000_000_000L)
        assertFalse(recovered[2].isRead)
    }

    @Test
    fun sqliteWalTurboProfileIsConfiguredForHighThroughput() {
        val defaultProfile = com.example.system.DevicePerformanceEngine.currentOrDefault()
        assertTrue(defaultProfile.sqliteCacheSizeKb <= -16384)
        assertTrue(defaultProfile.sqliteMmapBytes >= 48L * 1024L * 1024L)
        assertTrue(defaultProfile.walAutoCheckpointPages >= 2000)
        assertTrue(defaultProfile.walJournalSizeLimitBytes >= 16L * 1024L * 1024L)
        assertTrue(defaultProfile.sqliteBulkInsertChunkSize >= 1200)
        assertTrue(defaultProfile.sqliteCacheSpillOff)
        val defaultStats = com.example.data.DatabaseEngineUiStats()
        assertTrue(defaultStats.journalMode.contains("WAL"))
        val allParts = com.example.ui.components.defaultSystemParts()
        assertEquals(8, allParts.size)
        assertEquals(8, com.example.ui.components.SystemUpgradeAllState().totalParts)
        assertTrue(defaultProfile.compactTierCacheBadge.contains("MB"))
        assertTrue(com.example.ui.components.MengiMotion.SPATIAL_FAST_STIFFNESS > com.example.ui.components.MengiMotion.SPATIAL_DEFAULT_STIFFNESS)
        assertTrue(com.example.ui.components.MengiMotion.SPATIAL_BOUNCY_DAMPING < com.example.ui.components.MengiMotion.SPATIAL_DEFAULT_DAMPING)
    }

    @Test
    fun coldStartHeadSnapshotSelectsRecentMessagesAndDistinctThreadHeads() {
        val baseTs = 1_760_000_000_000L
        val messages = (1..400).map { idx ->
            val threadNum = if (idx <= 80) idx % 5 else idx
            val phone = "+255700${threadNum.toString().padStart(6, '0')}"
            com.example.data.DecryptedSmsMessage(
                id = idx.toLong(),
                contactName = "User $threadNum",
                phoneNumber = phone,
                body = "Msg #$idx",
                direction = com.example.data.MessageDirection.INCOMING,
                status = com.example.data.MessageStatus.RECEIVED,
                statusNote = "",
                timestamp = baseTs - idx * 1_000L,
                scheduledFor = null,
                simSlotLabel = "SIM 1",
                simSubId = 1,
                partCount = 1,
                isUnknownSender = false,
                isSilentIntercepted = false,
                isSecretBurnAfterRead = false,
                isRead = true,
                isDeleted = false,
                deletedAt = null,
                canonicalThreadKey = "700${threadNum.toString().padStart(6, '0')}"
            )
        }
        val head = com.example.data.SmsInstantCache.selectHeadSnapshotSubset(messages)
        assertEquals(160, head.size)
        // Newest 64 messages must be preserved verbatim at the front
        assertEquals(1L, head.first().id)
        assertEquals(64L, head[63].id)
        // Remaining slots must include distinct older thread heads beyond index 80
        assertTrue(head.any { it.id > 80L })
        assertEquals(head.size, head.map { it.id }.toSet().size)
    }

    @Test
    fun rawHeadCacheRoundTripsFastWithoutGzip() {
        val baseTs = 1_760_000_000_000L
        val sample = (1..160).map { idx ->
            com.example.data.DecryptedSmsMessage(
                id = idx.toLong(),
                contactName = "Contact $idx",
                phoneNumber = "+255712000${idx.toString().padStart(3, '0')}",
                body = "Habari rafiki #$idx — ujumbe wa haraka bila GZIP!",
                direction = if (idx % 2 == 0) com.example.data.MessageDirection.INCOMING else com.example.data.MessageDirection.OUTGOING,
                status = com.example.data.MessageStatus.DELIVERED,
                statusNote = "Imefika",
                timestamp = baseTs - idx * 500L,
                scheduledFor = null,
                simSlotLabel = "SIM 1",
                simSubId = 1,
                partCount = 1,
                isUnknownSender = false,
                isSilentIntercepted = false,
                isSecretBurnAfterRead = false,
                isRead = idx % 3 != 0,
                isDeleted = false,
                deletedAt = null,
                canonicalThreadKey = "712000${idx.toString().padStart(3, '0')}"
            )
        }
        val rawBytes = com.example.data.SmsInstantCache.serializeMessagesRawFast(sample)
        assertTrue(rawBytes.size > 8)
        // Verify MTX2 magic header (0x4D545832)
        assertEquals(0x4D.toByte(), rawBytes[0])
        assertEquals(0x54.toByte(), rawBytes[1])
        assertEquals(0x58.toByte(), rawBytes[2])
        assertEquals(0x32.toByte(), rawBytes[3])

        val decoded = com.example.data.SmsInstantCache.deserializeMessages(rawBytes)
        assertEquals(sample.size, decoded.size)
        assertEquals(sample.first().id, decoded.first().id)
        assertEquals(sample.first().body, decoded.first().body)
        assertEquals(sample.last().contactName, decoded.last().contactName)
        assertEquals(sample.last().canonicalThreadKey, decoded.last().canonicalThreadKey)
    }

    @Test
    fun typographyUsesAndroidSystemFonts() {
        assertEquals(androidx.compose.ui.text.font.FontFamily.Default, com.example.ui.theme.OutfitFontFamily)
        assertEquals(androidx.compose.ui.text.font.FontFamily.Default, com.example.ui.theme.PlusJakartaSansFontFamily)
        assertEquals(androidx.compose.ui.text.font.FontFamily.Monospace, com.example.ui.theme.JetBrainsMonoFontFamily)
        assertEquals(androidx.compose.ui.text.font.FontFamily.Default, com.example.ui.theme.SiriSmsTypography.bodyLarge.fontFamily)
        assertEquals(androidx.compose.ui.text.font.FontFamily.Default, com.example.ui.theme.SiriSmsTypography.titleLarge.fontFamily)
    }

    @Test
    fun deletedSmsTombstoneStoreSuppressesExactAndJitteredResurrection() {
        val store = com.example.data.DeletedSmsTombstoneStore
        store.clearForTestingOrWipe(null)
        try {
            val baseTs = 1_765_000_000_000L
            val sig = store.computeSignature64("712345678", baseTs, "INCOMING", "Habari leo")
            val contentKey = store.computeContentKey64("712345678", "INCOMING", "  Habari leo  ")
            assertFalse(store.hasAnyTombstones(null))
            assertFalse(store.isDeleted(sig, contentKey, baseTs, context = null))

            store.recordDeletedHashes(sig, contentKey, baseTs, context = null)
            assertTrue(store.hasAnyTombstones(null))
            assertTrue(store.isDeleted(sig, contentKey, baseTs, context = null))

            // Jittered timestamp from Android Telephony.Sms (within 60s) must still be suppressed
            val jitteredTs = baseTs + 15_000L
            val jitteredSig = store.computeSignature64("712345678", jitteredTs, "INCOMING", "Habari leo")
            assertTrue(store.isDeleted(jitteredSig, contentKey, jitteredTs, fuzzyWindowMillis = 60_000L, context = null))

            // Same text sent much later (outside 60s window) must NOT be suppressed
            val laterTs = baseTs + 5 * 60_000L
            val laterSig = store.computeSignature64("712345678", laterTs, "INCOMING", "Habari leo")
            assertFalse(store.isDeleted(laterSig, contentKey, laterTs, fuzzyWindowMillis = 60_000L, context = null))

            // Clearing wipes all tombstones cleanly
            store.clearForTestingOrWipe(null)
            assertFalse(store.hasAnyTombstones(null))
            assertFalse(store.isDeleted(sig, contentKey, baseTs, context = null))
        } finally {
            store.clearForTestingOrWipe(null)
        }
    }

    @Test
    fun smsLinkDetectorRecognizesUrlsAndIgnoresDecimalsOrEmails() {
        val mixed = "Lipa kupitia https://tra.go.tz/pay?id=99, au tembelea www.mengitex.co.tz/info. Pia angalia bit.ly/3xYz! Bei ni TZS 25.000 (v36.0.0) au tuma email kwa info@mengitex.co.tz."
        val links = com.example.service.SmsLinkDetector.extractLinksFromText(mixed)
        assertEquals(3, links.size)
        assertEquals("https://tra.go.tz/pay?id=99", links[0].openUrl)
        assertEquals("https://www.mengitex.co.tz/info", links[1].openUrl)
        assertEquals("https://bit.ly/3xYz", links[2].openUrl)

        val noLinks = com.example.service.SmsLinkDetector.extractLinksFromText("Salio lako ni TZS 50.000 tarehe 01.01.2027 email: a@b.com")
        assertTrue(noLinks.isEmpty())
    }
}
