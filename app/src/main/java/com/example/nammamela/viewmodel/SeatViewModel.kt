package com.example.nammamela.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nammamela.data.FirestoreRepository
import com.example.nammamela.data.model.Seat
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ToastEvent {
    data class Success(val message: String) : ToastEvent()
    data class Error(val message: String) : ToastEvent()
}

class SeatViewModel : ViewModel() {

    private val _seats = MutableStateFlow<Map<String, Seat>>(emptyMap())
    val seats: StateFlow<Map<String, Seat>> = _seats.asStateFlow()

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _selectedSeat = MutableStateFlow<String?>(null)
    val selectedSeat: StateFlow<String?> = _selectedSeat.asStateFlow()

    private val _bookingName = MutableStateFlow("")
    val bookingName: StateFlow<String> = _bookingName.asStateFlow()

    private val _bookingLoading = MutableStateFlow(false)
    val bookingLoading: StateFlow<Boolean> = _bookingLoading.asStateFlow()

    private val _toastEvent = MutableSharedFlow<ToastEvent>()
    val toastEvent: SharedFlow<ToastEvent> = _toastEvent.asSharedFlow()

    init {
        observeSeats()
    }

    private fun observeSeats() {
        viewModelScope.launch {
            FirestoreRepository.observeSeats().collect { seats ->
                _seats.value = seats
                _loading.value = false
            }
        }
    }

    fun selectSeat(seatId: String) {
        _selectedSeat.value = seatId
        _bookingName.value = ""
    }

    fun clearSelection() {
        _selectedSeat.value = null
        _bookingName.value = ""
    }

    fun updateBookingName(name: String) {
        _bookingName.value = name
    }

    fun bookSeat() {
        val seatId = _selectedSeat.value ?: return
        val name = _bookingName.value.trim()
        if (name.isBlank()) return

        _bookingLoading.value = true

        viewModelScope.launch {
            when (val result = FirestoreRepository.bookSeat(seatId, name)) {
                is FirestoreRepository.BookingResult.Success -> {
                    _selectedSeat.value = null
                    _bookingName.value = ""
                    _toastEvent.emit(ToastEvent.Success("Seat ${result.seatId} confirmed"))
                }
                is FirestoreRepository.BookingResult.SeatUnavailable -> {
                    _selectedSeat.value = null
                    _toastEvent.emit(ToastEvent.Error(result.message))
                }
                is FirestoreRepository.BookingResult.Error -> {
                    _selectedSeat.value = null
                    _toastEvent.emit(ToastEvent.Error(result.message))
                }
            }
            _bookingLoading.value = false
        }
    }
}
