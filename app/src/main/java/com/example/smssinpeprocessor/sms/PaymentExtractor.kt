package com.example.smssinpeprocessor.sms

data class ExtractedPayment(
    val id: String,
    val amount: String,
    val reference: String
)

object PaymentExtractor {

    private val AMOUNT_REGEX = Regex("""(?:\d{1,3}(?:,\d{3})+|\d+)(?:\.\d{2})?""")
    private val ID_REGEX = Regex("""ORDEN-?([0-9A-F]+)""")
    private val REFERENCE_REGEX = Regex("""\d{8,}""")

    private const val DEFAULT_AMOUNT = "0"
    private const val DEFAULT_ID = ""
    private const val DEFAULT_REFERENCE = "10000"
    private const val REFERENCE_TAIL_LENGTH = 5

    fun extract(smsBody: String): ExtractedPayment {
        val body = smsBody.uppercase()

        val amount = AMOUNT_REGEX.find(body)?.value ?: DEFAULT_AMOUNT

        val id = ID_REGEX.find(body)?.value?.let { match ->
            if (match.startsWith("ORDEN-")) match else match.replaceFirst("ORDEN", "ORDEN-")
        } ?: DEFAULT_ID

        val reference = REFERENCE_REGEX.find(body)?.value?.let { match ->
            match.takeLast(REFERENCE_TAIL_LENGTH)
        } ?: DEFAULT_REFERENCE

        return ExtractedPayment(id = id, amount = amount, reference = reference)
    }
}
