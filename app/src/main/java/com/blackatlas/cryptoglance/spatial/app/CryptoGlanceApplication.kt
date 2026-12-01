package com.blackatlas.cryptoglance.spatial.app

import android.app.Application
import com.blackatlas.cryptoglance.spatial.mainApp
import com.pico.spatial.ui.foundation.dsl.launch

/**
 * Application entry point. The Spatial SDK's [launch] starts the spatial
 * app defined in [mainApp] inside the Default WindowContainer.
 */
class CryptoGlanceApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}
