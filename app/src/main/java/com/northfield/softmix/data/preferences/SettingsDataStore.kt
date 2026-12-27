package com.northfield.softmix.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.softMixDataStore: DataStore<Preferences> by preferencesDataStore(name = "softmix_settings")

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

data class SoftMixPreferences(
    val sourceShPercent: Double = 12.5,
    val shCostPerGal: Double = 4.25,
    val surfactantCostPerGal: Double = 32.0,
    val useDynamicColor: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val companyName: String = "Northfield Exterior Wash",
    val companyPhone: String = "",
    val debugProPreview: Boolean = false,
    val lastSyncedEpochMs: Long = 0L,
    val widgetRigTitle: String = "Vinyl Siding (1.2%)",
    val widgetTargetSh: String = "1.20% SH",
    val widgetDialSummary: String = "Dial 0.50 / 5.0 · 0.5 oz/gal",
    val widgetMixRatio: String = "10:1 · 12.5% src",
)

class SettingsDataStore(context: Context) {

    private val store = context.applicationContext.softMixDataStore

    val preferencesFlow: Flow<SoftMixPreferences> = store.data
        .map { prefs -> prefs.toSoftMixPreferences() }
        .flowOn(Dispatchers.IO)

    suspend fun getSnapshot(): SoftMixPreferences = withContext(Dispatchers.IO) {
        store.data.first().toSoftMixPreferences()
    }

    suspend fun updateChemicalPricing(
        sourceShPercent: Double,
        shCostPerGal: Double,
        surfactantCostPerGal: Double,
    ) {
        withContext(Dispatchers.IO) {
            store.edit { prefs ->
                prefs[KEY_SOURCE_SH] = sourceShPercent.coerceIn(5.0, 15.0)
                prefs[KEY_SH_COST] = shCostPerGal.coerceAtLeast(0.0)
                prefs[KEY_SURF_COST] = surfactantCostPerGal.coerceAtLeast(0.0)
            }
        }
    }

    suspend fun updateAppearance(themeMode: ThemeMode, useDynamicColor: Boolean) {
        withContext(Dispatchers.IO) {
            store.edit { prefs ->
                prefs[KEY_THEME_MODE] = themeMode.name
                prefs[KEY_DYNAMIC_COLOR] = useDynamicColor
            }
        }
    }

    suspend fun updateCompanyProfile(name: String, phone: String) {
        withContext(Dispatchers.IO) {
            store.edit { prefs ->
                prefs[KEY_COMPANY_NAME] = name.take(80)
                prefs[KEY_COMPANY_PHONE] = phone.take(32)
            }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            store.edit { prefs ->
                prefs[KEY_DEBUG_PRO] = enabled
            }
        }
    }

    suspend fun updateLastSynced(epochMs: Long) {
        withContext(Dispatchers.IO) {
            store.edit { prefs ->
                prefs[KEY_LAST_SYNCED] = epochMs
            }
        }
    }

    suspend fun updateWidgetSummary(
        rigTitle: String,
        targetSh: String,
        dialSummary: String,
        mixRatio: String,
    ) {
        withContext(Dispatchers.IO) {
            store.edit { prefs ->
                prefs[KEY_WIDGET_TITLE] = rigTitle
                prefs[KEY_WIDGET_SH] = targetSh
                prefs[KEY_WIDGET_DIAL] = dialSummary
                prefs[KEY_WIDGET_RATIO] = mixRatio
            }
        }
    }

    private fun Preferences.toSoftMixPreferences(): SoftMixPreferences {
        val rawTheme = this[KEY_THEME_MODE]
        val parsedTheme = ThemeMode.entries.firstOrNull { it.name == rawTheme } ?: ThemeMode.SYSTEM
        return SoftMixPreferences(
            sourceShPercent = this[KEY_SOURCE_SH] ?: 12.5,
            shCostPerGal = this[KEY_SH_COST] ?: 4.25,
            surfactantCostPerGal = this[KEY_SURF_COST] ?: 32.0,
            useDynamicColor = this[KEY_DYNAMIC_COLOR] ?: false,
            themeMode = parsedTheme,
            companyName = this[KEY_COMPANY_NAME] ?: "Northfield Exterior Wash",
            companyPhone = this[KEY_COMPANY_PHONE] ?: "",
            debugProPreview = this[KEY_DEBUG_PRO] ?: false,
            lastSyncedEpochMs = this[KEY_LAST_SYNCED] ?: 0L,
            widgetRigTitle = this[KEY_WIDGET_TITLE] ?: "Vinyl Siding (1.2%)",
            widgetTargetSh = this[KEY_WIDGET_SH] ?: "1.20% SH",
            widgetDialSummary = this[KEY_WIDGET_DIAL] ?: "Dial 0.50 / 5.0 · 0.5 oz/gal",
            widgetMixRatio = this[KEY_WIDGET_RATIO] ?: "10:1 · 12.5% src",
        )
    }

    private companion object {
        val KEY_SOURCE_SH = doublePreferencesKey("source_sh_percent")
        val KEY_SH_COST = doublePreferencesKey("sh_cost_per_gal")
        val KEY_SURF_COST = doublePreferencesKey("surfactant_cost_per_gal")
        val KEY_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_COMPANY_NAME = stringPreferencesKey("company_name")
        val KEY_COMPANY_PHONE = stringPreferencesKey("company_phone")
        val KEY_DEBUG_PRO = booleanPreferencesKey("debug_pro_preview")
        val KEY_LAST_SYNCED = longPreferencesKey("last_synced_epoch_ms")
        val KEY_WIDGET_TITLE = stringPreferencesKey("widget_rig_title")
        val KEY_WIDGET_SH = stringPreferencesKey("widget_target_sh")
        val KEY_WIDGET_DIAL = stringPreferencesKey("widget_dial_summary")
        val KEY_WIDGET_RATIO = stringPreferencesKey("widget_mix_ratio")
    }
}
