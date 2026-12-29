package com.softwarica.emojasoos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.softwarica.emojasoos.navigation.EmojasoosNavHost
import com.softwarica.emojasoos.ui.theme.EmojasoosTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EmojasoosTheme {
                EmojasoosNavHost()
            }
        }
    }
}
