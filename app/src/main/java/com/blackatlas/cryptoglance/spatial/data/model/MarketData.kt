package com.blackatlas.cryptoglance.spatial

/**
 * A single live price quote from CoinGecko's public API.
 *
 * @param id CoinGecko coin id, e.g. "bitcoin".
 * @param symbol short symbol, e.g. "BTC".
 * @param name display name, e.g. "Bitcoin".
 * @param priceUsd current price in USD.
 * @param change24hPct 24h price change in percent, or null if the API did not return one.
 */
data class PriceQuote(
    val id: String,
    val symbol: String,
    val name: String,
    val priceUsd: Double,
    val change24hPct: Double?,
)

/** UI state for the prices panel. Never invents a number. */
sealed interface PricesState {
    /** First load, nothing to show yet. */
    data object Loading : PricesState

    /** Live data, fetched at [fetchedAtMillis] (epoch millis). */
    data class Ready(val quotes: List<PriceQuote>, val fetchedAtMillis: Long) : PricesState

    /**
     * The fetch failed. [reason] is the human-readable cause.
     * [staleQuotes] is the last good data, if any — shown clearly labelled as stale.
     */
    data class Unavailable(
        val reason: String,
        val staleQuotes: List<PriceQuote>?,
        val staleAtMillis: Long?,
    ) : PricesState
}
