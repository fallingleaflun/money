package dev.money.ledger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.money.ledger.ui.MainViewModel
import dev.money.ledger.ui.MoneyApp
import dev.money.ledger.ui.theme.MoneyTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels {
        MainViewModel.factory(application as MoneyApplication)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appearance by viewModel.appearance.collectAsStateWithLifecycle()
            MoneyTheme(appearance = appearance) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MoneyApp(
                        viewModel = viewModel,
                        appearance = appearance,
                    )
                }
            }
        }
    }
}
