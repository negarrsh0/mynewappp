package ir.negar.donyayeminoo_khordsalan.data.local.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfilePreferencesDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    private object Keys {
        val ACTIVE_PROFILE_ID = stringPreferencesKey("active_profile_id")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val FULL_UNLOCK_MIRROR = booleanPreferencesKey("full_unlock_mirror")
    }

    val activeProfileId: Flow<String> = dataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_PROFILE_ID] ?: DEFAULT_PROFILE_ID
    }

    val soundEnabled: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[Keys.SOUND_ENABLED] ?: true
    }

    suspend fun setActiveProfileId(profileId: String) {
        dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_PROFILE_ID] = profileId
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setFullUnlockMirror(unlocked: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.FULL_UNLOCK_MIRROR] = unlocked
        }
    }

    companion object {
        const val DEFAULT_PROFILE_ID = "profile_default"
    }
}
