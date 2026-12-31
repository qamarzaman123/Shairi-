package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.AssetShayariRepository
import com.example.data.PreferencesRepository
import com.example.ui.ShayariViewModel
import com.example.ui.ShayariViewModelFactory
import com.example.ui.UrduShayariApp

class MainActivity : ComponentActivity() {

    private val viewModel: ShayariViewModel by viewModels {
        ShayariViewModelFactory(
            repository = AssetShayariRepository(applicationContext),
            preferences = PreferencesRepository(applicationContext)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UrduShayariApp(viewModel = viewModel)
        }
    }
}
