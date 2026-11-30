package com.example.apuntes

import android.content.Context
import com.example.apuntes.data.local.SessionManager
import com.example.apuntes.data.remote.NetworkModule
import com.example.apuntes.data.repository.ApuntesRepository
import com.example.apuntes.data.repository.FakeApuntesRepository
import com.example.apuntes.data.repository.RemoteApuntesRepository

/** Inyección de dependencias manual (sin Hilt para mantenerlo simple). */
class AppContainer(context: Context) {
    val sessionManager = SessionManager(context)

    val repository: ApuntesRepository =
        if (BuildConfig.USE_FAKE_BACKEND) {
            FakeApuntesRepository(context, sessionManager)
        } else {
            val network = NetworkModule(sessionManager)
            RemoteApuntesRepository(network.authApi, network.api, sessionManager)
        }
}
