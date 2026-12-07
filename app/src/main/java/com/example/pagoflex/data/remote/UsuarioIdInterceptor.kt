package com.example.pagoflex.data.remote

import okhttp3.Interceptor
import okhttp3.Response

class UsuarioIdInterceptor(private val usuarioId: () -> Long?) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        if (chain.request().header(HEADER) != null) return chain.proceed(chain.request())
        val id = usuarioId() ?: return chain.proceed(chain.request())
        val solicitud = chain.request().newBuilder()
            .header(HEADER, id.toString())
            .build()
        return chain.proceed(solicitud)
    }

    companion object {
        const val HEADER = "X-Usuario-Id"
    }
}
