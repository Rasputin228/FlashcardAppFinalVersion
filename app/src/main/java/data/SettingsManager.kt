package com.example.flashcardapp.data
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsManager(context: Context) {
    private val dataStore = context.dataStore

    companion object {
        val BACKGROUND_IMAGE_URI = stringPreferencesKey("background_image_uri")
        val BACKGROUND_BRIGHTNESS = floatPreferencesKey("background_brightness")
    }

    val backgroundSettings = dataStore.data.map { preferences ->
        Pair(
            preferences[BACKGROUND_IMAGE_URI],
            preferences[BACKGROUND_BRIGHTNESS] ?: 1.0f
        )
    }

    suspend fun setBackgroundImage(uri: String?) {
        dataStore.edit { settings ->
            if (uri == null) {
                settings.remove(BACKGROUND_IMAGE_URI)
            } else {
                settings[BACKGROUND_IMAGE_URI] = uri
            }
        }
    }

    suspend fun setBackgroundBrightness(brightness: Float) {
        dataStore.edit { settings ->
            settings[BACKGROUND_BRIGHTNESS] = brightness
        }
    }
}