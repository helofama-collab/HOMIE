package com.example.homie

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.homie.ui.HomieApp
import com.example.homie.ui.HomieViewModel
import com.example.homie.ui.theme.HomieTheme

class MainActivity : ComponentActivity() {

    // Se crea aquí (y no dentro de Compose) para que sobreviva a los cambios de configuración.
    private val vm: HomieViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // De borde a borde: la ilustración de la ficha llega hasta arriba, bajo la barra de estado (mockup 3).
        enableEdgeToEdge()
        setContent {
            HomieTheme {
                HomieApp(vm)
            }
        }
    }
}
