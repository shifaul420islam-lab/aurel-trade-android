package com.aureltrade.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

data class SpotTicker(
    val symbol: String,
    val baseAsset: String,
    val quoteAsset: String,
    val lastPrice: Double,
    val changePercent: Double,
    val quoteVolume: Double
)

object BinanceMarketRepository {
    private const val BASE_URL = "https://api.binance.com"

    suspend fun fetchSpotTickers(): List<SpotTicker> = withContext(Dispatchers.IO) {
        val symbols = request("$BASE_URL/api/v3/exchangeInfo")
        val allowed = HashMap<String, Pair<String, String>>()
        val symbolArray = symbols.getJSONArray("symbols")
        for (i in 0 until symbolArray.length()) {
            val item = symbolArray.getJSONObject(i)
            if (item.optString("status") == "TRADING" &&
                item.optBoolean("isSpotTradingAllowed", false)) {
                val symbol = item.optString("symbol")
                allowed[symbol] = item.optString("baseAsset") to item.optString("quoteAsset")
            }
        }

        val tickers = requestArray("$BASE_URL/api/v3/ticker/24hr")
        val result = ArrayList<SpotTicker>()
        for (i in 0 until tickers.length()) {
            val item = tickers.getJSONObject(i)
            val symbol = item.optString("symbol")
            val assets = allowed[symbol] ?: continue
            result += SpotTicker(
                symbol = symbol,
                baseAsset = assets.first,
                quoteAsset = assets.second,
                lastPrice = item.optString("lastPrice").toDoubleOrNull() ?: 0.0,
                changePercent = item.optString("priceChangePercent").toDoubleOrNull() ?: 0.0,
                quoteVolume = item.optString("quoteVolume").toDoubleOrNull() ?: 0.0
            )
        }
        result.sortedByDescending { it.quoteVolume }
    }

    private fun request(endpoint: String): org.json.JSONObject {
        val connection = URL(endpoint).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 12000
            connection.readTimeout = 15000
            connection.setRequestProperty("Accept", "application/json")
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream.bufferedReader().use { it.readText() }
            if (code !in 200..299) error("Binance returned HTTP $code")
            return org.json.JSONObject(body)
        } finally {
            connection.disconnect()
        }
    }

    private fun requestArray(endpoint: String): JSONArray {
        val connection = URL(endpoint).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 12000
            connection.readTimeout = 20000
            connection.setRequestProperty("Accept", "application/json")
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream.bufferedReader().use { it.readText() }
            if (code !in 200..299) error("Binance returned HTTP $code")
            return JSONArray(body)
        } finally {
            connection.disconnect()
        }
    }
}
