package com.softwarica.emojasoos.repository

import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import java.util.concurrent.atomic.AtomicBoolean

object AppCheckInstaller {
    private val installed = AtomicBoolean(false)

    // Installed once before any AI call so Firebase prints the debug token to Logcat.
    fun install() {
        if (installed.compareAndSet(false, true)) {
            Firebase.appCheck.installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
        }
    }
}
