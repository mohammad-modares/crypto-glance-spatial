package com.blackatlas.cryptoglance.spatial.data.api

import com.blackatlas.cryptoglance.spatial.PriceQuote
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * CoinGecko public API, no key required.
 *
 * Same endpoints as the Crypto Glance web app
 * (https://github.com/mohammad-modares/crypto-glance):
 * `GET /api/v3/simple/price?ids=...&vs_currencies=usd&include_24hr_change=true`
 *
 * Response shape: `{"bitcoin":{"usd":59123.0,"usd_24h_change":-1.23}, ...}`
 */
class CoinGeckoApi(
    private val client: OkHttpClient = defaultClient(),
    private val gson: Gson = Gson(),
) {
    companion object {
        const val BASE_URL = "https://api.coingecko.com/api/v3"

        /** Display metadata for the coins we track. Add a row here to track another coin. */
        val COINS = mapOf(
            "bitcoin" to ("BTC" to "Bitcoin"),
            "ethereum" to ("ETH" to "Ethereum"),
        )

        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Fetches live prices for [ids]. Returns the quotes in the order of [ids];
     * an id missing from the response is skipped, never invented.
     * @throws IOException on network failure or a non-2xx response.
     */
    suspend fun fetchPrices(ids: List<String>): List<PriceQuote> = withContext(Dispatchers.IO) {
        val url = "$BASE_URL/simple/price" +
            "?ids=${ids.joinToString(",")}" +
            "&vs_currencies=usd&include_24hr_change=true"
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .header("User-Agent", "CryptoGlanceSpatial/0.1.0 (PICO Space Program)")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("CoinGecko HTTP ${response.code}")
            }
            val body = response.body?.string()
                ?: throw IOException("CoinGecko returned an empty body")
            parseSimplePrices(body, ids)
        }
    }

    /**
     * Pure parsing of a `simple/price` response. Kept separate from the network
     * call so it is unit-testable on the JVM.
     */
    fun parseSimplePrices(json: String, ids: List<String>): List<PriceQuote> {
        val type = object : TypeToken<Map<String, Map<String, Double>>>() {}.type
        val root: Map<String, Map<String, Double>> = gson.fromJson(json, type) ?: return emptyList()
        return ids.mapNotNull { id ->
            val entry = root[id] ?: return@mapNotNull null
            val usd = entry["usd"] ?: return@mapNotNull null
            val (symbol, name) = COINS[id] ?: (id.uppercase() to id)
            PriceQuote(
                id = id,
                symbol = symbol,
                name = name,
                priceUsd = usd,
                change24hPct = entry["usd_24h_change"],
            )
        }
    }
}
