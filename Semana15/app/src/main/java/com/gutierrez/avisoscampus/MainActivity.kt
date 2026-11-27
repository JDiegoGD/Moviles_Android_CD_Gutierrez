package com.gutierrez.avisoscampus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gutierrez.avisoscampus.data.AvisosRepositoryMemoria
import com.gutierrez.avisoscampus.ui.PantallaAvisos
import com.gutierrez.avisoscampus.ui.theme.AvisosCampusTheme
import com.gutierrez.avisoscampus.viewmodel.AvisosViewModel
import com.gutierrez.avisoscampus.viewmodel.AvisosViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AvisosCampusTheme {
                val vm: AvisosViewModel = viewModel(
                    factory = AvisosViewModelFactory(AvisosRepositoryMemoria())
                )
                PantallaAvisos(vm)
            }
        }
    }
}