package com.example.proyecto.utils

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import com.example.proyecto.MainActivity
import com.example.proyecto.data.model.User

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("farmacia_prefs", Context.MODE_PRIVATE)

    fun saveUser(user: User) {
        prefs.edit()
            .putInt("user_id", user.id)
            .putString("user_name", user.nombre)
            .putString("user_email", user.email)
            .putString("user_role", user.rol)
            .apply()
    }

    fun getUser(): User? {
        val id = prefs.getInt("user_id", -1)
        return if (id != -1) {
            User(
                id = id,
                nombre = prefs.getString("user_name", "") ?: "",
                email = prefs.getString("user_email", "") ?: "",
                rol = prefs.getString("user_role", "") ?: ""
            )
        } else null
    }

    fun isLoggedIn(): Boolean = prefs.getInt("user_id", -1) != -1

    fun clear() = prefs.edit().clear().apply()

    fun logout(context: Context) {
        clear()
        val intent = Intent(context, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        context.startActivity(intent)
    }
}