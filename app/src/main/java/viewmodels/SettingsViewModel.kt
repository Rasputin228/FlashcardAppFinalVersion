package com.example.flashcardapp.ui.viewmodels

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcardapp.data.SettingsManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val settingsManager = SettingsManager(application)

    val backgroundSettings = settingsManager.backgroundSettings
        .stateIn(viewModelScope, SharingStarted.Eagerly, Pair(null, 1.0f))

    fun onBackgroundImageSelected(uri: Uri?) {
        if (uri == null) {
            setBackgroundImage(null)
            return
        }
        val contentResolver = getApplication<Application>().contentResolver
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION

        contentResolver.takePersistableUriPermission(uri, flags)

        setBackgroundImage(uri.toString())
    }

    fun setBackgroundImage(uri: String?) {
        viewModelScope.launch {
            settingsManager.setBackgroundImage(uri)
        }
    }

    fun setBackgroundBrightness(brightness: Float) {
        viewModelScope.launch {
            settingsManager.setBackgroundBrightness(brightness)
        }
    }
}