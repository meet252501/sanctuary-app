package com.aistudio.sanctuary.lkmzpq

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.ViewModelProvider
import com.aistudio.sanctuary.lkmzpq.ui.SanctuaryMainLayout
import com.aistudio.sanctuary.lkmzpq.ui.viewmodels.SanctuaryViewModel
import com.aistudio.sanctuary.lkmzpq.ui.viewmodels.SanctuaryViewModelFactory
import com.aistudio.sanctuary.lkmzpq.ui.theme.MyApplicationTheme
import com.aistudio.sanctuary.lkmzpq.ui.viewmodels.SanctuaryScreen
import android.content.Intent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Setup ViewModel
        val factory = SanctuaryViewModelFactory(application)
        val viewModel = ViewModelProvider(this, factory)[SanctuaryViewModel::class.java]
        
        handleIntent(intent, viewModel)

        setContent {
            val isDark by viewModel.isDarkTheme.collectAsStateWithLifecycle()
            MyApplicationTheme(darkTheme = isDark) {
                SanctuaryMainLayout(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val factory = SanctuaryViewModelFactory(application)
        val viewModel = ViewModelProvider(this, factory)[com.aistudio.sanctuary.lkmzpq.ui.viewmodels.SanctuaryViewModel::class.java]
        handleIntent(intent, viewModel)
    }

    private fun handleIntent(intent: Intent, viewModel: com.aistudio.sanctuary.lkmzpq.ui.viewmodels.SanctuaryViewModel) {
        val action = intent.getStringExtra("shortcut_action")
        when (action) {
            "breathe" -> viewModel.navigateTo(SanctuaryScreen.BreatheSession)
            "sleep" -> viewModel.navigateTo(SanctuaryScreen.Sleep)
        }
    }
}
