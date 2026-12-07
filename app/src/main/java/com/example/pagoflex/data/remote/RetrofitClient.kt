package com.example.pagoflex.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // Gateway local visto desde el emulador. Con celular por USB: adb reverse tcp:8080 tcp:8080
    // y cambiar a "http://127.0.0.1:8080/"
    private const val BASE_URL = "http://10.0.2.2:8080/"
    private const val URL_INDICADORES = "https://mindicador.cl/"

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()

    /** Id (del backend) del usuario con sesión iniciada; lo asigna PagoFlexApplication. */
    @Volatile
    var usuarioIdActual: () -> Long? = { null }

    val api: PagoFlexApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            // Solo el gateway recibe X-Usuario-Id; mindicador.cl no lo necesita
            .client(client.newBuilder().addInterceptor(UsuarioIdInterceptor { usuarioIdActual() }).build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PagoFlexApi::class.java)
    }

    val indicadoresApi: PagoFlexApi by lazy {
        Retrofit.Builder()
            .baseUrl(URL_INDICADORES)
            .client(
                client.newBuilder()
                    .connectTimeout(5, TimeUnit.SECONDS)
                    .readTimeout(5, TimeUnit.SECONDS)
                    .build()
            )
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PagoFlexApi::class.java)
    }
}
