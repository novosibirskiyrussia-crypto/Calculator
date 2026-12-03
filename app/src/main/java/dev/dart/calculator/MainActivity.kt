package dev.dart.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.dart.calculator.ui.CalcTheme
import dev.dart.calculator.ui.CalculatorScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: CalcViewModel = viewModel()
            val st by vm.state.collectAsState()
            CalcTheme(st.settings) { CalculatorScreen(vm, st) }
        }
    }
}