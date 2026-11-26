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
import android.content.Intent

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val txtusu = findViewById<EditText>(R.id.txt_usuario)
        val txtcla = findViewById<EditText>(R.id.txt_clave)
        val btningresar = findViewById<Button>(R.id.btn_ingresar)

        btningresar.setOnClickListener {

            val usuario = txtusu.text.toString().trim()
            val clave = txtcla.text.toString()
            if (usuario.isEmpty() || clave.isEmpty()) {
                Toast.makeText(this, "Ingresa tu cédula y clave", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val datos = JSONObject()
            datos.put("accion", "login")
            datos.put("usuario", usuario)
            datos.put("clave", clave)

            val rq = Volley.newRequestQueue(this)

            val jsonr = JsonObjectRequest(
                Request.Method.POST,
                ApiConfig.URL,
                datos,
                { respuesta ->

                    try {

                        if (respuesta.getBoolean("estado")) {

                            val codigo = respuesta.getInt("codigo")
                            startActivity(Intent(this, ContactosActivity::class.java).apply {
                                putExtra(ContactosActivity.EXTRA_CODIGO_PERSONA, codigo)
                                putExtra(ContactosActivity.EXTRA_NOMBRE_PERSONA, respuesta.optString("nombre"))
                            })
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

        val btnreg = findViewById<Button>(R.id.btn_registrar)

        btnreg.setOnClickListener {
            val cc = Intent(this, cuenta::class.java)
            startActivity(cc)
        }

        findViewById<Button>(R.id.btn_recuperar).setOnClickListener {
            startActivity(Intent(this, RecuperarActivity::class.java))
        }
    }
}
