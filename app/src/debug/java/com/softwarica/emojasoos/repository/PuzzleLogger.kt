package com.softwarica.emojasoos.repository

import android.util.Log

object PuzzleLogger {
    private const val TAG = "EmojasoosPuzzles"

    fun d(message: String) {
        Log.d(TAG, message)
    }
}
