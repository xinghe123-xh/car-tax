package com.example.autotax

import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader

object CurrencyFetcher {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
        .build()
    private val url = "https://www.cbr.ru/scripts/XML_daily.asp"

    suspend fun fetchRates(): Map<String, Double> {
        return try {
            val request = Request.Builder().url(url).build()
            val response = client.newCall(request).execute()
            val xml = response.body?.string() ?: return emptyMap()
            parseXml(xml)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyMap()
        }
    }

    private fun parseXml(xml: String): Map<String, Double> {
        val map = mutableMapOf<String, Double>()
        try {
            val factory = XmlPullParserFactory.newInstance()
            val parser = factory.newPullParser()
            parser.setInput(StringReader(xml))
            var eventType = parser.eventType
            var currentCode = ""
            var currentValue = ""
            while (eventType != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    org.xmlpull.v1.XmlPullParser.START_TAG -> {
                        when (parser.name) {
                            "CharCode" -> currentCode = parser.nextText()
                            "Value" -> currentValue = parser.nextText().replace(',', '.')
                        }
                    }
                    org.xmlpull.v1.XmlPullParser.END_TAG -> {
                        if (parser.name == "Valute" && currentCode.isNotEmpty()) {
                            map[currentCode] = currentValue.toDoubleOrNull() ?: 0.0
                            currentCode = ""
                            currentValue = ""
                        }
                    }
                }
                eventType = parser.next()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return map
    }
}
