package com.forbidad4tieba.hook.config

import com.forbidad4tieba.hook.config.AccountPreferences.KEY_RESTRICTED_FEATURES_UNLOCKED
import android.content.Context
import android.content.SharedPreferences

object RemoteEnvironmentState {
    private const val KEY_REMOTE_RESTRICTED_FEATURES_LOCK_ACTIVE = "remote_restricted_features_lock_active"

    @Volatile internal var restrictedFeatureUnlockBlockedByRemote: Boolean = false

    @Suppress("UNUSED_PARAMETER")
    internal fun initialize(context: Context, localPrefs: SharedPreferences) {
        // [FA4TB-PATCH] 解锁：忽略远端锁，且不回写用户 pref
        restrictedFeatureUnlockBlockedByRemote = false
    }

    // [FA4TB-PATCH] 解锁：恒为已解锁，不再读用户 pref
    @Suppress("UNUSED_PARAMETER")
    fun isRestrictedFeaturesUnlocked(context: Context): Boolean {
        return true
    }

    fun setRestrictedFeaturesUnlocked(context: Context, unlocked: Boolean) {
        val p = ConfigManager.getPrefs(context)
        val finalUnlocked = unlocked && !isRestrictedFeatureUnlockBlocked(context)
        p.edit()
            .putBoolean(KEY_RESTRICTED_FEATURES_UNLOCKED, finalUnlocked)
            .apply()
    }

    // [FA4TB-PATCH] 解锁：恒不锁定
    @Suppress("UNUSED_PARAMETER")
    fun isRestrictedFeatureUnlockBlocked(context: Context): Boolean {
        return false
    }

    @Suppress("UNUSED_PARAMETER")
    fun applyRemoteEnvironmentControls(
        context: Context,
        lockHiddenFeatures: Boolean,
    ) {
        val appCtx = context.applicationContext ?: context
        ConfigManager.getModuleStatePrefs(appCtx).edit()
            // [FA4TB-PATCH] 解锁：远端锁一律不落盘
            .putBoolean(KEY_REMOTE_RESTRICTED_FEATURES_LOCK_ACTIVE, false)
            .apply()

        // [FA4TB-PATCH] 解锁：远端锁一律不生效
        restrictedFeatureUnlockBlockedByRemote = false
        ConfigManager.refreshRuntimeSettings(appCtx)
    }

    internal val REMOTE_RESTRICTED_FEATURES_LOCK_ACTIVE = BooleanPreference(
        KEY_REMOTE_RESTRICTED_FEATURES_LOCK_ACTIVE, false, PreferenceUse.MODULE_STATE, null,
    )

    internal val preferences: List<Preference<*>> = listOf(
        REMOTE_RESTRICTED_FEATURES_LOCK_ACTIVE,
    )

}
