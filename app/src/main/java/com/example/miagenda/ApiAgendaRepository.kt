package com.example.miagenda

import android.os.Handler
import android.os.Looper
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Date
import java.util.concurrent.Executors

class ApiAgendaRepository : AgendaRepository {

    private val executor = Executors.newSingleThreadExecutor()
    private val handler = Handler(Looper.getMainLooper())

    private fun configurarConexion(url: URL, metodo: String): HttpURLConnection {
        return (url.openConnection() as HttpURLConnection).apply {
            requestMethod = metodo
            setRequestProperty("x-api-key", ApiConfig.API_KEY)
            setRequestProperty("Content-Type", "application/json; utf-8")
            setRequestProperty("Accept", "application/json")
            connectTimeout = 10000 // 10 segundos
            readTimeout = 10000
        }
    }

    override fun obtenerTodos(onok: (List<Contacto>) -> Unit, onError: (String) -> Unit) {
        executor.execute {
            try {
                val url = URL("${ApiConfig.BASE_URL}/contactos")
                val conexion = configurarConexion(url, "GET")

                val responseCode = conexion.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val reader = BufferedReader(InputStreamReader(conexion.inputStream))
                    val response = StringBuilder()
                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        response.append(line)
                    }
                    reader.close()

                    val jsonArray = JSONArray(response.toString())
                    val lista = mutableListOf<Contacto>()
                    for (i in 0 until jsonArray.length()) {
                        lista.add(parsearContactoJson(jsonArray.getJSONObject(i)))
                    }

                    handler.post { onok(lista) }
                } else if (responseCode == 401) {
                    handler.post { onError("Error 401: Clave de API incorrecta o no autorizada.") }
                } else {
                    handler.post { onError("Error del servidor: $responseCode") }
                }
            } catch (e: Exception) {
                handler.post { onError(e.message ?: "Error de red al obtener los contactos") }
            }
        }
    }

    override fun buscar(texto: String, onok: (List<Contacto>) -> Unit, onError: (String) -> Unit) {
        // Como la API básica devuelve todos, filtramos localmente o reutilizamos obtenerTodos
        obtenerTodos({ contactos ->
            val filtrados = contactos.filter {
                it.nombre.contains(texto, ignoreCase = true)
            }
            onok(filtrados)
        }, onError)
    }

    override fun obtenerPorId(id: String, onok: (Contacto?) -> Unit, onError: (String) -> Unit) {
        executor.execute {
            try {
                val url = URL("${ApiConfig.BASE_URL}/contactos/$id")
                val conexion = configurarConexion(url, "GET")

                val responseCode = conexion.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val reader = BufferedReader(InputStreamReader(conexion.inputStream))
                    val response = StringBuilder()
                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        response.append(line)
                    }
                    reader.close()

                    val contacto = parsearContactoJson(JSONObject(response.toString()))
                    handler.post { onok(contacto) }
                } else if (responseCode == 404) {
                    handler.post { onok(null) }
                } else if (responseCode == 401) {
                    handler.post { onError("Error 401: No autorizado.") }
                } else {
                    handler.post { onError("Error al obtener contacto: $responseCode") }
                }
            } catch (e: Exception) {
                handler.post { onError(e.message ?: "Error de red") }
            }
        }
    }

    override fun guardar(contacto: Contacto, onok: () -> Unit, onError: (String) -> Unit) {
        executor.execute {
            try {
                val esNuevo = contacto.id.isEmpty()
                val urlString = if (esNuevo) "${ApiConfig.BASE_URL}/contactos" else "${ApiConfig.BASE_URL}/contactos/${contacto.id}"
                val metodo = if (esNuevo) "POST" else "PUT"

                val url = URL(urlString)
                val conexion = configurarConexion(url, metodo).apply {
                    doOutput = true
                }

                val jsonBody = JSONObject().apply {
                    if (!esNuevo) put("id", contacto.id)
                    put("nombre", contacto.nombre)
                    put("telefono", contacto.telefono)
                    put("email", contacto.email ?: "")
                    put("categoria", contacto.categoria)
                    put("favorito", contacto.favorito)
                    put("notas", contacto.notas ?: "")
                    if (contacto.cumpleanos != null) {
                        put("cumpleanos", contacto.cumpleanos.time)
                    } else {
                        put("cumpleanos", JSONObject.NULL)
                    }
                }

                conexion.outputStream.use { os ->
                    val input = jsonBody.toString().toByteArray(Charsets.UTF_8)
                    os.write(input, 0, input.size)
                }

                val responseCode = conexion.responseCode
                if (responseCode == HttpURLConnection.HTTP_CREATED || responseCode == HttpURLConnection.HTTP_OK || responseCode == 204) {
                    handler.post { onok() }
                } else if (responseCode == 400) {
                    handler.post { onError("Error 400: Faltan nombre o teléfono.") }
                } else if (responseCode == 401) {
                    handler.post { onError("Error 401: No autorizado.") }
                } else {
                    handler.post { onError("Error al guardar: $responseCode") }
                }
            } catch (e: Exception) {
                handler.post { onError(e.message ?: "Error de red al guardar") }
            }
        }
    }

    override fun eliminar(id: String, onok: () -> Unit, onError: (String) -> Unit) {
        executor.execute {
            try {
                val url = URL("${ApiConfig.BASE_URL}/contactos/$id")
                val conexion = configurarConexion(url, "DELETE")

                val responseCode = conexion.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK || responseCode == 204) {
                    handler.post { onok() }
                } else if (responseCode == 401) {
                    handler.post { onError("Error 401: No autorizado.") }
                } else {
                    handler.post { onError("Error al eliminar: $responseCode") }
                }
            } catch (e: Exception) {
                handler.post { onError(e.message ?: "Error de red al eliminar") }
            }
        }
    }

    private fun parsearContactoJson(json: JSONObject): Contacto {
        val cumpleanosMillis = if (json.has("cumpleanos") && !json.isNull("cumpleanos")) {
            json.optLong("cumpleanos", -1L)
        } else {
            -1L
        }
        val cumpleanosDate = if (cumpleanosMillis != -1L) Date(cumpleanosMillis) else null
        val creadoEnVal = json.optLong("creado_en", 0L)
        return Contacto(
            id = json.optString("id", ""),
            nombre = json.optString("nombre", ""),
            telefono = json.optString("telefono", ""),
            email = json.optString("email", ""),
            categoria = json.optString("categoria", "Otros"),
            favorito = json.optBoolean("favorito", false),
            notas = json.optString("notas", ""),
            cumpleanos = cumpleanosDate,
            creadoEn = creadoEnVal
        )
    }
}