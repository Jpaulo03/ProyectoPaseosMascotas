package com.example.proyectopaseosmascotas.data.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

object PreferenciasManager {

    private const val PREFS_NAME = "app_preferences"
    private const val AUTH_TOKEN_KEY = "auth_token"

    private var prefs: SharedPreferences? = null

    fun inicializar(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    fun obtenerTokenAuth(): String? = prefs?.getString(AUTH_TOKEN_KEY, null)

    fun establecerTokenAuth(token: String?) {
        prefs?.edit {
            if (token == null) remove(AUTH_TOKEN_KEY) else putString(AUTH_TOKEN_KEY, token)
        }
    }

    fun limpiarTokenAuth() {
        prefs?.edit { remove(AUTH_TOKEN_KEY) }
    }
}