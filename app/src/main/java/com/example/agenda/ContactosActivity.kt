package com.example.agenda

import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray
import org.json.JSONObject

class ContactosActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_CODIGO_PERSONA = "codigo_persona"
        const val EXTRA_NOMBRE_PERSONA = "nombre_persona"
    }

    private var codigoPersona: Int = 0
    private lateinit var contenedor: LinearLayout
    private lateinit var mensajeVacio: TextView
    private val solicitudes by lazy { Volley.newRequestQueue(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contactos)

        codigoPersona = intent.getIntExtra(EXTRA_CODIGO_PERSONA, 0)
        if (codigoPersona <= 0) {
            finish()
            return
        }

        findViewById<TextView>(R.id.txt_saludo).text =
            "Contactos de ${intent.getStringExtra(EXTRA_NOMBRE_PERSONA).orEmpty()}".trim()
        contenedor = findViewById(R.id.lista_contactos)
        mensajeVacio = findViewById(R.id.txt_lista_vacia)

        findViewById<Button>(R.id.btn_nuevo_contacto).setOnClickListener { mostrarFormulario() }
        findViewById<Button>(R.id.btn_cerrar_sesion).setOnClickListener {
            startActivity(android.content.Intent(this, MainActivity::class.java))
            finish()
        }
        cargarContactos()
    }

    private fun cargarContactos() {
        val body = JSONObject().apply {
            put("accion", "listar_contactos")
            put("codigo_persona", codigoPersona)
        }
        enviar(body, alCompletar = { respuesta ->
            val contactos = respuesta.optJSONArray("contactos") ?: JSONArray()
            mostrarContactos(contactos)
        })
    }

    private fun mostrarContactos(contactos: JSONArray) {
        contenedor.removeAllViews()
        mensajeVacio.visibility = if (contactos.length() == 0) android.view.View.VISIBLE else android.view.View.GONE

        for (indice in 0 until contactos.length()) {
            val contacto = contactos.getJSONObject(indice)
            val tarjeta = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(10), dp(14), dp(8))
                setBackgroundResource(android.R.drawable.dialog_holo_light_frame)
            }
            val nombre = TextView(this).apply {
                text = "${contacto.optString("nom_contacto")} ${contacto.optString("ape_contacto")}".trim()
                textSize = 18f
            }
            tarjeta.addView(nombre)

            val telefono = contacto.optString("telefono_contacto")
            if (telefono.isNotBlank()) tarjeta.addView(TextView(this).apply { text = "Teléfono: $telefono" })
            val correo = contacto.optString("email_contacto")
            if (correo.isNotBlank()) tarjeta.addView(TextView(this).apply { text = "Correo: $correo" })

            val acciones = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.END
            }
            acciones.addView(Button(this).apply {
                text = "Editar"
                setOnClickListener { mostrarFormulario(contacto) }
            })
            acciones.addView(Button(this).apply {
                text = "Eliminar"
                setOnClickListener { confirmarEliminacion(contacto) }
            })
            tarjeta.addView(acciones)

            val parametros = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(10) }
            contenedor.addView(tarjeta, parametros)
        }
    }

    private fun mostrarFormulario(contacto: JSONObject? = null) {
        val esEdicion = contacto != null
        val formulario = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
        }
        val nombre = campo("Nombre", contacto?.optString("nom_contacto").orEmpty())
        val apellido = campo("Apellido", contacto?.optString("ape_contacto").orEmpty())
        val telefono = campo("Teléfono", contacto?.optString("telefono_contacto").orEmpty(), InputType.TYPE_CLASS_PHONE)
        val correo = campo(
            "Correo (opcional)",
            contacto?.optString("email_contacto").orEmpty(),
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        )
        formulario.addView(nombre)
        formulario.addView(apellido)
        formulario.addView(telefono)
        formulario.addView(correo)

        val dialogo = AlertDialog.Builder(this)
            .setTitle(if (esEdicion) "Editar contacto" else "Nuevo contacto")
            .setView(formulario)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Guardar", null)
            .create()
        dialogo.setOnShowListener {
            dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val nombreTexto = nombre.text.toString().trim()
                val apellidoTexto = apellido.text.toString().trim()
                val correoTexto = correo.text.toString().trim()
                if (nombreTexto.isEmpty() || apellidoTexto.isEmpty()) {
                    if (nombreTexto.isEmpty()) nombre.error = "Obligatorio"
                    if (apellidoTexto.isEmpty()) apellido.error = "Obligatorio"
                    return@setOnClickListener
                }
                if (correoTexto.isNotEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(correoTexto).matches()) {
                    correo.error = "Ingresa un correo válido"
                    return@setOnClickListener
                }

                val body = JSONObject().apply {
                    put("accion", if (esEdicion) "editar_contacto" else "crear_contacto")
                    put("codigo_persona", codigoPersona)
                    put("nombre", nombreTexto)
                    put("apellido", apellidoTexto)
                    put("telefono", telefono.text.toString().trim())
                    put("correo", correoTexto)
                    if (esEdicion) put("codigo_contacto", contacto!!.optInt("cod_contacto"))
                }
                enviar(body, alCompletar = {
                    dialogo.dismiss()
                    cargarContactos()
                })
            }
        }
        dialogo.show()
    }

    private fun confirmarEliminacion(contacto: JSONObject) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar contacto")
            .setMessage("¿Quieres eliminar a ${contacto.optString("nom_contacto")}? Esta acción no se puede deshacer.")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ ->
                val body = JSONObject().apply {
                    put("accion", "eliminar_contacto")
                    put("codigo_persona", codigoPersona)
                    put("codigo_contacto", contacto.optInt("cod_contacto"))
                }
                enviar(body, alCompletar = { cargarContactos() })
            }
            .show()
    }

    private fun campo(etiqueta: String, valor: String, tipo: Int = InputType.TYPE_CLASS_TEXT): EditText =
        EditText(this).apply {
            hint = etiqueta
            inputType = tipo
            setText(valor)
            isSingleLine = true
        }

    private fun enviar(body: JSONObject, alCompletar: (JSONObject) -> Unit) {
        val request = JsonObjectRequest(
            Request.Method.POST,
            ApiConfig.URL,
            body,
            { respuesta ->
                if (respuesta.optBoolean("estado")) {
                    val mensaje = respuesta.optString("mensaje")
                    if (mensaje.isNotBlank()) Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
                    alCompletar(respuesta)
                } else {
                    Toast.makeText(this, respuesta.optString("mensaje", "No se pudo completar la operación"), Toast.LENGTH_LONG).show()
                }
            },
            { error ->
                Toast.makeText(this, ApiConfig.mensajeError(error, "No se pudo conectar con el servidor"), Toast.LENGTH_LONG).show()
            }
        )
        solicitudes.add(request)
    }

    private fun dp(valor: Int): Int = (valor * resources.displayMetrics.density).toInt()
}
