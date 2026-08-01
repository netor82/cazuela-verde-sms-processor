package com.example.smssinpeprocessor.net

import com.example.smssinpeprocessor.data.Settings
import com.example.smssinpeprocessor.sms.ExtractedPayment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.security.SecureRandom
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager
import java.security.cert.X509Certificate

data class ReportResult(val success: Boolean, val message: String)

class PaymentReporter(private val settings: Settings) {

    suspend fun report(payment: ExtractedPayment): ReportResult = withContext(Dispatchers.IO) {
        try {
            val body = buildRequestBody(payment)
            val connection = (URL(settings.endpointUrl).openConnection() as HttpURLConnection)

            if (connection is HttpsURLConnection && settings.trustAllCerts) {
                applyTrustAllCerts(connection)
            }

            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer ${settings.bearerToken}")
            connection.doOutput = true

            OutputStreamWriter(connection.outputStream).use { it.write(body) }

            val code = connection.responseCode
            if (code in 200..299) {
                ReportResult(success = true, message = "HTTP $code")
            } else {
                ReportResult(success = false, message = "HTTP $code")
            }
        } catch (e: Exception) {
            ReportResult(success = false, message = e.message ?: e.javaClass.simpleName)
        }
    }

    private fun buildRequestBody(payment: ExtractedPayment): String =
        settings.jsonTemplate
            .replace("{1}", payment.id)
            .replace("{2}", payment.amount)
            .replace("{3}", payment.reference)

    private fun applyTrustAllCerts(connection: HttpsURLConnection) {
        val trustAllManager = object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
            override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
            override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
        }
        val sslContext = SSLContext.getInstance("TLS")
        sslContext.init(null, arrayOf<TrustManager>(trustAllManager), SecureRandom())
        connection.sslSocketFactory = sslContext.socketFactory
        connection.hostnameVerifier = javax.net.ssl.HostnameVerifier { _, _ -> true }
    }
}
