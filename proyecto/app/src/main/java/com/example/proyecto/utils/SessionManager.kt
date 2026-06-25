package com.example.proyecto.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.proyecto.data.model.User

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("farmacia_prefs", Context.MODE_PRIVATE)

    fun saveUser(user: User) {
        prefs.edit().putInt("user_id", user.id).putString("user_name", user.nombre)
            .putString("user_email", user.email).putString("user_role", user.rol).apply()
    }

    fun getUser(): User? {
        val id = prefs.getInt("user_id", -1)
        if (id == -1) return null
        return User(id, prefs.getString("user_name", "")!!,
            prefs.getString("user_email", "")!!, prefs.getString("user_role", "")!!)
    }

    fun isLoggedIn(): Boolean = prefs.getInt("user_id", -1) != -1

    fun clear() = prefs.edit().clear().apply()
}