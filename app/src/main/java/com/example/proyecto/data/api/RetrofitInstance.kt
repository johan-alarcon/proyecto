package com.example.proyecto.data.api

import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.example.proyecto.utils.Constants
import java.util.concurrent.ConcurrentHashMap

object RetrofitInstance {
    // CookieJar manual para mantener la sesión
    private val cookieJar = object : CookieJar {

        private val cookieStore =
            ConcurrentHashMap<String, MutableList<Cookie>>()

        override fun saveFromResponse(
            url: HttpUrl,
            cookies: List<Cookie>
        ) {
            if (cookies.isNotEmpty()) {
                cookieStore[url.host] = cookies.toMutableList()
            }
        }

        override fun loadForRequest(
            url: HttpUrl
        ): List<Cookie> {
            return cookieStore[url.host] ?: emptyList()
        }
    }

    // Interceptor de logging para depuración
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // Cliente OkHttp con CookieJar y logging
    private val client = OkHttpClient.Builder()
        .cookieJar(cookieJar)
        .addInterceptor(loggingInterceptor)
        .build()

    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val api: ApiService by lazy { retrofit.create(ApiService::class.java) }
}