package com.blackatlas.cryptoglance.spatial.ui.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.blackatlas.cryptoglance.spatial.PriceQuote
import com.blackatlas.cryptoglance.spatial.PricesState
import com.blackatlas.cryptoglance.spatial.ui.PricesViewModel
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PanelBackground = Color(0xCC12151B)
private val PositiveGreen = Color(0xFF34C759)
private val NegativeRed = Color(0xFFFF3B30)
// NOTE: PicoTheme.colorTokens must be read inside a @Composable (it reads a
// CompositionLocal), so it is used inline below, never hoisted to a top-level val.

/**
 * Floating live-prices panel (Phase 1 milestone).
 *
 * Shows BTC/ETH live prices + 24h change from CoinGecko, with the source and
 * as-of time on every state. A failed fetch shows "Unavailable" with the
 * reason and keeps the last good data, clearly labelled as stale.
 * Tap the panel to refresh.
 */
@Composable
fun PricesPanel(
    modifier: Modifier = Modifier,
    viewModel: PricesViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .background(PanelBackground, RoundedCornerShape(16.dp))
                .clickable { viewModel.refreshNow() }
                .padding(24.dp),
        ) {
            Text(
                text = "Crypto Glance — Live prices",
                style = PicoTheme.typography.titleLarge,
                color = PicoTheme.colorTokens.LabelPrimary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Tap panel to refresh · auto-refresh every 60 s",
                style = PicoTheme.typography.bodySmall,
                color = PicoTheme.colorTokens.LabelTertiaryAlpha,
            )
            Spacer(Modifier.height(16.dp))

            when (val s = state) {
                PricesState.Loading -> {
                    Text(
                        text = "Loading live prices…",
                        style = PicoTheme.typography.bodyMedium,
                        color = PicoTheme.colorTokens.LabelTertiaryAlpha,
                    )
                }

                is PricesState.Ready -> {
                    s.quotes.forEach { quote -> PriceRow(quote) }
                    Spacer(Modifier.height(12.dp))
                    FooterLine("Source: CoinGecko · Updated ${formatTime(s.fetchedAtMillis)}")
                }

                is PricesState.Unavailable -> {
                    if (s.staleQuotes != null) {
                        s.staleQuotes.forEach { quote -> PriceRow(quote) }
                        Spacer(Modifier.height(12.dp))
                        FooterLine("Stale data — last good ${formatTime(s.staleAtMillis)}")
                    }
                    Text(
                        text = "Unavailable — ${s.reason}",
                        style = PicoTheme.typography.bodyMedium,
                        color = NegativeRed,
                    )
                    Spacer(Modifier.height(8.dp))
                    FooterLine("Source: CoinGecko")
                }
            }
        }
    }
}

@Composable
private fun PriceRow(quote: PriceQuote) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = quote.name,
                style = PicoTheme.typography.titleMedium,
                color = PicoTheme.colorTokens.LabelPrimary,
            )
            Text(
                text = quote.symbol,
                style = PicoTheme.typography.bodySmall,
                color = PicoTheme.colorTokens.LabelTertiaryAlpha,
            )
        }
        Spacer(Modifier.width(16.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatUsd(quote.priceUsd),
                style = PicoTheme.typography.titleMedium,
                color = PicoTheme.colorTokens.LabelPrimary,
            )
            val change = quote.change24hPct
            if (change != null) {
                Text(
                    text = formatChange(change),
                    style = PicoTheme.typography.bodySmall,
                    color = if (change >= 0) PositiveGreen else NegativeRed,
                )
            }
        }
    }
}

@Composable
private fun FooterLine(text: String) {
    Text(
        text = text,
        style = PicoTheme.typography.bodySmall,
        color = PicoTheme.colorTokens.LabelTertiaryAlpha,
    )
}

private fun formatUsd(price: Double): String =
    "$" + String.format(Locale.US, "%,.2f", price)

private fun formatChange(change: Double): String {
    val sign = if (change >= 0) "+" else ""
    return "$sign${String.format(Locale.US, "%.2f", change)}% (24h)"
}

private fun formatTime(millis: Long?): String {
    if (millis == null) return "—"
    return SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(millis))
}
