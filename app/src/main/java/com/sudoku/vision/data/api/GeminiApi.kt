package com.sudoku.vision.data.api

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.sudoku.vision.data.model.GeminiMoveResponse
import com.sudoku.vision.data.model.GeminiOcrResponse
import com.sudoku.vision.data.model.SudokuGrid
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class GeminiApi(private val apiKey: String) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()

    companion object {
        private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
        private const val MODEL = "gemini-3-flash-preview"
    }

    suspend fun ocrImage(base64Image: String, mimeType: String = "image/jpeg"): Result<SudokuGrid> =
        withContext(Dispatchers.IO) {
            try {
                val prompt = """Analizza l'immagine del Sudoku fornita. Estrai i numeri presenti e la loro posizione.
Restituisci un oggetto JSON con il campo 'grid': un array 9x9 dove 0 rappresenta una cella
vuota e i numeri da 1 a 9 rappresentano le cifre presenti nella foto."""

                val body = buildRequestJson(prompt, base64Image, mimeType)
                val response = executeRequest(body)
                val text = extractText(response)
                val json = extractJson(text)
                val gridArray = gson.fromJson(json, GeminiOcrResponse::class.java).grid
                Result.success(SudokuGrid.fromJson(gridArray))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun suggestMove(grid: SudokuGrid): Result<GeminiMoveResponse> =
        withContext(Dispatchers.IO) {
            try {
                val prompt = """Data la seguente matrice Sudoku 9x9 incompleta: ${grid.toJson()}. Trova LA PROSSIMA mossa più
facile ed evidente da compiere. Restituisci un JSON con la seguente struttura: { "row": int
(0-8), "col": int (0-8), "valore": int (1-9), "spiegazione": "Stringa con la motivazione
logica in italiano" }"""

                val body = buildTextRequestJson(prompt)
                val response = executeRequest(body)
                val text = extractText(response)
                val json = extractJson(text)
                val move = gson.fromJson(json, GeminiMoveResponse::class.java)
                Result.success(move)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private fun buildRequestJson(prompt: String, base64Image: String, mimeType: String): String {
        val json = JsonObject()
        val contents = com.google.gson.JsonArray()
        val content = JsonObject()
        val parts = com.google.gson.JsonArray()

        val textPart = JsonObject()
        textPart.addProperty("text", prompt)
        parts.add(textPart)

        val imagePart = JsonObject()
        val inlineData = JsonObject()
        inlineData.addProperty("mime_type", mimeType)
        inlineData.addProperty("data", base64Image)
        imagePart.add("inline_data", inlineData)
        parts.add(imagePart)

        content.add("parts", parts)
        contents.add(content)
        json.add("contents", contents)

        // Structured output config
        val genConfig = JsonObject()
        val responseSchema = JsonObject()
        responseSchema.addProperty("type", "OBJECT")
        // We'll let the model return free-form JSON text; parse with extractJson
        genConfig.addProperty("responseMimeType", "application/json")
        json.add("generationConfig", genConfig)

        return gson.toJson(json)
    }

    private fun buildTextRequestJson(prompt: String): String {
        val json = JsonObject()
        val contents = com.google.gson.JsonArray()
        val content = JsonObject()
        val parts = com.google.gson.JsonArray()
        val textPart = JsonObject()
        textPart.addProperty("text", prompt)
        parts.add(textPart)
        content.add("parts", parts)
        contents.add(content)
        json.add("contents", contents)

        val genConfig = JsonObject()
        genConfig.addProperty("responseMimeType", "application/json")
        json.add("generationConfig", genConfig)

        return gson.toJson(json)
    }

    private fun executeRequest(body: String): String {
        val url = "$BASE_URL/$MODEL:generateContent?key=$apiKey"
        val requestBody = body.toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw Exception("HTTP ${response.code}: ${response.message}")
            }
            return response.body?.string() ?: throw Exception("Empty response")
        }
    }

    private fun extractText(response: String): String {
        val root = JsonParser.parseString(response).asJsonObject
        val candidates = root.getAsJsonArray("candidates")
        if (candidates == null || candidates.size() == 0) {
            throw Exception("Nessuna risposta dal modello")
        }
        val content = candidates[0].asJsonObject.getAsJsonObject("content")
        val parts = content.getAsJsonArray("parts")
        return parts[0].asJsonObject.get("text").asString
    }

    suspend fun explainTopic(topic: String): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val prompt = """Sei un tutor di Sudoku. Spiega in italiano, in modo semplice e didattico (stile Duolingo, massimo 120 parole), l'argomento: "$topic".

Regole di formattazione OBBLIGATORIE:
- usa solo testo semplice, senza Markdown;
- non usare asterischi, cancelletti, backtick, parentesi quadre o emoji;
- inizia con un titolo breve scritto su una riga da solo;
- poi scrivi da 2 a 4 paragrafi brevi, separati da una riga vuota;
- se servono esempi o passaggi, usa elenchi con "- " all'inizio della riga;
- non usare JSON e non aggiungere commenti fuori dalla spiegazione."""
                val body = buildTextRequestJson(prompt)
                val response = executeRequest(body)
                val text = extractText(response)
                Result.success(text.trim())
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun explainSolution(originalJson: String, solvedJson: String): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val prompt = """Sei un tutor di Sudoku. Data la griglia iniziale: $originalJson e la soluzione: $solvedJson,
spiega in italiano (max 150 parole) quali tecniche sono state usate per risolvere (es. naked singles, hidden singles, eliminazione).
Sii didattico e incoraggiante (stile Duolingo). Solo testo."""
                val body = buildTextRequestJson(prompt)
                val response = executeRequest(body)
                val text = extractText(response)
                Result.success(text.trim())
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private fun extractJson(text: String): String {
        // Find JSON object in text
        val start = text.indexOf('{')
        val end = text.lastIndexOf('}')
        if (start == -1 || end == -1 || end <= start) {
            throw Exception("JSON non trovato nella risposta: $text")
        }
        return text.substring(start, end + 1)
    }
}
