package com.example.pagoflex.data.remote

import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UsuarioIdInterceptorTest {

    private val solicitudOriginal = Request.Builder().url("http://10.0.2.2:8080/api/compromisos").build()
    private val enviada = slot<Request>()
    private val chain = mockk<Interceptor.Chain> {
        every { request() } returns solicitudOriginal
        every { proceed(capture(enviada)) } answers {
            Response.Builder()
                .request(enviada.captured)
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .build()
        }
    }

    @Test
    fun conSesion_agregaHeaderConElIdDelUsuario() {
        UsuarioIdInterceptor { 3L }.intercept(chain)

        assertEquals("3", enviada.captured.header("X-Usuario-Id"))
        assertEquals(solicitudOriginal.url, enviada.captured.url)
    }

    @Test
    fun solicitudConHeaderExplicito_noLoReemplaza() {
        every { chain.request() } returns solicitudOriginal.newBuilder().header("X-Usuario-Id", "2").build()

        UsuarioIdInterceptor { 9L }.intercept(chain)

        assertEquals("2", enviada.captured.header("X-Usuario-Id"))
    }

    @Test
    fun sinSesion_enviaLaSolicitudSinHeader() {
        UsuarioIdInterceptor { null }.intercept(chain)

        assertNull(enviada.captured.header("X-Usuario-Id"))
    }
}
