package com.example.agenda

import com.android.volley.VolleyError
import org.json.JSONObject
import java.nio.charset.StandardCharsets

object ApiConfig {
    // Con adb reverse tcp:80 tcp:80 el teléfono alcanza Apache en el PC por loopback.
    const val URL = "http://127.0.0.1/ws26/agenda.php"

    fun mensajeError(error: VolleyError, mensajePredeterminado: String): String {
        val datos = error.networkResponse?.data ?: return mensajePredeterminado
        return try {
            JSONObject(String(datos, StandardCharsets.UTF_8))
                .optString("mensaje", mensajePredeterminado)
        } catch (_: Exception) {
            mensajePredeterminado
        }
    }
}
