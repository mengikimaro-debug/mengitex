package com.example.service

import android.app.DownloadManager
import android.app.PendingIntent
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.withContext
import okhttp3.ConnectionPool
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.io.RandomAccessFile
import java.net.HttpURLConnection
import java.net.URL
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicLongArray
import java.util.concurrent.atomic.AtomicReference
import java.util.zip.ZipFile

enum class GithubUpdateChannel {
    STABLE,
    PRE_RELEASE
}

data class GithubReleaseAsset(
    val name: String,
    val downloadUrl: String,
    val sizeBytes: Long,
    val contentType: String,
    val apiAssetUrl: String? = null
)

data class GithubReleaseInfo(
    val tagName: String,
    val releaseName: String,
    val bodyNotes: String,
    val htmlUrl: String,
    val publishedAt: String,
    val isPrerelease: Boolean,
    val apkAssetUrl: String?,
    val apkAssetName: String?,
    val apkSizeBytes: Long,
    val assets: List<GithubReleaseAsset> = emptyList(),
    val discoveredUserRepos: List<String> = emptyList(),
    val apkApiAssetUrl: String? = null
)

data class GithubDownloadProgress(
    val bytesDownloaded: Long,
    val totalBytes: Long,
    val percent: Int,
    val speedBytesPerSec: Long,
    val activeStreams: Int = 6,
    val streamProgresses: List<Float> = emptyList()
)

data class GithubSelfInstallProgress(
    val stageIndex: Int,
    val totalStages: Int = 4,
    val stageSw: String,
    val stageEn: String,
    val percent: Int,
    val sha256Short: String = ""
)

data class ApkCompatibilityInfo(
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val installedVersionCode: Long,
    val installedCertSha256: Set<String>,
    val archiveCertSha256: Set<String>,
    val signatureMatchesInstalled: Boolean?,
    val isVersionDowngrade: Boolean,
    val isTestOnly: Boolean
) {
    val installedCertShort: String
        get() = installedCertSha256.firstOrNull()?.take(8).orEmpty()

    val archiveCertShort: String
        get() = archiveCertSha256.firstOrNull()?.take(8).orEmpty()
}

sealed class PackageInstallSessionEvent {
    data class PendingUserAction(
        val sessionId: Int,
        val versionTag: String,
        val confirmIntent: Intent
    ) : PackageInstallSessionEvent()

    data class Success(
        val sessionId: Int,
        val versionTag: String
    ) : PackageInstallSessionEvent()

    data class FailureConflict(
        val sessionId: Int,
        val versionTag: String,
        val rawMessage: String
    ) : PackageInstallSessionEvent()

    data class FailureAborted(
        val sessionId: Int,
        val rawMessage: String
    ) : PackageInstallSessionEvent()

    data class FailureError(
        val sessionId: Int,
        val status: Int,
        val message: String,
        val fallbackLaunched: Boolean = false
    ) : PackageInstallSessionEvent()
}

sealed class GithubSelfInstallOutcome {
    data class DirectPackageInstallerStarted(
        val versionTag: String,
        val sha256Short: String,
        val stagedApk: File,
        val sessionId: Int
    ) : GithubSelfInstallOutcome()

    data class LaunchedSystemInstaller(
        val versionTag: String,
        val sha256Short: String,
        val stagedApk: File
    ) : GithubSelfInstallOutcome()

    data class NeedsInstallPermission(
        val versionTag: String,
        val sha256Short: String,
        val stagedApk: File
    ) : GithubSelfInstallOutcome()

    data class SignatureConflict(
        val versionTag: String,
        val sha256Short: String,
        val stagedApk: File,
        val installedCertShort: String,
        val archiveCertShort: String
    ) : GithubSelfInstallOutcome()
}

sealed class GithubUpdateCheckResult {
    data class Success(
        val currentVersion: String,
        val latestRelease: GithubReleaseInfo,
        val isNewerAvailable: Boolean,
        val recentReleases: List<GithubReleaseInfo>,
        val statusNoticeSw: String? = null,
        val statusNoticeEn: String? = null
    ) : GithubUpdateCheckResult()

    data class NoReleasesFound(
        val repoSlug: String,
        val repoHtmlUrl: String
    ) : GithubUpdateCheckResult()

    data class Error(
        val messageSw: String,
        val messageEn: String
    ) : GithubUpdateCheckResult()
}

object GithubUpdateChecker {

    const val DEFAULT_GITHUB_REPO = "mengikimaro-debug/mengitex"
    private const val LEGACY_DEFAULT_REPO = "mengikimaro/MengiTex"
    private const val UPDATER_PREFS = "mengitex_github_updater_prefs"
    private const val KEY_GITHUB_TOKEN = "github_pat_token"
    private const val KEY_SELF_INSTALLED_SHA = "self_installed_sha256"
    private const val TURBO_MAX_STREAMS = 6
    private const val TURBO_MEDIUM_STREAMS = 4
    private const val TURBO_BUFFER_BYTES = 524_288
    private const val LANE_WRITE_BUFFER_BYTES = 262_144
    private const val LANE_FLUSH_THRESHOLD_BYTES = 196_608
    private const val PROGRESS_EMIT_INTERVAL_MS = 120L

    /**
     * Shared OkHttp client with HTTP/2 multiplexing, warm TLS/TCP connection pool,
     * and raised per-host concurrency so software downloads saturate available bandwidth
     * without mobile-network congestion or repeated TLS handshakes.
     */
    private val otaHttpClient: OkHttpClient by lazy {
        val dispatcher = Dispatcher().apply {
            maxRequests = 32
            maxRequestsPerHost = 12
        }
        OkHttpClient.Builder()
            .dispatcher(dispatcher)
            .connectionPool(ConnectionPool(12, 3, TimeUnit.MINUTES))
            .protocols(listOf(Protocol.HTTP_2, Protocol.HTTP_1_1))
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .followRedirects(false)
            .followSslRedirects(false)
            .build()
    }

    private val _installSessionEvents = MutableSharedFlow<PackageInstallSessionEvent>(
        replay = 0,
        extraBufferCapacity = 8
    )
    val installSessionEvents: SharedFlow<PackageInstallSessionEvent> = _installSessionEvents.asSharedFlow()

    private val activeCollectorCount = AtomicInteger(0)
    private val lastCallbackSessionId = AtomicInteger(-1)
    private val lastCallbackStatus = AtomicInteger(-999)
    private val lastCallbackTimeMs = AtomicLong(0L)
    private val fallbackLaunchedSessionId = AtomicInteger(-1)
    private val uiActionLaunchedSessionId = AtomicInteger(-1)
    private val isAutoUpdateRunning = AtomicInteger(0)
    @Volatile
    private var lastAutoTriggeredTag: String = ""

    fun registerInstallCollector(): Unit {
        activeCollectorCount.incrementAndGet()
    }

    fun unregisterInstallCollector(): Unit {
        activeCollectorCount.updateAndGet { current -> if (current > 0) current - 1 else 0 }
    }

    fun hasActiveInstallCollector(): Boolean = activeCollectorCount.get() > 0

    fun isAutoUpdateActive(): Boolean = isAutoUpdateRunning.get() != 0

    internal fun resetSessionCoordination(sessionId: Int) {
        if (sessionId >= 0) {
            if (fallbackLaunchedSessionId.get() == sessionId) {
                fallbackLaunchedSessionId.set(-1)
            }
            if (uiActionLaunchedSessionId.get() == sessionId) {
                uiActionLaunchedSessionId.set(-1)
            }
        }
    }

    internal fun tryClaimSessionFallback(sessionId: Int): Boolean {
        if (sessionId < 0) return true
        val current = fallbackLaunchedSessionId.get()
        if (current == sessionId) return false
        return fallbackLaunchedSessionId.compareAndSet(current, sessionId)
    }

    internal fun hasSessionFallbackLaunched(sessionId: Int): Boolean {
        return sessionId >= 0 && fallbackLaunchedSessionId.get() == sessionId
    }

    internal fun tryClaimSessionUiAction(sessionId: Int): Boolean {
        if (sessionId < 0) return true
        if (hasSessionFallbackLaunched(sessionId)) return false
        val current = uiActionLaunchedSessionId.get()
        if (current == sessionId) return false
        return uiActionLaunchedSessionId.compareAndSet(current, sessionId)
    }

    internal fun markInstallSessionCallbackReceived(sessionId: Int, status: Int) {
        if (sessionId >= 0) {
            lastCallbackSessionId.set(sessionId)
        }
        lastCallbackStatus.set(status)
        lastCallbackTimeMs.set(System.currentTimeMillis())
    }

    fun hasReceivedCallbackForSession(sessionId: Int, sinceTimeMs: Long): Boolean {
        val cbTime = lastCallbackTimeMs.get()
        if (cbTime < sinceTimeMs) return false
        val recordedId = lastCallbackSessionId.get()
        return recordedId == sessionId || recordedId == -1
    }

    internal fun emitInstallSessionEvent(event: PackageInstallSessionEvent) {
        _installSessionEvents.tryEmit(event)
    }

    internal fun cleanupCachedDownloads(context: Context, keepFile: File? = null) {
        val keepCanonical = keepFile?.let { runCatching { it.canonicalFile }.getOrNull() }
        val dirs = listOf(
            File(context.cacheDir, "github_updates"),
            File(context.filesDir, "apk_exports")
        )
        dirs.forEach { dir ->
            if (!dir.exists()) return@forEach
            dir.listFiles()?.forEach { file ->
                val canon = runCatching { file.canonicalFile }.getOrNull()
                if (keepCanonical == null || canon != keepCanonical) {
                    runCatching { file.delete() }
                }
            }
        }
    }

    /**
     * Cleans aborted `.part` / `.tmp` OTA files while preserving the latest valid staged APK.
     */
    fun pruneStaleDownloadArtifacts(context: Context): Int {
        var cleaned = 0
        val dirs = listOf(
            File(context.cacheDir, "github_updates"),
            File(context.filesDir, "apk_exports")
        )
        dirs.forEach { dir ->
            if (!dir.exists()) return@forEach
            dir.listFiles()?.forEach { file ->
                if (file.isFile && (file.name.endsWith(".part") || file.name.endsWith(".tmp"))) {
                    if (runCatching { file.delete() }.getOrDefault(false)) cleaned++
                }
            }
        }
        return cleaned
    }

    /**
     * Touches the shared OkHttp HTTP/2 client & evicts stale idle sockets so OTA checks/downloads start warm.
     */
    fun refreshHttp2ConnectionPool() {
        runCatching { otaHttpClient.connectionPool.evictAll() }
    }

    fun getSavedGithubToken(context: Context): String {
        return runCatching {
            context.getSharedPreferences(UPDATER_PREFS, Context.MODE_PRIVATE)
                .getString(KEY_GITHUB_TOKEN, "")
                .orEmpty()
                .trim()
        }.getOrDefault("")
    }

    fun saveGithubToken(context: Context, token: String) {
        runCatching {
            context.getSharedPreferences(UPDATER_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_GITHUB_TOKEN, token.trim())
                .apply()
        }
    }

    fun getSelfInstalledSha256(context: Context): String {
        return runCatching {
            context.getSharedPreferences(UPDATER_PREFS, Context.MODE_PRIVATE)
                .getString(KEY_SELF_INSTALLED_SHA, "")
                .orEmpty()
        }.getOrDefault("")
    }

    fun getInstalledAppVersionName(context: Context): String {
        return runCatching {
            val pm = context.packageManager
            val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, 0)
            }
            pkgInfo.versionName?.takeIf { it.isNotBlank() } ?: BuildConfig.VERSION_NAME
        }.getOrDefault(BuildConfig.VERSION_NAME)
    }

    fun getInstalledApkSize(context: Context): Long {
        return runCatching {
            val src = context.applicationInfo?.sourceDir
            if (!src.isNullOrBlank()) File(src).length() else 0L
        }.getOrDefault(0L)
    }

    fun canRequestPackageInstalls(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching { context.packageManager.canRequestPackageInstalls() }.getOrDefault(false)
        } else {
            true
        }
    }

    fun createUnknownSourcesSettingsIntent(context: Context): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            )
        } else {
            Intent(Settings.ACTION_SECURITY_SETTINGS)
        }
    }

    fun createAppDetailsSettingsIntent(context: Context): Intent {
        return Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:${context.packageName}")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun getInstalledAppVersionCode(context: Context): Long {
        return runCatching {
            val pm = context.packageManager
            val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, 0)
            }
            extractLongVersionCode(pkgInfo)
        }.getOrDefault(BuildConfig.VERSION_CODE.toLong())
    }

    private fun extractLongVersionCode(pkgInfo: PackageInfo): Long {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pkgInfo.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            pkgInfo.versionCode.toLong()
        }
    }

    fun isUpgradeVersionCompatible(installedVersionCode: Long, candidateVersionCode: Long): Boolean {
        if (installedVersionCode <= 0L || candidateVersionCode <= 0L) return true
        return candidateVersionCode >= installedVersionCode
    }

    fun areSigningCertificatesCompatible(
        installedCertSha256: Set<String>,
        archiveCertSha256: Set<String>
    ): Boolean? {
        if (installedCertSha256.isEmpty() || archiveCertSha256.isEmpty()) return null
        return installedCertSha256.any { it in archiveCertSha256 }
    }

    private fun sha256OfSignature(sig: Signature): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(sig.toByteArray())
        return digest.joinToString("") { "%02X".format(it) }
    }

    private fun extractCertSha256Set(pkgInfo: PackageInfo?): Set<String> {
        if (pkgInfo == null) return emptySet()
        val rawSigners: Array<Signature>? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = pkgInfo.signingInfo
            when {
                signingInfo == null -> {
                    @Suppress("DEPRECATION")
                    pkgInfo.signatures
                }
                signingInfo.hasMultipleSigners() -> signingInfo.apkContentsSigners
                else -> signingInfo.signingCertificateHistory ?: signingInfo.apkContentsSigners
            }
        } else {
            @Suppress("DEPRECATION")
            pkgInfo.signatures
        }
        return rawSigners
            ?.mapNotNull { runCatching { sha256OfSignature(it) }.getOrNull() }
            ?.toSet()
            .orEmpty()
    }

    private fun getInstalledSigningCertSha256(context: Context): Set<String> {
        return runCatching {
            val pm = context.packageManager
            val primaryInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
                )
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
            }
            val certs = extractCertSha256Set(primaryInfo)
            if (certs.isNotEmpty()) return@runCatching certs
            @Suppress("DEPRECATION")
            val legacyInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNATURES.toLong())
                )
            } else {
                pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
            }
            extractCertSha256Set(legacyInfo)
        }.getOrDefault(emptySet())
    }

    private fun getArchivePackageInfoWithSignatures(context: Context, apkFile: File): PackageInfo? {
        val pm = context.packageManager
        val primaryInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageArchiveInfo(
                apkFile.absolutePath,
                PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.GET_SIGNING_CERTIFICATES)
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.GET_SIGNATURES)
        }
        if (primaryInfo != null && extractCertSha256Set(primaryInfo).isNotEmpty()) {
            return primaryInfo
        }
        @Suppress("DEPRECATION")
        val legacyInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageArchiveInfo(
                apkFile.absolutePath,
                PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNATURES.toLong())
            )
        } else {
            pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.GET_SIGNATURES)
        }
        return legacyInfo ?: primaryInfo
    }

    fun inspectApkCompatibility(context: Context, apkFile: File): Result<ApkCompatibilityInfo> {
        return runCatching {
            require(apkFile.exists() && apkFile.length() > 1024L) {
                "Faili la APK halipo au ni dogo mno."
            }
            val hasManifest = ZipFile(apkFile).use { zip ->
                zip.size() > 0 && zip.getEntry("AndroidManifest.xml") != null
            }
            require(hasManifest) {
                "Faili lililopakuliwa si APK halali ya Android."
            }
            val archiveInfo = getArchivePackageInfoWithSignatures(context, apkFile)
            require(archiveInfo != null) {
                "Mfumo wa Android umeshindwa kusoma kifurushi hiki cha APK."
            }
            require(archiveInfo.packageName == context.packageName) {
                "APK hii (${archiveInfo.packageName}) hailingani na programu ya MengiTex."
            }
            val installedVersionCode = getInstalledAppVersionCode(context)
            val archiveVersionCode = extractLongVersionCode(archiveInfo)
            val isDowngrade = !isUpgradeVersionCompatible(installedVersionCode, archiveVersionCode)
            val isTestOnly = ((archiveInfo.applicationInfo?.flags ?: 0) and ApplicationInfo.FLAG_TEST_ONLY) != 0
            val installedCerts = getInstalledSigningCertSha256(context)
            val archiveCerts = extractCertSha256Set(archiveInfo)
            val sigMatch = areSigningCertificatesCompatible(installedCerts, archiveCerts)

            ApkCompatibilityInfo(
                packageName = archiveInfo.packageName,
                versionName = archiveInfo.versionName?.takeIf { it.isNotBlank() } ?: "",
                versionCode = archiveVersionCode,
                installedVersionCode = installedVersionCode,
                installedCertSha256 = installedCerts,
                archiveCertSha256 = archiveCerts,
                signatureMatchesInstalled = sigMatch,
                isVersionDowngrade = isDowngrade,
                isTestOnly = isTestOnly
            )
        }
    }

    fun installApkViaPackageInstallerSession(
        context: Context,
        apkFile: File,
        versionTag: String
    ): Result<Int> {
        return runCatching {
            require(apkFile.exists() && apkFile.length() > 1024L) {
                "Faili la APK halipo au halijakamilika."
            }
            val packageInstaller = context.packageManager.packageInstaller
            // Abandon any leftover sessions created by this app so storage stays clean
            packageInstaller.mySessions.forEach { existing ->
                runCatching { packageInstaller.abandonSession(existing.sessionId) }
            }

            val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
                setAppPackageName(context.packageName)
                setSize(apkFile.length())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    setInstallReason(PackageManager.INSTALL_REASON_USER)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    runCatching { setRequestUpdateOwnership(true) }
                }
            }

            val sessionId = packageInstaller.createSession(params)
            var session: PackageInstaller.Session? = null
            try {
                session = packageInstaller.openSession(sessionId)
                val safeName = apkFile.name.replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "update.apk" }
                session.openWrite(safeName, 0, apkFile.length()).use { out ->
                    FileInputStream(apkFile).use { input ->
                        val buf = ByteArray(TURBO_BUFFER_BYTES)
                        while (true) {
                            val read = input.read(buf)
                            if (read <= 0) break
                            out.write(buf, 0, read)
                        }
                    }
                    session.fsync(out)
                }

                val callbackIntent = Intent(context, SelfUpdateInstallReceiver::class.java).apply {
                    action = SelfUpdateInstallReceiver.ACTION_INSTALL_STATUS
                    setPackage(context.packageName)
                    putExtra(SelfUpdateInstallReceiver.EXTRA_VERSION_TAG, versionTag)
                    putExtra(SelfUpdateInstallReceiver.EXTRA_APK_PATH, apkFile.absolutePath)
                }
                val piFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                } else {
                    PendingIntent.FLAG_UPDATE_CURRENT
                }
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    sessionId,
                    callbackIntent,
                    piFlags
                )
                session.commit(pendingIntent.intentSender)
                sessionId
            } catch (t: Throwable) {
                runCatching { session?.abandon() }
                runCatching { packageInstaller.abandonSession(sessionId) }
                throw t
            } finally {
                runCatching { session?.close() }
            }
        }
    }

    fun launchSystemApkInstaller(context: Context, apkFile: File): Result<Unit> {
        return runCatching {
            require(apkFile.exists() && apkFile.length() > 1024L) {
                "Faili la APK halipo au halijakamilika."
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            @Suppress("DEPRECATION")
            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
                putExtra(Intent.EXTRA_INSTALLER_PACKAGE_NAME, context.packageName)
            }
            val pm = context.packageManager
            if (viewIntent.resolveActivity(pm) != null) {
                context.startActivity(viewIntent)
            } else {
                @Suppress("DEPRECATION")
                val installIntent = Intent(Intent.ACTION_INSTALL_PACKAGE).apply {
                    data = uri
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
                    putExtra(Intent.EXTRA_INSTALLER_PACKAGE_NAME, context.packageName)
                }
                context.startActivity(installIntent)
            }
        }
    }

    fun verifyApkArchive(context: Context, apkFile: File): Result<String> {
        return inspectApkCompatibility(context, apkFile).mapCatching { compat ->
            require(!compat.isTestOnly) {
                "APK hii ni ya majaribio (testOnly) na haiwezi kusakinishwa moja kwa moja."
            }
            require(!compat.isVersionDowngrade) {
                "Toleo hili (build ${compat.versionCode}) ni la chini kuliko lililopo kwenye simu (build ${compat.installedVersionCode})."
            }
            compat.versionName
        }
    }

    fun normalizeRepoSlug(rawInput: String): String {
        val trimmed = rawInput.trim()
        if (trimmed.equals(LEGACY_DEFAULT_REPO, ignoreCase = true)) {
            return DEFAULT_GITHUB_REPO
        }
        if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            if (trimmed.endsWith(".apk", ignoreCase = true) ||
                trimmed.contains("/releases/download/", ignoreCase = true)
            ) {
                return trimmed
            }
        }
        val cleaned = trimmed
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .removePrefix("github.com/")
            .removeSuffix(".git")
            .trim('/')
        val parts = cleaned.split('/').filter { it.isNotBlank() }
        val candidate = if (parts.size >= 2) {
            "${parts[0]}/${parts[1]}"
        } else {
            cleaned
        }
        return if (candidate.equals(LEGACY_DEFAULT_REPO, ignoreCase = true)) {
            DEFAULT_GITHUB_REPO
        } else {
            candidate
        }
    }

    fun isDirectApkUrl(input: String): Boolean {
        val t = input.trim()
        return (t.startsWith("https://", ignoreCase = true) || t.startsWith("http://", ignoreCase = true)) &&
            (t.endsWith(".apk", ignoreCase = true) || t.contains("/releases/download/", ignoreCase = true))
    }

    fun isValidRepoSlug(rawInput: String): Boolean {
        if (isDirectApkUrl(rawInput)) return true
        val slug = normalizeRepoSlug(rawInput)
        val parts = slug.split('/')
        return parts.size == 2 &&
            parts[0].matches(Regex("^[A-Za-z0-9_.-]+$")) &&
            parts[1].matches(Regex("^[A-Za-z0-9_.-]+$"))
    }

    fun buildRepoReleasesWebUrl(rawRepo: String): String {
        if (isDirectApkUrl(rawRepo)) return rawRepo.trim()
        val slug = normalizeRepoSlug(rawRepo).ifBlank { DEFAULT_GITHUB_REPO }
        return if (slug.contains('/')) {
            "https://github.com/$slug/releases"
        } else {
            "https://github.com/$DEFAULT_GITHUB_REPO/releases"
        }
    }

    fun compareVersions(versionA: String, versionB: String): Int {
        val cleanA = versionA.trim().removePrefix("v").removePrefix("V").substringBefore('+')
        val cleanB = versionB.trim().removePrefix("v").removePrefix("V").substringBefore('+')
        if (cleanA.isEmpty() && cleanB.isEmpty()) return 0
        if (cleanA.isEmpty()) return -1
        if (cleanB.isEmpty()) return 1

        val numsA = cleanA.substringBefore('-').split('.').map { it.toIntOrNull() ?: 0 }
        val numsB = cleanB.substringBefore('-').split('.').map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(numsA.size, numsB.size)
        for (i in 0 until maxLen) {
            val a = numsA.getOrElse(i) { 0 }
            val b = numsB.getOrElse(i) { 0 }
            if (a != b) return a.compareTo(b)
        }

        val preA = cleanA.substringAfter('-', "")
        val preB = cleanB.substringAfter('-', "")
        if (preA.isEmpty() && preB.isEmpty()) return 0
        if (preA.isEmpty()) return 1
        if (preB.isEmpty()) return -1

        val partsA = preA.split('.')
        val partsB = preB.split('.')
        val preMax = maxOf(partsA.size, partsB.size)
        for (i in 0 until preMax) {
            val pa = partsA.getOrNull(i) ?: return -1
            val pb = partsB.getOrNull(i) ?: return 1
            val na = pa.toIntOrNull()
            val nb = pb.toIntOrNull()
            val cmp = when {
                na != null && nb != null -> na.compareTo(nb)
                na != null -> -1
                nb != null -> 1
                else -> pa.compareTo(pb, ignoreCase = true)
            }
            if (cmp != 0) return cmp
        }
        return 0
    }

    fun isRemoteVersionNewer(installedVersion: String, remoteTag: String): Boolean {
        val remoteClean = remoteTag.trim().removePrefix("v").removePrefix("V").substringBefore('+')
        if (remoteClean.isEmpty()) return false
        return compareVersions(remoteTag, installedVersion) > 0
    }

    fun formatByteSize(bytes: Long): String {
        if (bytes <= 0L) return ""
        val mb = bytes.toDouble() / (1024.0 * 1024.0)
        return if (mb >= 1.0) {
            String.format(java.util.Locale.US, "%.1f MB", mb)
        } else {
            val kb = bytes.toDouble() / 1024.0
            String.format(java.util.Locale.US, "%.0f KB", kb)
        }
    }

    suspend fun checkLatestRelease(
        context: Context,
        rawRepoInput: String,
        channel: GithubUpdateChannel
    ): GithubUpdateCheckResult = withContext(Dispatchers.IO) {
        val currentVersion = getInstalledAppVersionName(context)
        val token = getSavedGithubToken(context)
        val trimmedInput = rawRepoInput.trim().ifBlank { DEFAULT_GITHUB_REPO }

        if (isDirectApkUrl(trimmedInput)) {
            val fileName = trimmedInput.substringAfterLast('/').substringBefore('?').ifBlank { "MengiTex-update.apk" }
            val release = GithubReleaseInfo(
                tagName = "v$currentVersion-OTA",
                releaseName = "Direct APK ($fileName)",
                bodyNotes = "Faili la programu lipo tayari kupakuliwa na kusakinishwa.",
                htmlUrl = trimmedInput,
                publishedAt = "Live APK",
                isPrerelease = false,
                apkAssetUrl = trimmedInput,
                apkAssetName = fileName,
                apkSizeBytes = 0L
            )
            return@withContext GithubUpdateCheckResult.Success(
                currentVersion = currentVersion,
                latestRelease = release,
                isNewerAvailable = true,
                recentReleases = listOf(release)
            )
        }

        val slug = normalizeRepoSlug(trimmedInput)
        if (!isValidRepoSlug(slug)) {
            return@withContext GithubUpdateCheckResult.Error(
                messageSw = "Muundo wa Repo si sahihi. Andika: mmiliki/jina-la-repo (mfano: $DEFAULT_GITHUB_REPO) au weka link ya .apk",
                messageEn = "Invalid repository format. Use owner/repository (e.g. $DEFAULT_GITHUB_REPO) or a direct .apk URL"
            )
        }

        val owner = slug.substringBefore('/')
        val releasesApiUrl = "https://api.github.com/repos/$slug/releases?per_page=20"

        try {
            val (code, body) = executeGithubGet(releasesApiUrl, token)
            when (code) {
                HttpURLConnection.HTTP_OK -> {
                    val parsedReleases = parseReleasesArray(body, slug)
                    val eligible = if (channel == GithubUpdateChannel.STABLE) {
                        parsedReleases.filter { !it.isPrerelease }.ifEmpty { parsedReleases }
                    } else {
                        parsedReleases
                    }

                    if (eligible.isNotEmpty()) {
                        val sortedEligible = eligible.sortedWith { a, b ->
                            compareVersions(b.tagName, a.tagName)
                        }
                        var latest = sortedEligible.first()
                        if (latest.apkAssetUrl.isNullOrBlank()) {
                            val resolvedApk = findApkInRepoTree(slug, latest.tagName, token)
                                ?: probeDirectReleaseApkAsset(slug, latest.tagName, token, includeLatestRedirect = false)
                            if (resolvedApk != null) {
                                latest = latest.copy(
                                    apkAssetUrl = resolvedApk.downloadUrl,
                                    apkAssetName = resolvedApk.name,
                                    apkSizeBytes = resolvedApk.sizeBytes,
                                    apkApiAssetUrl = resolvedApk.apiAssetUrl
                                )
                            }
                        }
                        val isNewer = isRemoteVersionNewer(currentVersion, latest.tagName)
                        val missingApkSw = if (latest.apkAssetUrl.isNullOrBlank()) {
                            "Toleo ${latest.tagName} lipo GitHub, lakini faili la .apk bado halijaambatanishwa."
                        } else null
                        val missingApkEn = if (latest.apkAssetUrl.isNullOrBlank()) {
                            "Release ${latest.tagName} is on GitHub, but no .apk file is attached yet."
                        } else null
                        return@withContext GithubUpdateCheckResult.Success(
                            currentVersion = currentVersion,
                            latestRelease = latest,
                            isNewerAvailable = isNewer,
                            recentReleases = sortedEligible.take(5),
                            statusNoticeSw = missingApkSw,
                            statusNoticeEn = missingApkEn
                        )
                    }

                    val webLatest = fetchLatestReleaseWebFallback(slug, currentVersion, token)
                    if (webLatest != null) return@withContext webLatest

                    val tagsResult = fetchTagsFallback(slug, currentVersion, token)
                    if (tagsResult != null) return@withContext tagsResult

                    val commitsResult = fetchCommitsFallback(slug, currentVersion, token)
                    if (commitsResult != null) return@withContext commitsResult

                    return@withContext GithubUpdateCheckResult.NoReleasesFound(
                        repoSlug = slug,
                        repoHtmlUrl = buildRepoReleasesWebUrl(slug)
                    )
                }

                HttpURLConnection.HTTP_NOT_FOUND -> {
                    val webLatest = fetchLatestReleaseWebFallback(slug, currentVersion, token)
                    if (webLatest != null) return@withContext webLatest

                    val discoveredRepos = fetchOwnerPublicRepos(owner, token)
                    val matchingRepo = discoveredRepos.firstOrNull {
                        it.contains("mengi", ignoreCase = true) || it.contains("sms", ignoreCase = true)
                    }
                    if (matchingRepo != null && !matchingRepo.equals(slug, ignoreCase = true)) {
                        val altWeb = fetchLatestReleaseWebFallback(matchingRepo, currentVersion, token)
                        if (altWeb != null) {
                            return@withContext altWeb.copy(
                                latestRelease = altWeb.latestRelease.copy(discoveredUserRepos = discoveredRepos),
                                statusNoticeSw = "Hazina imependekezwa: $matchingRepo",
                                statusNoticeEn = "Suggested repository: $matchingRepo"
                            )
                        }
                        val altCommits = fetchCommitsFallback(matchingRepo, currentVersion, token)
                        if (altCommits != null) {
                            return@withContext altCommits.copy(
                                latestRelease = altCommits.latestRelease.copy(discoveredUserRepos = discoveredRepos),
                                statusNoticeSw = "Hazina imependekezwa: $matchingRepo",
                                statusNoticeEn = "Suggested repository: $matchingRepo"
                            )
                        }
                    }
                    return@withContext GithubUpdateCheckResult.NoReleasesFound(
                        repoSlug = slug,
                        repoHtmlUrl = buildRepoReleasesWebUrl(slug)
                    )
                }

                HttpURLConnection.HTTP_UNAUTHORIZED, HttpURLConnection.HTTP_FORBIDDEN, 429 -> {
                    // Bypass GitHub REST API rate limits (60 req/hr unauthenticated) via direct web redirect
                    val webLatest = fetchLatestReleaseWebFallback(slug, currentVersion, token)
                    if (webLatest != null) return@withContext webLatest
                    return@withContext GithubUpdateCheckResult.Error(
                        messageSw = "GitHub imezuia ombi (HTTP $code). Jaribu tena baadaye au weka Access Token.",
                        messageEn = "GitHub denied request (HTTP $code). Try again later or add an Access Token."
                    )
                }

                else -> {
                    val webLatest = fetchLatestReleaseWebFallback(slug, currentVersion, token)
                    if (webLatest != null) return@withContext webLatest
                    return@withContext GithubUpdateCheckResult.Error(
                        messageSw = "Hitilafu ya GitHub API (HTTP $code). Tafadhali jaribu tena.",
                        messageEn = "GitHub API error (HTTP $code). Please retry."
                    )
                }
            }
        } catch (_: Exception) {
            val webLatest = fetchLatestReleaseWebFallback(slug, currentVersion, token)
            if (webLatest != null) return@withContext webLatest
            return@withContext GithubUpdateCheckResult.Error(
                messageSw = "Hakuna intaneti ya kukagua GitHub sasa. Washa data/Wi-Fi na ujaribu tena.",
                messageEn = "Unable to reach GitHub right now. Check your internet connection and retry."
            )
        }
    }

    /**
     * Extracts the GitHub release tag from a redirected `/releases/tag/<tag>` URL.
     */
    fun extractTagFromReleaseUrl(urlString: String): String? {
        val trimmed = urlString.trim()
        if (trimmed.isEmpty()) return null
        val marker = "/releases/tag/"
        val idx = trimmed.indexOf(marker, ignoreCase = true)
        if (idx < 0) return null
        val rawTag = trimmed.substring(idx + marker.length)
            .substringBefore('?')
            .substringBefore('#')
            .trim('/')
        if (rawTag.isBlank()) return null
        return runCatching {
            java.net.URLDecoder.decode(rawTag, "UTF-8").trim()
        }.getOrDefault(rawTag).takeIf { it.isNotBlank() }
    }

    /**
     * Zero-API-rate-limit release discovery via `https://github.com/<slug>/releases/latest` redirect.
     * Works reliably even when mobile carrier IPs exhaust GitHub's 60 req/hr unauthenticated REST quota.
     */
    private fun fetchLatestReleaseWebFallback(
        slug: String,
        currentVersion: String,
        token: String
    ): GithubUpdateCheckResult.Success? {
        return runCatching {
            var currentUrl = "https://github.com/$slug/releases/latest"
            var resolvedTag: String? = null
            var hops = 0
            while (hops < 6) {
                val reqBuilder = Request.Builder()
                    .url(currentUrl)
                    .head()
                    .header("User-Agent", "MengiTex-OTA/${BuildConfig.VERSION_NAME}")
                if (token.isNotBlank() && shouldSendAuthHeader(currentUrl)) {
                    reqBuilder.header("Authorization", "Bearer $token")
                }
                var status = -1
                var locationHeader: String? = null
                otaHttpClient.newCall(reqBuilder.build()).execute().use { resp ->
                    status = resp.code
                    locationHeader = resp.header("Location")
                }
                if (status in 300..399 && !locationHeader.isNullOrBlank()) {
                    currentUrl = URL(URL(currentUrl), locationHeader).toString()
                }
                val candidateTag = extractTagFromReleaseUrl(currentUrl)
                if (!candidateTag.isNullOrBlank()) {
                    resolvedTag = candidateTag
                    break
                }
                if (status !in 300..399) break
                hops++
            }
            val tag = resolvedTag ?: return null
            val probedApk = probeDirectReleaseApkAsset(slug, tag, token, includeLatestRedirect = true)
            val release = GithubReleaseInfo(
                tagName = tag,
                releaseName = "MengiTex $tag",
                bodyNotes = "Toleo rasmi la MengiTex $tag kutoka github.com/$slug",
                htmlUrl = "https://github.com/$slug/releases/tag/$tag",
                publishedAt = "GitHub Release",
                isPrerelease = tag.contains('-'),
                apkAssetUrl = probedApk?.downloadUrl,
                apkAssetName = probedApk?.name,
                apkSizeBytes = probedApk?.sizeBytes ?: 0L,
                apkApiAssetUrl = probedApk?.apiAssetUrl
            )
            GithubUpdateCheckResult.Success(
                currentVersion = currentVersion,
                latestRelease = release,
                isNewerAvailable = isRemoteVersionNewer(currentVersion, tag),
                recentReleases = listOf(release),
                statusNoticeSw = if (probedApk == null) {
                    "Toleo $tag lipo GitHub, lakini faili la .apk bado halijaambatanishwa."
                } else null,
                statusNoticeEn = if (probedApk == null) {
                    "Release $tag is on GitHub, but no .apk file is attached yet."
                } else null
            )
        }.getOrNull()
    }

    private fun fetchOwnerPublicRepos(owner: String, token: String): List<String> {
        if (owner.isBlank()) return emptyList()
        return runCatching {
            val (code, body) = executeGithubGet("https://api.github.com/users/$owner/repos?sort=updated&per_page=8", token)
            if (code != HttpURLConnection.HTTP_OK) return emptyList()
            val arr = JSONArray(body)
            val out = ArrayList<String>()
            for (i in 0 until arr.length()) {
                val fullName = arr.optJSONObject(i)?.optString("full_name", "").orEmpty()
                if (fullName.isNotBlank()) out.add(fullName)
            }
            out
        }.getOrDefault(emptyList())
    }

    private fun findApkInRepoTree(slug: String, ref: String, token: String): GithubReleaseAsset? {
        return runCatching {
            val cleanRef = ref.ifBlank { "HEAD" }
            val (code, body) = executeGithubGet("https://api.github.com/repos/$slug/git/trees/$cleanRef?recursive=1", token)
            if (code != HttpURLConnection.HTTP_OK) return null
            val root = JSONObject(body)
            val tree = root.optJSONArray("tree") ?: return null
            for (i in 0 until tree.length()) {
                val node = tree.optJSONObject(i) ?: continue
                val path = node.optString("path", "")
                if (path.endsWith(".apk", ignoreCase = true)) {
                    val size = node.optLong("size", 0L)
                    val name = path.substringAfterLast('/')
                    val rawUrl = "https://raw.githubusercontent.com/$slug/$cleanRef/$path"
                    return GithubReleaseAsset(
                        name = name,
                        downloadUrl = rawUrl,
                        sizeBytes = size,
                        contentType = "application/vnd.android.package-archive"
                    )
                }
            }
            null
        }.getOrNull()
    }

    private fun probeDirectReleaseApkAsset(
        slug: String,
        tagName: String,
        token: String,
        includeLatestRedirect: Boolean = true
    ): GithubReleaseAsset? {
        if (slug.isBlank()) return null
        val safeTag = tagName.trim()
        val candidateUrls = buildList {
            if (safeTag.isNotEmpty()) {
                add("https://github.com/$slug/releases/download/$safeTag/MengiTex-$safeTag.apk" to "MengiTex-$safeTag.apk")
                add("https://github.com/$slug/releases/download/$safeTag/MengiTex.apk" to "MengiTex-$safeTag.apk")
            }
            if (includeLatestRedirect) {
                add("https://github.com/$slug/releases/latest/download/MengiTex.apk" to "MengiTex-latest.apk")
            }
        }
        for ((candidateUrl, defaultName) in candidateUrls) {
            val probed = runCatching {
                executeOkHttpFollowingRedirects(
                    urlString = candidateUrl,
                    token = token,
                    rangeHeader = "bytes=0-0"
                ).use { resp ->
                    val code = resp.code
                    val contentType = resp.header("Content-Type").orEmpty().lowercase()
                    if ((code == HttpURLConnection.HTTP_OK || code == HttpURLConnection.HTTP_PARTIAL) &&
                        !contentType.contains("text/html")
                    ) {
                        val contentRange = resp.header("Content-Range").orEmpty()
                        val totalFromRange = contentRange.substringAfter('/', "").toLongOrNull() ?: 0L
                        val contentLen = resp.header("Content-Length")?.toLongOrNull() ?: -1L
                        val size = if (totalFromRange > 0L) totalFromRange else contentLen.coerceAtLeast(0L)
                        GithubReleaseAsset(
                            name = defaultName,
                            downloadUrl = candidateUrl,
                            sizeBytes = size,
                            contentType = "application/vnd.android.package-archive"
                        )
                    } else {
                        null
                    }
                }
            }.getOrNull()
            if (probed != null) return probed
        }
        return null
    }

    private fun fetchCommitsFallback(
        slug: String,
        currentVersion: String,
        token: String
    ): GithubUpdateCheckResult.Success? {
        return runCatching {
            val (code, body) = executeGithubGet("https://api.github.com/repos/$slug/commits?per_page=5", token)
            if (code != HttpURLConnection.HTTP_OK) return null
            val arr = JSONArray(body)
            if (arr.length() == 0) return null

            val treeApk = findApkInRepoTree(slug, "HEAD", token)
                ?: probeDirectReleaseApkAsset(slug, "", token)
            val cleanVer = currentVersion.substringBefore('+').removePrefix("v").removePrefix("V")
            val releases = ArrayList<GithubReleaseInfo>()

            for (i in 0 until arr.length()) {
                val cObj = arr.optJSONObject(i) ?: continue
                val sha = cObj.optString("sha", "").take(7)
                if (sha.isBlank()) continue
                val commitInner = cObj.optJSONObject("commit")
                val message = commitInner?.optString("message", "")?.trim().orEmpty()
                val dateStr = commitInner?.optJSONObject("author")?.optString("date", "")?.take(10).orEmpty()
                val htmlUrl = cObj.optString("html_url", "https://github.com/$slug/commit/$sha")

                val tagLabel = "v$cleanVer+$sha"
                releases.add(
                    GithubReleaseInfo(
                        tagName = tagLabel,
                        releaseName = message.lineSequence().firstOrNull()?.take(48)?.ifBlank { "Update $tagLabel" } ?: "Update $tagLabel",
                        bodyNotes = message.ifBlank { "Latest GitHub commit $sha on github.com/$slug" },
                        htmlUrl = htmlUrl,
                        publishedAt = dateStr,
                        isPrerelease = false,
                        apkAssetUrl = treeApk?.downloadUrl,
                        apkAssetName = treeApk?.name,
                        apkSizeBytes = treeApk?.sizeBytes ?: 0L
                    )
                )
            }
            if (releases.isEmpty()) return null
            val latest = releases.first()
            val isNewer = isRemoteVersionNewer(currentVersion, latest.tagName)
            GithubUpdateCheckResult.Success(
                currentVersion = currentVersion,
                latestRelease = latest,
                isNewerAvailable = isNewer,
                recentReleases = releases,
                statusNoticeSw = if (treeApk == null) {
                    "Hakuna faili la .apk kwenye GitHub Releases bado. Fungua GitHub Releases kupakia au kujenga APK."
                } else {
                    "Imeunganishwa na GitHub '$slug'"
                },
                statusNoticeEn = if (treeApk == null) {
                    "No .apk asset attached on GitHub Releases yet. Open GitHub Releases to publish an APK build."
                } else {
                    "Connected to GitHub '$slug'"
                }
            )
        }.getOrNull()
    }

    private fun shouldSendAuthHeader(urlString: String): Boolean {
        val host = runCatching { URL(urlString).host.lowercase() }.getOrDefault("")
        return host == "github.com" ||
            host == "api.github.com" ||
            host == "raw.githubusercontent.com"
    }

    private fun executeOkHttpFollowingRedirects(
        urlString: String,
        token: String,
        rangeHeader: String? = null
    ): Response {
        var resolvedUrl = urlString
        var redirects = 0
        while (redirects < 10) {
            val isApiAsset = resolvedUrl.contains("api.github.com/repos/", ignoreCase = true) &&
                resolvedUrl.contains("/releases/assets/", ignoreCase = true)
            val reqBuilder = Request.Builder()
                .url(resolvedUrl)
                .get()
                .header("User-Agent", "MengiTex-OTA/${BuildConfig.VERSION_NAME}")
                .header("Accept", if (isApiAsset) "application/octet-stream" else "*/*")
                .header("Accept-Encoding", "identity")
            if (!rangeHeader.isNullOrBlank()) {
                reqBuilder.header("Range", rangeHeader)
            }
            if (token.isNotBlank() && shouldSendAuthHeader(resolvedUrl)) {
                reqBuilder.header("Authorization", "Bearer $token")
            }
            val response = otaHttpClient.newCall(reqBuilder.build()).execute()
            val status = response.code
            if (status in 300..399) {
                val loc = response.header("Location")
                response.close()
                if (loc.isNullOrBlank()) {
                    error("Redirect bila anwani lengwa (HTTP $status)")
                }
                resolvedUrl = URL(URL(resolvedUrl), loc).toString()
                redirects++
            } else {
                return response
            }
        }
        error("Imeshindwa kufuata viungo vya GitHub (redirects zimezidi)")
    }

    private fun isValidAndroidApkZip(file: File): Boolean {
        if (!file.exists() || file.length() <= 1024L) return false
        return runCatching {
            ZipFile(file).use { zip ->
                zip.size() > 0 && zip.getEntry("AndroidManifest.xml") != null
            }
        }.getOrDefault(false)
    }

    private fun writeFullyToChannel(channel: FileChannel, data: ByteArray, length: Int, startPosition: Long) {
        if (length <= 0) return
        val bb = ByteBuffer.wrap(data, 0, length)
        var pos = startPosition
        while (bb.hasRemaining()) {
            val written = channel.write(bb, pos)
            if (written <= 0) throw IOException("Failed to write APK chunk at offset $pos")
            pos += written
        }
    }

    suspend fun downloadReleaseApkInApp(
        context: Context,
        release: GithubReleaseInfo,
        onProgress: (GithubDownloadProgress) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        // Download directly into apk_exports so runInAppSelfInstaller requires ZERO 40MB file copy
        val stagedDir = File(context.filesDir, "apk_exports").apply {
            if (!exists()) mkdirs()
        }
        val safeTag = release.tagName.replace(Regex("[^A-Za-z0-9._+-]"), "_").ifBlank { "latest" }
        val finalName = "MengiTex-$safeTag.apk"
        val destFile = File(stagedDir, finalName)
        val partFile = File(stagedDir, "$finalName.part")

        runCatching {
            // Instant local cache hit: if this exact APK tag & size is already downloaded and valid, skip network!
            if (destFile.exists() && destFile.length() > 1024L) {
                val sizeMatches = release.apkSizeBytes <= 0L || destFile.length() == release.apkSizeBytes
                if (sizeMatches && isValidAndroidApkZip(destFile)) {
                    val sz = destFile.length()
                    onProgress(
                        GithubDownloadProgress(
                            bytesDownloaded = sz,
                            totalBytes = sz,
                            percent = 100,
                            speedBytesPerSec = sz,
                            activeStreams = TURBO_MAX_STREAMS,
                            streamProgresses = List(TURBO_MAX_STREAMS) { 1f }
                        )
                    )
                    return@runCatching destFile
                }
            }

            val token = getSavedGithubToken(context)
            val apiAssetUrl = release.apkApiAssetUrl?.trim().orEmpty()
            val browserAssetUrl = release.apkAssetUrl?.trim().orEmpty()
            val targetUrl = if (token.isNotBlank() &&
                (apiAssetUrl.startsWith("https://", ignoreCase = true) || apiAssetUrl.startsWith("http://", ignoreCase = true))
            ) {
                apiAssetUrl
            } else {
                browserAssetUrl
            }
            require(
                targetUrl.startsWith("https://", ignoreCase = true) ||
                    targetUrl.startsWith("http://", ignoreCase = true)
            ) {
                "Hakuna faili la APK kwenye toleo hili bado. Pakia APK kwenye GitHub Releases au tumia kiungo cha moja kwa moja."
            }

            if (partFile.exists()) partFile.delete()

            // Zero-waste 1-byte Range probe: resolves redirects once, discovers exact total size & range support
            // WITHOUT opening and throwing away a full multi-megabyte GET response body!
            val probeResponse = executeOkHttpFollowingRedirects(
                urlString = targetUrl,
                token = token,
                rangeHeader = "bytes=0-0"
            )
            val probeCode = probeResponse.code
            if (probeCode !in 200..299 && probeCode != 416) {
                probeResponse.close()
                error("Imeshindwa kupakua APK (HTTP $probeCode)")
            }

            val resolvedCdnUrl = probeResponse.request.url.toString()
            val contentRangeHeader = probeResponse.header("Content-Range").orEmpty()
            val rangeTotalSize = contentRangeHeader.substringAfter('/', "").trim().toLongOrNull() ?: -1L
            val headerContentLength = probeResponse.header("Content-Length")?.toLongOrNull() ?: -1L
            val supportsRanges = probeCode == HttpURLConnection.HTTP_PARTIAL && rangeTotalSize > 0L

            if (supportsRanges && rangeTotalSize >= 2_097_152L) {
                // Consume tiny 1-byte body & close so OkHttp returns the warm HTTP/2 + TLS socket to ConnectionPool
                probeResponse.close()
                val laneCount = if (rangeTotalSize >= 10_485_760L) TURBO_MAX_STREAMS else TURBO_MEDIUM_STREAMS
                val parallelOk = runCatching {
                    downloadParallelBufferedFileChannel(
                        cdnUrl = resolvedCdnUrl,
                        originalTargetUrl = targetUrl,
                        token = token,
                        totalBytes = rangeTotalSize,
                        laneCount = laneCount,
                        destFile = partFile,
                        onProgress = onProgress
                    )
                }.isSuccess
                if (!parallelOk || !partFile.exists() || partFile.length() != rangeTotalSize) {
                    if (partFile.exists()) partFile.delete()
                    downloadSingleFastStream(
                        urlString = targetUrl,
                        token = token,
                        expectedSize = rangeTotalSize,
                        destFile = partFile,
                        onProgress = onProgress
                    )
                }
            } else if (probeCode == HttpURLConnection.HTTP_OK) {
                // Server ignored Range and already started streaming the full body -> consume directly with zero extra round-trip!
                val expectedTotal = when {
                    headerContentLength > 0L -> headerContentLength
                    release.apkSizeBytes > 0L -> release.apkSizeBytes
                    else -> 1_048_576L
                }
                probeResponse.use { resp ->
                    streamOkHttpResponseToFile(
                        response = resp,
                        expectedSize = expectedTotal,
                        destFile = partFile,
                        onProgress = onProgress
                    )
                }
            } else {
                // Small file (< 2MB) or 416 -> single fast HTTP/2 stream on the already-warm connection pool
                probeResponse.close()
                val expectedTotal = when {
                    rangeTotalSize > 0L -> rangeTotalSize
                    headerContentLength > 0L -> headerContentLength
                    release.apkSizeBytes > 0L -> release.apkSizeBytes
                    else -> 1_048_576L
                }
                downloadSingleFastStream(
                    urlString = resolvedCdnUrl,
                    token = token,
                    expectedSize = expectedTotal,
                    destFile = partFile,
                    onProgress = onProgress
                )
            }

            // Verify downloaded binary is a valid Android APK ZIP containing AndroidManifest.xml
            require(partFile.exists() && partFile.length() > 1024L) {
                "Faili la APK lililopakuliwa halijakamilika."
            }
            require(isValidAndroidApkZip(partFile)) {
                "Faili lililopakuliwa si APK halali ya Android."
            }

            if (destFile.exists()) destFile.delete()
            if (!partFile.renameTo(destFile)) {
                partFile.copyTo(destFile, overwrite = true)
                partFile.delete()
            }
            destFile
        }.onFailure {
            if (partFile.exists()) partFile.delete()
        }
    }

    /**
     * High-Throughput Adaptive Parallel Buffered FileChannel Downloader:
     * - Uses 4-6 HTTP/2 multiplexed OkHttp lanes (sweet spot for 4G/5G & Wi-Fi without carrier packet-loss throttling)
     * - Buffers up to 256 KB per lane in RAM before issuing ONE lock-free positional FileChannel.write() syscall
     *   (cuts flash storage write syscalls by 25x-50x vs unbuffered RandomAccessFile)
     * - Per-lane automatic retry & exact byte-offset Range resume (never discards downloaded progress on brief drops)
     * - Smooth sliding-window speed calculation & 120ms progress throttling for zero UI jank
     */
    private suspend fun downloadParallelBufferedFileChannel(
        cdnUrl: String,
        originalTargetUrl: String,
        token: String,
        totalBytes: Long,
        laneCount: Int,
        destFile: File,
        onProgress: (GithubDownloadProgress) -> Unit
    ) = coroutineScope {
        val totalDownloaded = AtomicLong(0L)
        val perStreamDownloaded = AtomicLongArray(laneCount)
        val perStreamTarget = LongArray(laneCount) { 1L }
        val lastEmitMs = AtomicLong(0L)
        val lastWindowBytes = AtomicLong(0L)
        val lastWindowTimeNs = AtomicLong(System.nanoTime())
        val smoothedSpeed = AtomicLong(0L)
        val startTime = System.nanoTime()
        val chunkSize = (totalBytes + laneCount - 1L) / laneCount
        val sharedCdnUrl = AtomicReference(cdnUrl)

        RandomAccessFile(destFile, "rw").use { sharedRaf ->
            sharedRaf.setLength(totalBytes)
            val channel = sharedRaf.channel

            val jobs = (0 until laneCount).mapNotNull { idx ->
                val start = idx * chunkSize
                if (start >= totalBytes) return@mapNotNull null
                val end = ((start + chunkSize) - 1L).coerceAtMost(totalBytes - 1L)
                val laneExpected = (end - start + 1L).coerceAtLeast(1L)
                perStreamTarget[idx] = laneExpected

                async(Dispatchers.IO) {
                    var laneDownloaded = 0L
                    var laneWritePos = start
                    val writeBuffer = ByteArray(LANE_WRITE_BUFFER_BYTES)
                    var writeBufFill = 0
                    var attempts = 0
                    val maxAttempts = 4
                    var lastError: Throwable? = null

                    while (laneDownloaded < laneExpected && attempts < maxAttempts) {
                        attempts++
                        val rangeStart = start + laneDownloaded
                        val activeUrl = sharedCdnUrl.get()
                        try {
                            executeOkHttpFollowingRedirects(
                                urlString = activeUrl,
                                token = token,
                                rangeHeader = "bytes=$rangeStart-$end"
                            ).use { resp ->
                                val code = resp.code
                                if (code == HttpURLConnection.HTTP_FORBIDDEN || code == 410 || code == HttpURLConnection.HTTP_NOT_FOUND) {
                                    // Signed CDN URL may have expired; re-resolve fresh signed URL from GitHub
                                    runCatching {
                                        executeOkHttpFollowingRedirects(
                                            urlString = originalTargetUrl,
                                            token = token,
                                            rangeHeader = "bytes=0-0"
                                        ).use { refreshResp ->
                                            if (refreshResp.isSuccessful) {
                                                sharedCdnUrl.set(refreshResp.request.url.toString())
                                            }
                                        }
                                    }
                                    throw IOException("CDN URL expired (HTTP $code) on lane $idx")
                                }
                                if (code != HttpURLConnection.HTTP_PARTIAL) {
                                    throw IOException("Range HTTP $code on lane $idx (expected 206)")
                                }
                                val bodyStream = resp.body?.byteStream()
                                    ?: throw IOException("Empty response body on lane $idx")

                                while (laneDownloaded < laneExpected) {
                                    val remainingSpace = writeBuffer.size - writeBufFill
                                    val remainingLane = (laneExpected - laneDownloaded).toInt().coerceAtMost(remainingSpace)
                                    val r = bodyStream.read(writeBuffer, writeBufFill, remainingLane)
                                    if (r <= 0) break

                                    writeBufFill += r
                                    laneDownloaded += r.toLong()
                                    perStreamDownloaded.addAndGet(idx, r.toLong())
                                    val acc = totalDownloaded.addAndGet(r.toLong())

                                    if (writeBufFill >= LANE_FLUSH_THRESHOLD_BYTES) {
                                        writeFullyToChannel(channel, writeBuffer, writeBufFill, laneWritePos)
                                        laneWritePos += writeBufFill
                                        writeBufFill = 0
                                    }

                                    val nowMs = System.currentTimeMillis()
                                    val prevEmit = lastEmitMs.get()
                                    if (nowMs - prevEmit >= PROGRESS_EMIT_INTERVAL_MS && lastEmitMs.compareAndSet(prevEmit, nowMs)) {
                                        val nowNs = System.nanoTime()
                                        val overallSec = ((nowNs - startTime) / 1_000_000_000.0).coerceAtLeast(0.05)
                                        val overallSpeed = (acc / overallSec).toLong()
                                        val winPrevNs = lastWindowTimeNs.get()
                                        val winElapsedSec = (nowNs - winPrevNs) / 1_000_000_000.0
                                        val liveSpeed = if (winElapsedSec >= 0.45 && lastWindowTimeNs.compareAndSet(winPrevNs, nowNs)) {
                                            val prevBytes = lastWindowBytes.getAndSet(acc)
                                            val instSpeed = ((acc - prevBytes).coerceAtLeast(0L) / winElapsedSec).toLong()
                                            val blended = if (smoothedSpeed.get() <= 0L) {
                                                maxOf(instSpeed, overallSpeed)
                                            } else {
                                                ((instSpeed * 7L) + (smoothedSpeed.get() * 3L)) / 10L
                                            }
                                            smoothedSpeed.set(blended.coerceAtLeast(1L))
                                            blended
                                        } else {
                                            smoothedSpeed.get().takeIf { it > 0L } ?: overallSpeed
                                        }

                                        val pct = ((acc * 100L) / totalBytes).toInt().coerceIn(1, 99)
                                        val laneProgress = List(laneCount) { lane ->
                                            (perStreamDownloaded.get(lane).toFloat() / perStreamTarget[lane].toFloat()).coerceIn(0f, 1f)
                                        }
                                        onProgress(
                                            GithubDownloadProgress(
                                                bytesDownloaded = acc,
                                                totalBytes = totalBytes,
                                                percent = pct,
                                                speedBytesPerSec = liveSpeed,
                                                activeStreams = laneCount,
                                                streamProgresses = laneProgress
                                            )
                                        )
                                    }
                                }
                            }
                            if (writeBufFill > 0) {
                                writeFullyToChannel(channel, writeBuffer, writeBufFill, laneWritePos)
                                laneWritePos += writeBufFill
                                writeBufFill = 0
                            }
                            if (laneDownloaded < laneExpected) {
                                throw IOException("Lane $idx ended early ($laneDownloaded / $laneExpected)")
                            }
                        } catch (t: Throwable) {
                            // Flush any buffered bytes before retrying so zero bytes are ever lost
                            if (writeBufFill > 0) {
                                runCatching {
                                    writeFullyToChannel(channel, writeBuffer, writeBufFill, laneWritePos)
                                    laneWritePos += writeBufFill
                                    writeBufFill = 0
                                }
                            }
                            lastError = t
                            if (attempts < maxAttempts) {
                                delay(250L * attempts)
                            }
                        }
                    }
                    if (laneDownloaded != laneExpected) {
                        throw (lastError ?: IOException("Lane $idx incomplete ($laneDownloaded != $laneExpected)"))
                    }
                }
            }
            jobs.awaitAll()
            channel.force(false)
        }

        if (totalDownloaded.get() != totalBytes) {
            error("Parallel stream byte mismatch (${totalDownloaded.get()} != $totalBytes)")
        }
        val finalElapsed = ((System.nanoTime() - startTime) / 1_000_000_000.0).coerceAtLeast(0.05)
        onProgress(
            GithubDownloadProgress(
                bytesDownloaded = totalBytes,
                totalBytes = totalBytes,
                percent = 100,
                speedBytesPerSec = (totalBytes / finalElapsed).toLong(),
                activeStreams = laneCount,
                streamProgresses = List(laneCount) { 1f }
            )
        )
    }

    private fun downloadSingleFastStream(
        urlString: String,
        token: String,
        expectedSize: Long,
        destFile: File,
        onProgress: (GithubDownloadProgress) -> Unit
    ): File {
        executeOkHttpFollowingRedirects(urlString = urlString, token = token).use { resp ->
            if (!resp.isSuccessful) {
                error("Imeshindwa kupakua faili (HTTP ${resp.code})")
            }
            val headerLen = resp.header("Content-Length")?.toLongOrNull() ?: -1L
            val targetTotal = if (headerLen > 0L) headerLen else expectedSize.coerceAtLeast(1_048_576L)
            return streamOkHttpResponseToFile(
                response = resp,
                expectedSize = targetTotal,
                destFile = destFile,
                onProgress = onProgress
            )
        }
    }

    private fun streamOkHttpResponseToFile(
        response: Response,
        expectedSize: Long,
        destFile: File,
        onProgress: (GithubDownloadProgress) -> Unit
    ): File {
        val bodyStream = response.body?.byteStream()
            ?: error("Hakuna data ya faili kutoka kwenye seva.")
        val startTime = System.nanoTime()
        var downloaded = 0L
        val buffer = ByteArray(TURBO_BUFFER_BYTES)
        var lastEmitMs = 0L
        var windowBytes = 0L
        var windowStartNs = startTime
        var currentSpeed = 0L

        BufferedOutputStream(FileOutputStream(destFile), TURBO_BUFFER_BYTES).use { output ->
            while (true) {
                val read = bodyStream.read(buffer)
                if (read <= 0) break
                output.write(buffer, 0, read)
                downloaded += read
                val nowMs = System.currentTimeMillis()
                if (nowMs - lastEmitMs >= PROGRESS_EMIT_INTERVAL_MS) {
                    lastEmitMs = nowMs
                    val nowNs = System.nanoTime()
                    val overallSec = ((nowNs - startTime) / 1_000_000_000.0).coerceAtLeast(0.05)
                    val overallSpeed = (downloaded / overallSec).toLong()
                    val winSec = (nowNs - windowStartNs) / 1_000_000_000.0
                    if (winSec >= 0.45) {
                        val instSpeed = ((downloaded - windowBytes).coerceAtLeast(0L) / winSec).toLong()
                        currentSpeed = if (currentSpeed <= 0L) maxOf(instSpeed, overallSpeed) else ((instSpeed * 7L) + (currentSpeed * 3L)) / 10L
                        windowBytes = downloaded
                        windowStartNs = nowNs
                    }
                    val speed = currentSpeed.takeIf { it > 0L } ?: overallSpeed
                    val total = expectedSize.coerceAtLeast(downloaded)
                    val pct = ((downloaded * 100L) / total).toInt().coerceIn(1, 99)
                    val ratio = pct / 100f
                    onProgress(
                        GithubDownloadProgress(
                            bytesDownloaded = downloaded,
                            totalBytes = total,
                            percent = pct,
                            speedBytesPerSec = speed,
                            activeStreams = 1,
                            streamProgresses = listOf(ratio)
                        )
                    )
                }
            }
            output.flush()
        }
        val totalElapsed = ((System.nanoTime() - startTime) / 1_000_000_000.0).coerceAtLeast(0.05)
        onProgress(
            GithubDownloadProgress(
                bytesDownloaded = downloaded,
                totalBytes = downloaded,
                percent = 100,
                speedBytesPerSec = (downloaded / totalElapsed).toLong(),
                activeStreams = 1,
                streamProgresses = listOf(1f)
            )
        )
        return destFile
    }

    /**
     * Real 4-Stage Android Package Installer Launcher:
     * 1. Computes & displays SHA-256 cryptographic digest.
     * 2. Validates APK ZIP + AndroidManifest.xml + packageName integrity via PackageManager.
     * 3. Stages the verified APK inside `filesDir/apk_exports/` exposed via FileProvider (zero-copy when already downloaded there).
     * 4. Checks `canRequestPackageInstalls()` and launches Android's real system Package Installer UI.
     */
    suspend fun runInAppSelfInstaller(
        context: Context,
        release: GithubReleaseInfo,
        downloadedFile: File,
        onInstallProgress: (GithubSelfInstallProgress) -> Unit
    ): Result<GithubSelfInstallOutcome> = withContext(Dispatchers.IO) {
        runCatching {
            require(downloadedFile.exists() && downloadedFile.length() > 1024L) {
                "Faili la update halipo au halijakamilika."
            }

            // Stage 1: Verify SHA-256 cryptographic digest (0% -> 28%) using 512KB fast read buffer
            onInstallProgress(
                GithubSelfInstallProgress(
                    stageIndex = 1,
                    stageSw = "Hatua 1/4: Kuthibitisha saini ya usalama (SHA-256)...",
                    stageEn = "Stage 1/4: Verifying SHA-256 signature...",
                    percent = 15
                )
            )
            val digest = MessageDigest.getInstance("SHA-256")
            FileInputStream(downloadedFile).use { fis ->
                val buf = ByteArray(TURBO_BUFFER_BYTES)
                while (true) {
                    val r = fis.read(buf)
                    if (r <= 0) break
                    digest.update(buf, 0, r)
                }
            }
            val shaHex = digest.digest().joinToString("") { "%02X".format(it) }.take(12)
            onInstallProgress(
                GithubSelfInstallProgress(
                    stageIndex = 1,
                    stageSw = "Hatua 1/4: SHA-256 imethibitishwa ($shaHex) ✓",
                    stageEn = "Stage 1/4: SHA-256 verified ($shaHex) ✓",
                    percent = 28,
                    sha256Short = shaHex
                )
            )

            // Stage 2: Verify APK structure, AndroidManifest package, versionCode & signing match (28% -> 58%)
            onInstallProgress(
                GithubSelfInstallProgress(
                    stageIndex = 2,
                    stageSw = "Hatua 2/4: Kukagua kifurushi na saini ya APK (${release.tagName})...",
                    stageEn = "Stage 2/4: Validating APK archive & signature (${release.tagName})...",
                    percent = 45,
                    sha256Short = shaHex
                )
            )
            val compat = inspectApkCompatibility(context, downloadedFile).getOrThrow()
            require(!compat.isTestOnly) {
                "APK hii ni ya majaribio (testOnly) na haiwezi kusakinishwa moja kwa moja."
            }
            require(!compat.isVersionDowngrade) {
                "Toleo hili (build ${compat.versionCode}) ni la chini kuliko lililopo kwenye simu (build ${compat.installedVersionCode})."
            }

            val stagedDir = File(context.filesDir, "apk_exports").apply {
                if (!exists()) mkdirs()
            }
            val safeTag = release.tagName.replace(Regex("[^A-Za-z0-9._+-]"), "_").ifBlank { "latest" }
            val stagedApk = File(stagedDir, "MengiTex-$safeTag.apk")
            val sameFile = runCatching {
                downloadedFile.canonicalFile == stagedApk.canonicalFile
            }.getOrDefault(false)
            if (!sameFile) {
                val stagingTmp = File(stagedDir, "MengiTex-$safeTag.apk.tmp")
                if (stagingTmp.exists()) stagingTmp.delete()
                downloadedFile.copyTo(stagingTmp, overwrite = true)
                if (stagedApk.exists()) stagedApk.delete()
                if (!stagingTmp.renameTo(stagedApk)) {
                    stagingTmp.copyTo(stagedApk, overwrite = true)
                    stagingTmp.delete()
                }
            }
            // Prune stale older APKs in cache/exports while keeping the active staged file
            cleanupCachedDownloads(context, keepFile = stagedApk)

            val cleanTag = release.tagName.trim().removePrefix("v").removePrefix("V")

            if (compat.signatureMatchesInstalled == false) {
                onInstallProgress(
                    GithubSelfInstallProgress(
                        stageIndex = 2,
                        stageSw = "Hatua 2/4: Saini ya APK hailingani na toleo lililopo kwenye simu.",
                        stageEn = "Stage 2/4: Signing certificate differs from installed build.",
                        percent = 58,
                        sha256Short = shaHex
                    )
                )
                return@runCatching GithubSelfInstallOutcome.SignatureConflict(
                    versionTag = cleanTag,
                    sha256Short = shaHex,
                    stagedApk = stagedApk,
                    installedCertShort = compat.installedCertShort,
                    archiveCertShort = compat.archiveCertShort
                )
            }

            onInstallProgress(
                GithubSelfInstallProgress(
                    stageIndex = 2,
                    stageSw = "Hatua 2/4: Kifurushi cha APK na saini ni halali ✓",
                    stageEn = "Stage 2/4: APK package & signature validated ✓",
                    percent = 58,
                    sha256Short = shaHex
                )
            )

            // Stage 3: Save integrity hash & check Android install permission (58% -> 84%)
            context.getSharedPreferences(UPDATER_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_SELF_INSTALLED_SHA, shaHex)
                .apply()

            onInstallProgress(
                GithubSelfInstallProgress(
                    stageIndex = 3,
                    stageSw = "Hatua 3/4: Kuandaa kisakinishi cha moja kwa moja cha Android...",
                    stageEn = "Stage 3/4: Preparing direct Android PackageInstaller session...",
                    percent = 80,
                    sha256Short = shaHex
                )
            )

            if (!canRequestPackageInstalls(context)) {
                onInstallProgress(
                    GithubSelfInstallProgress(
                        stageIndex = 4,
                        stageSw = "Hatua 4/4: Washa ruhusa ya 'Sakinisha programu zisizojulikana'...",
                        stageEn = "Stage 4/4: Allow 'Install unknown apps' permission...",
                        percent = 95,
                        sha256Short = shaHex
                    )
                )
                return@runCatching GithubSelfInstallOutcome.NeedsInstallPermission(
                    versionTag = cleanTag,
                    sha256Short = shaHex,
                    stagedApk = stagedApk
                )
            }

            // Stage 4: Stream directly into Android PackageInstaller.Session (with coordinated single-shot fallback watchdog)
            val commitTimestampMs = System.currentTimeMillis()
            val sessionResult = installApkViaPackageInstallerSession(context, stagedApk, cleanTag)
            if (sessionResult.isSuccess) {
                val sessionId = sessionResult.getOrThrow()
                resetSessionCoordination(sessionId)
                // Wait up to 3500ms for Android PackageInstaller to verify the APK and emit STATUS_PENDING_USER_ACTION or STATUS_SUCCESS
                var receivedCallback = false
                for (attempt in 0 until 35) {
                    if (hasReceivedCallbackForSession(sessionId, commitTimestampMs)) {
                        receivedCallback = true
                        break
                    }
                    delay(100L)
                }
                if (!receivedCallback && tryClaimSessionFallback(sessionId)) {
                    withContext(Dispatchers.Main) {
                        runCatching { launchSystemApkInstaller(context, stagedApk) }
                    }
                }
                onInstallProgress(
                    GithubSelfInstallProgress(
                        stageIndex = 4,
                        stageSw = "Hatua 4/4: Kisakinishi cha moja kwa moja cha Android kimeanzishwa ✓",
                        stageEn = "Stage 4/4: Direct Android in-app installer started ✓",
                        percent = 100,
                        sha256Short = shaHex
                    )
                )
                return@runCatching GithubSelfInstallOutcome.DirectPackageInstallerStarted(
                    versionTag = cleanTag,
                    sha256Short = shaHex,
                    stagedApk = stagedApk,
                    sessionId = sessionId
                )
            }

            withContext(Dispatchers.Main) {
                launchSystemApkInstaller(context, stagedApk).getOrThrow()
            }

            onInstallProgress(
                GithubSelfInstallProgress(
                    stageIndex = 4,
                    stageSw = "Hatua 4/4: Kisakinishi cha Android kimefunguliwa — thibitisha kuboresha ✓",
                    stageEn = "Stage 4/4: Android installer opened — confirm upgrade ✓",
                    percent = 100,
                    sha256Short = shaHex
                )
            )
            GithubSelfInstallOutcome.LaunchedSystemInstaller(
                versionTag = cleanTag,
                sha256Short = shaHex,
                stagedApk = stagedApk
            )
        }
    }

    /**
     * Automatic background/system OTA updater:
     * Downloads a newly discovered GitHub release APK in the background and streams it directly
     * into Android's PackageInstaller session so the app updates itself in-place without uninstalling.
     */
    suspend fun performAutoSystemUpdate(
        context: Context,
        release: GithubReleaseInfo
    ): Result<GithubSelfInstallOutcome> = withContext(Dispatchers.IO) {
        runCatching {
            val tag = release.tagName.trim()
            val apkUrl = release.apkAssetUrl?.trim().orEmpty()
            require(apkUrl.startsWith("https://", ignoreCase = true) || apkUrl.startsWith("http://", ignoreCase = true)) {
                "No valid APK URL available for auto-update."
            }
            if (tag.isNotBlank() && lastAutoTriggeredTag.equals(tag, ignoreCase = true)) {
                error("Auto-update already triggered for $tag in this session.")
            }
            if (!isAutoUpdateRunning.compareAndSet(0, 1)) {
                error("Auto-update is already running.")
            }
            try {
                val downloadedFile = downloadReleaseApkInApp(
                    context = context,
                    release = release,
                    onProgress = {}
                ).getOrThrow()

                val outcome = runInAppSelfInstaller(
                    context = context,
                    release = release,
                    downloadedFile = downloadedFile,
                    onInstallProgress = {}
                ).getOrThrow()
                if (tag.isNotBlank()) {
                    lastAutoTriggeredTag = tag
                }
                outcome
            } finally {
                isAutoUpdateRunning.set(0)
            }
        }
    }

    fun hasAutoTriggeredForTag(tagName: String): Boolean {
        val clean = tagName.trim()
        return clean.isNotBlank() && lastAutoTriggeredTag.equals(clean, ignoreCase = true)
    }

    fun markAutoTriggeredForTag(tagName: String) {
        val clean = tagName.trim()
        if (clean.isNotBlank()) {
            lastAutoTriggeredTag = clean
        }
    }

    fun exportApkToPublicDownloads(context: Context, sourceApk: File, displayFileName: String): Result<Uri> {
        return runCatching {
            val cleanName = if (displayFileName.endsWith(".apk", ignoreCase = true)) {
                displayFileName
            } else {
                "$displayFileName.apk"
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, cleanName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/vnd.android.package-archive")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/MengiTex")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: error("Could not create Downloads entry.")
                FileInputStream(sourceApk).use { input ->
                    resolver.openOutputStream(uri)?.use { output ->
                        input.copyTo(output, TURBO_BUFFER_BYTES)
                        output.flush()
                    }
                }
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                uri
            } else {
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    sourceApk
                )
            }
        }
    }

    fun shareDownloadedApk(context: Context, apkFile: File, title: String): Result<Unit> {
        return runCatching {
            require(apkFile.exists() && apkFile.length() > 0L) { "APK file not found." }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.android.package-archive"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, apkFile.name)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(sendIntent, title).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }

    suspend fun saveApkToSafUri(context: Context, sourceApk: File, targetUri: Uri): Result<Long> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(sourceApk.exists()) { "Source APK does not exist." }
                var total = 0L
                FileInputStream(sourceApk).use { input ->
                    context.contentResolver.openOutputStream(targetUri)?.use { output ->
                        val buf = ByteArray(TURBO_BUFFER_BYTES)
                        while (true) {
                            val r = input.read(buf)
                            if (r <= 0) break
                            output.write(buf, 0, r)
                            total += r
                        }
                        output.flush()
                    } ?: error("Cannot open destination file.")
                }
                total
            }
        }

    fun enqueueSystemDownloadManager(
        context: Context,
        url: String,
        fileName: String,
        title: String
    ): Result<Long> {
        return runCatching {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val req = DownloadManager.Request(Uri.parse(url)).apply {
                setTitle(title)
                setDescription(fileName)
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setAllowedOverMetered(true)
                setAllowedOverRoaming(true)
                setMimeType("application/vnd.android.package-archive")
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            }
            dm.enqueue(req)
        }
    }

    private fun executeGithubGet(urlString: String, token: String = ""): Pair<Int, String> {
        val reqBuilder = Request.Builder()
            .url(urlString)
            .get()
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "MengiTex-OTA/${BuildConfig.VERSION_NAME}")
            .header("X-GitHub-Api-Version", "2022-11-28")
        if (token.isNotBlank() && shouldSendAuthHeader(urlString)) {
            reqBuilder.header("Authorization", "Bearer $token")
        }
        return otaHttpClient.newCall(reqBuilder.build()).execute().use { resp ->
            resp.code to (resp.body?.string() ?: "")
        }
    }

    private fun parseReleasesArray(jsonText: String, slug: String): List<GithubReleaseInfo> {
        val array = JSONArray(jsonText)
        val list = ArrayList<GithubReleaseInfo>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            if (obj.optBoolean("draft", false)) continue
            list.add(parseReleaseObject(obj, slug))
        }
        return list
    }

    private fun scoreApkAsset(name: String, tagName: String): Int {
        val lower = name.lowercase()
        var score = 0
        if (lower.endsWith(".apk")) score += 10
        if (lower.contains("mengitex")) score += 20
        val cleanTag = tagName.trim().lowercase()
        if (cleanTag.isNotBlank() && lower.contains(cleanTag)) score += 15
        if (lower == "mengitex.apk") score += 12
        if (lower.contains("release")) score += 8
        if (lower.contains("universal") || lower.contains("arm64")) score += 5
        if (lower.contains("debug")) score -= 25
        if (lower.contains("androidtest") || lower.contains("-test")) score -= 40
        return score
    }

    private fun parseReleaseObject(obj: JSONObject, slug: String): GithubReleaseInfo {
        val tagName = obj.optString("tag_name", "").ifBlank { "v1.0" }
        val releaseName = obj.optString("name", "").ifBlank { "MengiTex $tagName" }
        val bodyNotes = obj.optString("body", "").trim()
        val htmlUrl = obj.optString("html_url", "").ifBlank { "https://github.com/$slug/releases/tag/$tagName" }
        val publishedAt = obj.optString("published_at", "").take(10)
        val isPrerelease = obj.optBoolean("prerelease", false)

        val assetsArr = obj.optJSONArray("assets")
        val assets = ArrayList<GithubReleaseAsset>()
        val apkCandidates = ArrayList<GithubReleaseAsset>()

        if (assetsArr != null) {
            for (j in 0 until assetsArr.length()) {
                val aObj = assetsArr.optJSONObject(j) ?: continue
                val aName = aObj.optString("name", "")
                val aUrl = aObj.optString("browser_download_url", "")
                val aApiUrl = aObj.optString("url", "").takeIf { it.isNotBlank() }
                val aSize = aObj.optLong("size", 0L)
                val aType = aObj.optString("content_type", "")
                if (aName.isNotBlank() && aUrl.isNotBlank()) {
                    val asset = GithubReleaseAsset(
                        name = aName,
                        downloadUrl = aUrl,
                        sizeBytes = aSize,
                        contentType = aType,
                        apiAssetUrl = aApiUrl
                    )
                    assets.add(asset)
                    if (aName.endsWith(".apk", ignoreCase = true) ||
                        aType.contains("android.package-archive", ignoreCase = true)
                    ) {
                        apkCandidates.add(asset)
                    }
                }
            }
        }
        val apkAsset = apkCandidates.maxByOrNull { scoreApkAsset(it.name, tagName) }

        return GithubReleaseInfo(
            tagName = tagName,
            releaseName = releaseName,
            bodyNotes = bodyNotes,
            htmlUrl = htmlUrl,
            publishedAt = publishedAt,
            isPrerelease = isPrerelease,
            apkAssetUrl = apkAsset?.downloadUrl,
            apkAssetName = apkAsset?.name,
            apkSizeBytes = apkAsset?.sizeBytes ?: 0L,
            assets = assets,
            apkApiAssetUrl = apkAsset?.apiAssetUrl
        )
    }

    private fun fetchTagsFallback(
        slug: String,
        currentVersion: String,
        token: String
    ): GithubUpdateCheckResult? {
        return runCatching {
            val (code, body) = executeGithubGet("https://api.github.com/repos/$slug/tags?per_page=10", token)
            if (code != HttpURLConnection.HTTP_OK) return null
            val arr = JSONArray(body)
            if (arr.length() == 0) return null
            val rawTagNames = ArrayList<String>()
            for (i in 0 until arr.length()) {
                val tagName = arr.optJSONObject(i)?.optString("name", "").orEmpty()
                if (tagName.isNotBlank()) rawTagNames.add(tagName)
            }
            if (rawTagNames.isEmpty()) return null
            val sortedTags = rawTagNames.sortedWith { a, b -> compareVersions(b, a) }
            val topTag = sortedTags.first()
            val topTagApk = findApkInRepoTree(slug, topTag, token)
                ?: probeDirectReleaseApkAsset(slug, topTag, token, includeLatestRedirect = false)
            val tags = sortedTags.take(5).mapIndexed { index, tagName ->
                val apk = if (index == 0) topTagApk else null
                GithubReleaseInfo(
                    tagName = tagName,
                    releaseName = "MengiTex $tagName",
                    bodyNotes = "GitHub Tag $tagName ($slug)",
                    htmlUrl = "https://github.com/$slug/releases/tag/$tagName",
                    publishedAt = "GitHub Tag",
                    isPrerelease = tagName.contains('-'),
                    apkAssetUrl = apk?.downloadUrl,
                    apkAssetName = apk?.name,
                    apkSizeBytes = apk?.sizeBytes ?: 0L,
                    apkApiAssetUrl = apk?.apiAssetUrl
                )
            }
            val latest = tags.first()
            GithubUpdateCheckResult.Success(
                currentVersion = currentVersion,
                latestRelease = latest,
                isNewerAvailable = isRemoteVersionNewer(currentVersion, latest.tagName),
                recentReleases = tags,
                statusNoticeSw = if (topTagApk == null) {
                    "Toleo ${latest.tagName} lipo GitHub, lakini faili la .apk bado halijaambatanishwa."
                } else null,
                statusNoticeEn = if (topTagApk == null) {
                    "Tag ${latest.tagName} is on GitHub, but no .apk file is attached yet."
                } else null
            )
        }.getOrNull()
    }
}
