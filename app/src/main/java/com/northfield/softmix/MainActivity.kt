package com.northfield.softmix

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.northfield.softmix.ui.SoftMixRoot
import com.northfield.softmix.ui.SoftMixViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: SoftMixViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        viewModel.handleStartDestination(intent?.getStringExtra("start_destination"))
        setContent {
            SoftMixRoot(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleStartDestination(intent.getStringExtra("start_destination"))
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResume()
    }
}
