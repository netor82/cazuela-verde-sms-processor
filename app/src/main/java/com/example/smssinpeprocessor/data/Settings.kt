package com.example.smssinpeprocessor.data

import android.content.Context
import android.content.SharedPreferences

class Settings(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var sourceNumber: String
        get() = prefs.getString(KEY_SOURCE_NUMBER, "") ?: ""
        set(value) = prefs.edit().putString(KEY_SOURCE_NUMBER, value).apply()

    var endpointUrl: String
        get() = prefs.getString(KEY_ENDPOINT_URL, "") ?: ""
        set(value) = prefs.edit().putString(KEY_ENDPOINT_URL, value).apply()

    var bearerToken: String
        get() = prefs.getString(KEY_BEARER_TOKEN, "") ?: ""
        set(value) = prefs.edit().putString(KEY_BEARER_TOKEN, value).apply()

    var jsonTemplate: String
        get() = prefs.getString(KEY_JSON_TEMPLATE, DEFAULT_TEMPLATE) ?: DEFAULT_TEMPLATE
        set(value) = prefs.edit().putString(KEY_JSON_TEMPLATE, value).apply()

    var trustAllCerts: Boolean
        get() = prefs.getBoolean(KEY_TRUST_ALL_CERTS, false)
        set(value) = prefs.edit().putBoolean(KEY_TRUST_ALL_CERTS, value).apply()

    companion object {
        private const val KEY_SOURCE_NUMBER = "source_number"
        private const val KEY_ENDPOINT_URL = "endpoint_url"
        private const val KEY_BEARER_TOKEN = "bearer_token"
        private const val KEY_JSON_TEMPLATE = "json_template"
        private const val KEY_TRUST_ALL_CERTS = "trust_all_certs"
        private const val DEFAULT_TEMPLATE =
            """{"amount": "{2}", "description": "{1}", "reference_number": "{3}"}"""
    }
}
