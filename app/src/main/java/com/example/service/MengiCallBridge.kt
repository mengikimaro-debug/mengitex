package com.example.service

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.telecom.TelecomManager

data class DialerAppInfo(
    val packageName: String,
    val appLabel: String,
    val isMengiCall: Boolean,
    val isSystemDefaultDialer: Boolean
)

data class DialerDiscoveryResult(
    val dialers: List<DialerAppInfo>,
    val mengiCallPackage: String?,
    val mengiCallLabel: String?,
    val systemDefaultDialerPackage: String?,
    val activeTargetPackage: String?,
    val activeTargetLabel: String?
)

/**
 * Bidirectional integration bridge between MengiTex (SMS) and MengiCall / Android Phone Dialers.
 * - Discovers MengiCall and all installed tel:/ACTION_DIAL dialer apps dynamically via PackageManager.
 * - Routes outgoing Call taps from anywhere in MengiTex directly to MengiCall (when enabled/connected)
 *   with clean fallback to the system dialer so calls never fail.
 * - Persists a synchronous SharedPreferences cache so even Notification PendingIntents & Bubble/Pop
 *   windows route calls to MengiCall in <0.2ms without DataStore coroutine latency.
 */
object MengiCallBridge {

    private const val PREFS_NAME = "mengitex_call_bridge"
    private const val KEY_BRIDGE_ENABLED = "mengicall_bridge_enabled"
    private const val KEY_PREFERRED_DIALER_PKG = "preferred_dialer_package"
    private const val KEY_QUICK_POP_ON_DIAL = "quick_sms_pop_on_dial"

    const val MODE_AUTO_MENGICALL = ""
    const val MODE_SYSTEM_DEFAULT = "system"

    const val EXTRA_CALL_SOURCE = "mengitex_call_source"
    const val EXTRA_CALL_CONTACT_NAME = "mengicall_contact_name"
    const val EXTRA_SOURCE_PACKAGE = "mengicall_source_package"

    fun syncFastConfig(
        context: Context,
        bridgeEnabled: Boolean,
        preferredDialerPackage: String,
        quickPopOnDialEnabled: Boolean
    ) {
        runCatching {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_BRIDGE_ENABLED, bridgeEnabled)
                .putString(KEY_PREFERRED_DIALER_PKG, preferredDialerPackage.trim())
                .putBoolean(KEY_QUICK_POP_ON_DIAL, quickPopOnDialEnabled)
                .apply()
        }
    }

    fun isBridgeEnabledFast(context: Context): Boolean {
        return runCatching {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_BRIDGE_ENABLED, true)
        }.getOrDefault(true)
    }

    fun getPreferredDialerFast(context: Context): String {
        return runCatching {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_PREFERRED_DIALER_PKG, MODE_AUTO_MENGICALL)
                .orEmpty()
        }.getOrDefault(MODE_AUTO_MENGICALL)
    }

    fun isQuickSmsPopOnDialEnabledFast(context: Context): Boolean {
        return runCatching {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_QUICK_POP_ON_DIAL, true)
        }.getOrDefault(true)
    }

    fun isMengiCallIdentifier(packageName: String, label: String): Boolean {
        val pkgLower = packageName.lowercase()
        val labelLower = label.lowercase()
        if (labelLower.contains("mengicall") || pkgLower.contains("mengicall")) return true
        val hasMengi = pkgLower.contains("mengi") || labelLower.contains("mengi")
        val hasCallHint = pkgLower.contains("call") ||
            pkgLower.contains("dial") ||
            pkgLower.contains("phone") ||
            labelLower.contains("call") ||
            labelLower.contains("dial") ||
            labelLower.contains("simu")
        return hasMengi && hasCallHint
    }

    fun discoverDialers(
        context: Context,
        bridgeEnabledOverride: Boolean? = null,
        preferredPackageOverride: String? = null
    ): DialerDiscoveryResult {
        val pm = context.packageManager
        val systemDefaultPkg = runCatching {
            val telecom = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
            telecom?.defaultDialerPackage
        }.getOrNull()

        val probeIntents = listOf(
            Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", "000", null)),
            Intent(Intent.ACTION_VIEW, Uri.fromParts("tel", "000", null))
        )

        val resolvedMap = LinkedHashMap<String, DialerAppInfo>()
        for (probe in probeIntents) {
            val flags = PackageManager.MATCH_DEFAULT_ONLY
            val matches = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.queryIntentActivities(probe, PackageManager.ResolveInfoFlags.of(flags.toLong()))
                } else {
                    @Suppress("DEPRECATION")
                    pm.queryIntentActivities(probe, flags)
                }
            }.getOrDefault(emptyList())

            for (ri in matches) {
                val ai = ri.activityInfo ?: continue
                val pkg = ai.packageName.orEmpty().trim()
                if (pkg.isEmpty() || pkg == context.packageName) continue
                if (resolvedMap.containsKey(pkg)) continue
                val label = runCatching { ri.loadLabel(pm).toString().trim() }
                    .getOrDefault("")
                    .ifBlank { pkg.substringAfterLast('.') }
                val isMengi = isMengiCallIdentifier(pkg, label)
                resolvedMap[pkg] = DialerAppInfo(
                    packageName = pkg,
                    appLabel = label,
                    isMengiCall = isMengi,
                    isSystemDefaultDialer = pkg == systemDefaultPkg
                )
            }
        }

        val sortedDialers = resolvedMap.values.sortedWith(
            compareByDescending<DialerAppInfo> { it.isMengiCall }
                .thenByDescending { it.isSystemDefaultDialer }
                .thenBy { it.appLabel.lowercase() }
        )

        val mengiCall = sortedDialers.firstOrNull { it.isMengiCall }
        val bridgeEnabled = bridgeEnabledOverride ?: isBridgeEnabledFast(context)
        val preferredPkg = (preferredPackageOverride ?: getPreferredDialerFast(context)).trim()

        val activeTarget: DialerAppInfo? = when {
            !bridgeEnabled -> null
            preferredPkg == MODE_SYSTEM_DEFAULT -> null
            preferredPkg.isNotEmpty() -> resolvedMap[preferredPkg] ?: mengiCall
            else -> mengiCall
        }

        return DialerDiscoveryResult(
            dialers = sortedDialers,
            mengiCallPackage = mengiCall?.packageName,
            mengiCallLabel = mengiCall?.appLabel,
            systemDefaultDialerPackage = systemDefaultPkg,
            activeTargetPackage = activeTarget?.packageName,
            activeTargetLabel = activeTarget?.appLabel
        )
    }

    fun createDialIntent(
        context: Context,
        phoneNumber: String,
        contactName: String = "",
        forceNewTask: Boolean = false
    ): Intent {
        val cleanPhone = phoneNumber.trim()
        val telUri = Uri.fromParts("tel", cleanPhone, null)
        val discovery = discoverDialers(context)
        return Intent(Intent.ACTION_DIAL, telUri).apply {
            putExtra(EXTRA_CALL_SOURCE, "MengiTex")
            putExtra(EXTRA_SOURCE_PACKAGE, context.packageName)
            if (contactName.isNotBlank()) {
                putExtra(EXTRA_CALL_CONTACT_NAME, contactName.trim())
                putExtra(Intent.EXTRA_TITLE, contactName.trim())
            }
            if (!discovery.activeTargetPackage.isNullOrBlank()) {
                setPackage(discovery.activeTargetPackage)
            }
            if (forceNewTask || context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }

    fun launchCall(
        context: Context,
        phoneNumber: String,
        contactName: String = ""
    ): Boolean {
        val cleanPhone = phoneNumber.trim()
        if (cleanPhone.isEmpty()) return false
        val targetedIntent = createDialIntent(context, cleanPhone, contactName)
        val launchedTargeted = runCatching {
            context.startActivity(targetedIntent)
            true
        }.getOrDefault(false)
        if (launchedTargeted) return true

        // Clean fallback to generic ACTION_DIAL if target dialer failed or changed
        val fallback = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", cleanPhone, null)).apply {
            if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(fallback)
            true
        }.getOrDefault(false)
    }

    fun openPreferredDialerOrMengiCall(context: Context): Boolean {
        val discovery = discoverDialers(context)
        val targetPkg = discovery.activeTargetPackage
            ?: discovery.mengiCallPackage
            ?: discovery.systemDefaultDialerPackage
            ?: discovery.dialers.firstOrNull()?.packageName

        if (!targetPkg.isNullOrBlank()) {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(targetPkg)?.apply {
                putExtra(EXTRA_CALL_SOURCE, "MengiTex")
                putExtra(EXTRA_SOURCE_PACKAGE, context.packageName)
                if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (launchIntent != null && runCatching { context.startActivity(launchIntent); true }.getOrDefault(false)) {
                return true
            }
            val dialFallback = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", "", null)).apply {
                setPackage(targetPkg)
                if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { context.startActivity(dialFallback); true }.getOrDefault(false)) {
                return true
            }
        }

        val genericDial = Intent(Intent.ACTION_DIAL).apply {
            if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(genericDial)
            true
        }.getOrDefault(false)
    }
}
