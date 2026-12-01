package com.blackatlas.cryptoglance.spatial

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.blackatlas.cryptoglance.spatial.ui.panels.PricesPanel
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope

/**
 * Spatial app entry point, wired up by [com.blackatlas.cryptoglance.spatial.app.CryptoGlanceApplication].
 *
 * Phase 1: a single floating panel with live BTC/ETH prices. The panel set
 * grows in later milestones (Fear & Greed, ETF flows, top movers, AI brief);
 * each panel is a separate composable under `ui/panels/`.
 */
fun mainApp(scope: SpatialAppScope) =
    with(scope) {
        DefaultWindowContainer {
            PicoTheme {
                PricesPanel(Modifier.fillMaxSize())
            }
        }
    }
