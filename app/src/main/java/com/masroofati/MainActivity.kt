package com.masroofati

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.masroofati.ui.MainViewModel
import com.masroofati.ui.MasroofatiApp
import com.masroofati.ui.MasroofatiTheme

class MainActivity : ComponentActivity() {

    private val vm: MainViewModel by viewModels()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            MasroofatiTheme {
                MasroofatiApp(vm = vm, onLanguageChanged = { recreate() })
            }
        }
    }
}
