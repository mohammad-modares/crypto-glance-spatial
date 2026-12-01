package com.blackatlas.cryptoglance.spatial.data.repo

import com.blackatlas.cryptoglance.spatial.PriceQuote
import com.blackatlas.cryptoglance.spatial.PricesState
import com.blackatlas.cryptoglance.spatial.data.api.CoinGeckoApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Cache-first market repository.
 *
 * - Shows the last good data while refreshing; a failed refresh never blanks
 *   the panel — the stale data stays, clearly labelled.
 * - A failed source is reported as "unavailable" with the reason, never
 *   silently replaced with invented numbers.
 */
class MarketRepository(
    private val api: CoinGeckoApi = CoinGeckoApi(),
) {
    companion object {
        val COIN_IDS = listOf("bitcoin", "ethereum")

        /** Refresh cadence for the live panel. */
        const val REFRESH_INTERVAL_MS = 60_000L
    }

    private val _state = MutableStateFlow<PricesState>(PricesState.Loading)
    val state: StateFlow<PricesState> = _state.asStateFlow()

    private var lastGood: List<PriceQuote>? = null
    private var lastGoodAtMillis: Long? = null

    suspend fun refresh() {
        try {
            val quotes = api.fetchPrices(COIN_IDS)
            if (quotes.isEmpty()) throw IllegalStateException("CoinGecko returned no prices")
            val now = System.currentTimeMillis()
            lastGood = quotes
            lastGoodAtMillis = now
            _state.value = PricesState.Ready(quotes, now)
        } catch (e: Exception) {
            val reason = e.message ?: e.javaClass.simpleName
            _state.value = PricesState.Unavailable(reason, lastGood, lastGoodAtMillis)
        }
    }
}
