package com.gutierrez.avisoscampus

import android.app.Application
import com.gutierrez.avisoscampus.notificacion.Notificador

class AvisosApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Notificador.crearCanal(this)
    }
}