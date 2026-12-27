package com.northfield.softmix

import android.app.Application
import com.northfield.softmix.data.local.SoftMixDatabase
import com.northfield.softmix.data.preferences.SettingsDataStore

class SoftMixApp : Application() {
    val database: SoftMixDatabase by lazy { SoftMixDatabase.getInstance(this) }
    val settingsStore: SettingsDataStore by lazy { SettingsDataStore(this) }
}
