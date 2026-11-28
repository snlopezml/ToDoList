package com.example.todolist.data

import okhttp3.OkHttpClient
import org.json.JSONObject
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Crea el cliente de la API para la dirección del servidor que el usuario
 * configura en Ajustes (red local o servidor en la nube).
 */
object ApiClient {

    private var urlActual: String? = null
    private var servicio: ApiService? = null

    /** Token de la sesión iniciada. Se envía en cada petición. */
    @Volatile
    var token: String? = null

    // Tiempos amplios: un servidor gratuito en la nube puede tardar en "despertar".
    private val http = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor { cadena ->
            val actual = token
            val peticion = if (actual == null) cadena.request()
            else cadena.request().newBuilder().header("Authorization", "Bearer $actual").build()
            cadena.proceed(peticion)
        }
        .build()

    @Synchronized
    fun api(direccion: String): ApiService {
        val url = normalizar(direccion)
        val actual = servicio
        if (actual != null && url == urlActual) return actual

        val nuevo = Retrofit.Builder()
            .baseUrl(url)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
        urlActual = url
        servicio = nuevo
        return nuevo
    }

    /** Agrega http:// y la barra final si faltan: "192.168.1.48:8080" -> "http://192.168.1.48:8080/" */
    fun normalizar(direccion: String): String {
        var url = direccion.trim()
        if (!url.startsWith("http://") && !url.startsWith("https://")) url = "http://$url"
        if (!url.endsWith("/")) url += "/"
        return url
    }

    /** Lee el mensaje de error que envía el servidor: { "mensaje": "..." } */
    fun mensajeDe(error: HttpException): String? = runCatching {
        val cuerpo = error.response()?.errorBody()?.string()
        if (cuerpo.isNullOrBlank()) null else JSONObject(cuerpo).optString("mensaje").ifBlank { null }
    }.getOrNull()
}
