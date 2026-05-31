package com.example.citrus.ui.screens.register

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

class EmailService(
    private val sendGridApiKey: String,
    private val senderEmail: String = "no-reply@citrusapp.com"
) {

    private val client = OkHttpClient()
    private val scope = CoroutineScope(Dispatchers.IO)

    fun sendEmail(recipient: String, subject: String, body: String) {
        scope.launch {
            try {
                val json = JSONObject().apply {
                    put("personalizations", JSONArray().apply {
                        put(JSONObject().apply {
                            put("to", JSONArray().apply {
                                put(JSONObject().apply {
                                    put("email", recipient)
                                })
                            })
                        })
                    })
                    put("from", JSONObject().apply {
                        put("email", senderEmail)
                    })
                    put("subject", subject)
                    put("content", JSONArray().apply {
                        put(JSONObject().apply {
                            put("type", "text/plain")
                            put("value", body)
                        })
                    })
                }

                val requestBody = json.toString().toRequestBody("application/json".toMediaType())
                val request = Request.Builder()
                    .url("https://api.sendgrid.com/v3/mail/send")
                    .header("Authorization", "Bearer $sendGridApiKey")
                    .post(requestBody)
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        Log.d("EmailService", "Email sent successfully")
                    } else {
                        Log.e("EmailService", "Failed to send email: ${response.code} ${response.body?.string()}")
                    }
                }
            } catch (e: Exception) {
                Log.e("EmailService", "Error sending email: ${e.message}")
            }
        }
    }
}
