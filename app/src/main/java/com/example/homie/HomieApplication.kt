package com.example.homie

import android.app.Application

/**
 * Punto de entrada del proceso. De momento no hace nada especial: el estado vive en el ViewModel
 * y en SharedPreferences. Aquí se iniciarían la API REST, las notificaciones push o el SDK de verificación
 * de identidad cuando el prototipo pase a producto (apartado 2.3 del proyecto).
 */
class HomieApplication : Application()
