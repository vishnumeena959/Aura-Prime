package com.example

import android.app.Application
import com.example.data.local.AuraDatabase
import com.example.data.local.ChatPhotoVault
import com.example.data.local.PhotoVaultManager
import com.example.data.local.SettingsRepository
import com.example.data.network.GeminiApiClient

class AuraPrimeApplication : Application() {
    lateinit var database: AuraDatabase
        private set
    lateinit var settingsRepo: SettingsRepository
        private set
    lateinit var photoVault: PhotoVaultManager
        private set
    lateinit var chatPhotoVault: ChatPhotoVault
        private set
    lateinit var geminiClient: GeminiApiClient
        private set

    override fun onCreate() {
        super.onCreate()
        database = AuraDatabase.getInstance(this)
        settingsRepo = SettingsRepository(this)
        photoVault = PhotoVaultManager(this)
        chatPhotoVault = ChatPhotoVault(this)
        geminiClient = GeminiApiClient(this)
    }
}
