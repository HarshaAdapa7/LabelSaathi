package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.LabelSaathiRoot
import com.example.ui.theme.LabelSaathiTheme
import com.example.ui.viewmodel.LabelSaathiViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as LabelSaathiApp).container

        setContent {
            val viewModel: LabelSaathiViewModel = viewModel(
                factory = LabelSaathiViewModel.factory(appContainer)
            )
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()

            LabelSaathiTheme(largeText = preferences.largeTextEnabled) {
                LabelSaathiRoot(viewModel = viewModel)
            }
        }
    }
}
