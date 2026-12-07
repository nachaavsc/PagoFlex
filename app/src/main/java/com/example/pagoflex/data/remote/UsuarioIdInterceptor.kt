package com.example.pagoflex.data.remote

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Agrega el header X-Usuario-Id con el usuario que tiene la sesión iniciada.
 * Los microservicios buscan el rol de ese usuario en su base para decidir los permisos.
 * Sin sesión (login, registro) la solicitud sale sin el header.
 */
class UsuarioIdInterceptor(private val usuarioId: () -> Long?) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        // Si la solicitud ya trae el header (perfil recién iniciada la sesión), se respeta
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
