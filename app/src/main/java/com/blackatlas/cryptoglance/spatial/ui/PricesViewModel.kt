package com.blackatlas.cryptoglance.spatial.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.blackatlas.cryptoglance.spatial.PricesState
import com.blackatlas.cryptoglance.spatial.data.repo.MarketRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** ViewModel for the live prices panel: refresh on start, then every 60 s. */
class PricesViewModel(
    private val repository: MarketRepository = MarketRepository(),
) : ViewModel() {

    val state: StateFlow<PricesState> = repository.state

    init {
        viewModelScope.launch {
            while (true) {
                repository.refresh()
                delay(MarketRepository.REFRESH_INTERVAL_MS)
            }
        }
    }

    fun refreshNow() {
        viewModelScope.launch { repository.refresh() }
    }
}
