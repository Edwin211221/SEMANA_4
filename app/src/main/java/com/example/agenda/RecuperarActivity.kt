package com.example.agenda

import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class RecuperarActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recuperar)

        val cedula = findViewById<EditText>(R.id.txt_recuperar_cedula)
        val correo = findViewById<EditText>(R.id.txt_recuperar_correo)
        val clave = findViewById<EditText>(R.id.txt_recuperar_clave)
        val confirmar = findViewById<EditText>(R.id.txt_recuperar_confirmar)

        findViewById<Button>(R.id.btn_actualizar_clave).setOnClickListener {
            val id = cedula.text.toString().trim()
            val email = correo.text.toString().trim()
            val nuevaClave = clave.text.toString()

            if (id.isEmpty() || email.isEmpty() || nuevaClave.length < 6) {
                Toast.makeText(this, "Completa los datos. La clave debe tener al menos 6 caracteres.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                correo.error = "Ingresa un correo válido"
                return@setOnClickListener
            }
            if (nuevaClave != confirmar.text.toString()) {
                confirmar.error = "Las claves no coinciden"
                return@setOnClickListener
            }

            val body = JSONObject().apply {
                put("accion", "recuperar")
                put("cedula", id)
                put("correo", email)
                put("clave", nuevaClave)
            }
            val request = JsonObjectRequest(
                Request.Method.POST,
                ApiConfig.URL,
                body,
                { response ->
                    Toast.makeText(this, response.optString("mensaje", "Solicitud completada"), Toast.LENGTH_LONG).show()
                    if (response.optBoolean("estado")) finish()
                },
                { error ->
                    Toast.makeText(this, ApiConfig.mensajeError(error, "No se pudo conectar con el servidor"), Toast.LENGTH_LONG).show()
                }
            )
            Volley.newRequestQueue(this).add(request)
        }
    }
}
