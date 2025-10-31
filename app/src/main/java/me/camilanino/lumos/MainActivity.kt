package me.camilanino.lumos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import me.camilanino.lumos.ui.screens.MainScreen
import me.camilanino.lumos.ui.theme.LumosTheme
import me.camilanino.lumos.viewmodel.QuoteViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: QuoteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LumosTheme {
                MainScreen(viewModel = viewModel)
            }
        }
    }
}
