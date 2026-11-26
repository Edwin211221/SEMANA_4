package com.example.agenda

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONException
import org.json.JSONObject

class cuenta : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cuenta)

        val txtci = findViewById<EditText>(R.id.txt_cedula)
        val txtnom = findViewById<EditText>(R.id.txt_nombre)
        val txtape = findViewById<EditText>(R.id.txt_apellido)
        val txtcla = findViewById<EditText>(R.id.txt_clave)
        val txtcor = findViewById<EditText>(R.id.txt_correo)
        val btnreg = findViewById<Button>(R.id.btn_registrar)

        btnreg.setOnClickListener {

            val cedula = txtci.text.toString().trim()
            val nombre = txtnom.text.toString().trim()
            val apellido = txtape.text.toString().trim()
            val clave = txtcla.text.toString()
            val correo = txtcor.text.toString().trim()
            if (cedula.isEmpty() || nombre.isEmpty() || apellido.isEmpty() || correo.isEmpty() || clave.length < 6) {
                Toast.makeText(this, "Completa todos los campos. La clave debe tener al menos 6 caracteres.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val datos = JSONObject()

            datos.put("accion", "crear")
            datos.put("cedula", cedula)
            datos.put("nombre", nombre)
            datos.put("apellido", apellido)
            datos.put("clave", clave)
            datos.put("correo", correo)

            val rq = Volley.newRequestQueue(this)

            val jsonr = JsonObjectRequest(
                Request.Method.POST,
                ApiConfig.URL,
                datos,
                { respuesta ->

                    try {

                        if (respuesta.getBoolean("estado")) {

                            Toast.makeText(
                                applicationContext,
                                respuesta.getString("mensaje"),
                                Toast.LENGTH_LONG
                            ).show()

                            finish()

                        } else {

                            Toast.makeText(
                                applicationContext,
                                respuesta.getString("mensaje"),
                                Toast.LENGTH_LONG
                            ).show()
                        }

                    } catch (e: JSONException) {

                        Toast.makeText(
                            applicationContext,
                            e.toString(),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                },
                { error ->

                    Toast.makeText(
                        applicationContext,
                            ApiConfig.mensajeError(error, "No se pudo conectar con el servidor"),
                        Toast.LENGTH_LONG
                    ).show()
                }
            )

            rq.add(jsonr)
        }
    }
}
