package com.opentorah.thaibible.ui.screen.pins

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.opentorah.thaibible.data.repository.PinRepository
import com.opentorah.thaibible.data.repository.PinWithContext
import com.opentorah.thaibible.data.user.entity.Pin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PinsViewModel(private val pinRepo: PinRepository) : ViewModel() {
    private val _pins = MutableStateFlow<List<PinWithContext>>(emptyList())
    val pins: StateFlow<List<PinWithContext>> = _pins

    init {
        viewModelScope.launch {
            // Pass the emitted pin list directly to avoid a second getAllPins() fetch
            // which could return different data due to a concurrent modification.
            pinRepo.getAllPins().collect { pins ->
                _pins.value = pinRepo.getPinsWithContext(pins)
            }
        }
    }

    fun deletePin(pin: Pin) {
        viewModelScope.launch { pinRepo.removePin(pin) }
    }

    fun updatePinColor(pinId: Long, color: String) {
        viewModelScope.launch { pinRepo.updatePinColor(pinId, color) }
    }
}
