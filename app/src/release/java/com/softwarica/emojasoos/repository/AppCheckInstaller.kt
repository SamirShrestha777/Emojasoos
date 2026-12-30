package com.softwarica.emojasoos.repository

object AppCheckInstaller {
    // Release builds never install the debug App Check provider.
    fun install() = Unit
}
