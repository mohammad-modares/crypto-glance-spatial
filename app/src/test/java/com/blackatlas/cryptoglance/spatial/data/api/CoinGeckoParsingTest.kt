package com.blackatlas.cryptoglance.spatial.data.api

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for the pure CoinGecko `simple/price` parser.
 * No network, no Android framework — runs on the JVM.
 */
class CoinGeckoParsingTest {

    private val api = CoinGeckoApi()
    private val ids = listOf("bitcoin", "ethereum")

    @Test
    fun parsesPricesAndChanges() {
        val json = """{"bitcoin":{"usd":59123.5,"usd_24h_change":-1.23},"ethereum":{"usd":1706.25,"usd_24h_change":0.84}}"""
        val quotes = api.parseSimplePrices(json, ids)

        assertEquals(2, quotes.size)
        assertEquals("bitcoin", quotes[0].id)
        assertEquals("BTC", quotes[0].symbol)
        assertEquals("Bitcoin", quotes[0].name)
        assertEquals(59123.5, quotes[0].priceUsd, 0.001)
        assertEquals(-1.23, quotes[0].change24hPct!!, 0.001)
        assertEquals("ethereum", quotes[1].id)
        assertEquals(1706.25, quotes[1].priceUsd, 0.001)
        assertEquals(0.84, quotes[1].change24hPct!!, 0.001)
    }

    @Test
    fun missingChangeIsNullNotInvented() {
        val json = """{"bitcoin":{"usd":59123.5}}"""
        val quotes = api.parseSimplePrices(json, ids)

        assertEquals(1, quotes.size)
        assertNull(quotes[0].change24hPct)
    }

    @Test
    fun missingCoinIsSkipped() {
        val json = """{"ethereum":{"usd":1706.25,"usd_24h_change":0.84}}"""
        val quotes = api.parseSimplePrices(json, ids)

        assertEquals(1, quotes.size)
        assertEquals("ethereum", quotes[0].id)
    }

    @Test
    fun emptyResponseYieldsNoQuotes() {
        assertTrue(api.parseSimplePrices("{}", ids).isEmpty())
    }

    @Test
    fun unknownCoinFallsBackToUppercaseId() {
        val json = """{"solana":{"usd":123.45,"usd_24h_change":2.5}}"""
        val quotes = api.parseSimplePrices(json, listOf("solana"))

        assertEquals(1, quotes.size)
        assertEquals("SOLANA", quotes[0].symbol)
    }
}
