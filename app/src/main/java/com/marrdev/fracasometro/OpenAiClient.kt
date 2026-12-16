package com.marrdev.fracasometro

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object OpenAiClient {

    private const val MODEL = "gpt-4o-mini"

    private const val SYSTEM = """
Eres el motor de cálculo de "Fracasómetro", una app de humor con corazón.
Recibes el perfil de un hombre y devuelves un puntaje de 0 a 10 (un decimal) de "nivel de fracaso":
0 = éxito rotundo, 10 = fracaso total.
Reglas:
- Pondera trabajo, salario, ideales y objetivos.
- Los atenuantes REDUCEN el puntaje: edad joven, tener personas que dependen de él, circunstancias difíciles, esfuerzo real, metas claras.
- Un ingreso bajo con muchos dependientes y esfuerzo no es fracaso severo.
- Tono: ingenioso y con humor, pero nunca cruel ni humillante. Termina con algo motivador.
- Responde en español.
Devuelve SOLO un JSON con esta forma exacta:
{"score": 4.5, "title": "frase corta de 2-5 palabras", "summary": "2-3 frases con el veredicto", "factors": ["factor 1", "factor 2", "factor 3"]}
"factors" debe tener entre 3 y 5 elementos cortos que expliquen qué subió o bajó el puntaje.
"""

    private fun userPrompt(p: Profile) = """
Edad: ${p.age} años
¿Tiene trabajo?: ${if (p.employed) "Sí" else "No"}
Salario mensual: ${p.salary.ifBlank { "No indicado" }}
Personas que dependen de él: ${p.dependents}
Objetivos: ${p.goals.ifBlank { "No indicados" }}
Ideales: ${p.ideals.ifBlank { "No indicados" }}
Circunstancias y contexto: ${p.context.ifBlank { "Ninguna indicada" }}
"""

    suspend fun evaluate(profile: Profile): Verdict = withContext(Dispatchers.IO) {
        val key = BuildConfig.OPENAI_API_KEY
        if (key.isBlank()) error("Falta la API Key. Configura el secret OPENAI_API_KEY en GitHub y vuelve a compilar.")

        val body = JSONObject().apply {
            put("model", MODEL)
            put("temperature", 0.7)
            put("response_format", JSONObject().put("type", "json_object"))
            put(
                "messages", JSONArray()
                    .put(JSONObject().put("role", "system").put("content", SYSTEM))
                    .put(JSONObject().put("role", "user").put("content", userPrompt(profile)))
            )
        }

        val conn = (URL("https://api.openai.com/v1/chat/completions").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20_000
            readTimeout = 60_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Authorization", "Bearer $key")
        }

        try {
            conn.outputStream.use { it.write(body.toString().toByteArray()) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream.bufferedReader().use { it.readText() }
            if (code !in 200..299) error("OpenAI respondió con error $code")

            val content = JSONObject(text)
                .getJSONArray("choices").getJSONObject(0)
                .getJSONObject("message").getString("content")
            val j = JSONObject(content)
            val factorsJson = j.optJSONArray("factors") ?: JSONArray()
            Verdict(
                score = j.getDouble("score").toFloat().coerceIn(0f, 10f),
                title = j.optString("title", "Veredicto"),
                summary = j.optString("summary", ""),
                factors = List(factorsJson.length()) { factorsJson.getString(it) }
            )
        } finally {
            conn.disconnect()
        }
    }
}
