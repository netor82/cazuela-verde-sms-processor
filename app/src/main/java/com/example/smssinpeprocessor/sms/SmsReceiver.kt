package com.example.smssinpeprocessor.sms

import android.annotation.TargetApi
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Telephony
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.example.smssinpeprocessor.data.AppDatabase
import com.example.smssinpeprocessor.data.ProcessedMessage
import com.example.smssinpeprocessor.data.Settings
import com.example.smssinpeprocessor.net.PaymentReporter
import kotlinx.coroutines.launch

class SmsReceiver : BroadcastReceiver() {

    @TargetApi(Build.VERSION_CODES.M)
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val settings = Settings(context)
        val sourceNumber = settings.sourceNumber
        if (sourceNumber.isBlank()) {
            return
        }

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        val fromConfiguredSource = messages.filter { it.originatingAddress == sourceNumber || it.originatingAddress == sourceNumber }
        if (fromConfiguredSource.isEmpty()) {
            return
        }

        val body = fromConfiguredSource.joinToString(separator = "") { it.messageBody ?: "" }
        val extracted = PaymentExtractor.extract(body)

        val appContext = context.applicationContext
        ProcessLifecycleOwner.get().lifecycleScope.launch {
            val result = PaymentReporter(settings).report(extracted)
            AppDatabase.getInstance(appContext).processedMessageDao().insert(
                ProcessedMessage(
                    orderId = extracted.id,
                    amount = extracted.amount,
                    reference = extracted.reference,
                    success = result.success,
                    resultMessage = result.message,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }
}
