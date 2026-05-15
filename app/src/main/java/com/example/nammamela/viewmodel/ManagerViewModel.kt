package com.example.nammamela.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nammamela.data.FirestoreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CastFormState(
    val name: String = "",
    val photoUrl: String = ""
)

class ManagerViewModel : ViewModel() {

    // ── Authentication ──
    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _pin = MutableStateFlow("")
    val pin: StateFlow<String> = _pin.asStateFlow()

    private val _pinError = MutableStateFlow(false)
    val pinError: StateFlow<Boolean> = _pinError.asStateFlow()

    // ── Play Form ──
    private val _playTitle = MutableStateFlow("Sangya Balya")
    val playTitle: StateFlow<String> = _playTitle.asStateFlow()

    private val _playVenue = MutableStateFlow("Village Ground, Hubballi")
    val playVenue: StateFlow<String> = _playVenue.asStateFlow()

    private val _playDuration = MutableStateFlow("3 hours")
    val playDuration: StateFlow<String> = _playDuration.asStateFlow()

    private val _playPosterUrl = MutableStateFlow("https://images.unsplash.com/photo-1542204165-65bf26472b9b?q=80&w=2574&auto=format&fit=crop")
    val playPosterUrl: StateFlow<String> = _playPosterUrl.asStateFlow()

    // ── Cast Form ──
    private val _leadActor = MutableStateFlow(
        CastFormState(
            name = "Chindodi Leela",
            photoUrl = "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?q=80&w=2574&auto=format&fit=crop"
        )
    )
    val leadActor: StateFlow<CastFormState> = _leadActor.asStateFlow()

    private val _comedian = MutableStateFlow(
        CastFormState(
            name = "Narasimharaju",
            photoUrl = "https://images.unsplash.com/photo-1544256718-3baf237f3fac?q=80&w=2670&auto=format&fit=crop"
        )
    )
    val comedian: StateFlow<CastFormState> = _comedian.asStateFlow()

    private val _singer = MutableStateFlow(
        CastFormState(
            name = "B. R. Chaya",
            photoUrl = "https://images.unsplash.com/photo-1493225457124-a1a2f295fa07?q=80&w=2670&auto=format&fit=crop"
        )
    )
    val singer: StateFlow<CastFormState> = _singer.asStateFlow()

    // ── Loading ──
    private val _publishLoading = MutableStateFlow(false)
    val publishLoading: StateFlow<Boolean> = _publishLoading.asStateFlow()

    private val _publishResult = MutableStateFlow<String?>(null)
    val publishResult: StateFlow<String?> = _publishResult.asStateFlow()

    companion object {
        private const val MANAGER_PIN = "1234"
    }

    // ── Actions ──

    fun updatePin(value: String) {
        _pin.value = value.filter { it.isDigit() }.take(4)
        _pinError.value = false
    }

    fun attemptLogin() {
        if (_pin.value == MANAGER_PIN) {
            _isAuthenticated.value = true
            _pinError.value = false
        } else {
            _pinError.value = true
            _pin.value = ""
        }
    }

    fun updatePlayTitle(v: String) { _playTitle.value = v }
    fun updatePlayVenue(v: String) { _playVenue.value = v }
    fun updatePlayDuration(v: String) { _playDuration.value = v }
    fun updatePlayPosterUrl(v: String) { _playPosterUrl.value = v }

    fun updateLeadActor(name: String? = null, photoUrl: String? = null) {
        _leadActor.value = _leadActor.value.copy(
            name = name ?: _leadActor.value.name,
            photoUrl = photoUrl ?: _leadActor.value.photoUrl
        )
    }

    fun updateComedian(name: String? = null, photoUrl: String? = null) {
        _comedian.value = _comedian.value.copy(
            name = name ?: _comedian.value.name,
            photoUrl = photoUrl ?: _comedian.value.photoUrl
        )
    }

    fun updateSinger(name: String? = null, photoUrl: String? = null) {
        _singer.value = _singer.value.copy(
            name = name ?: _singer.value.name,
            photoUrl = photoUrl ?: _singer.value.photoUrl
        )
    }

    fun publishShow() {
        if (_playTitle.value.isBlank() || _playVenue.value.isBlank() ||
            _playDuration.value.isBlank() || _playPosterUrl.value.isBlank()) {
            _publishResult.value = "Please fill all play fields"
            return
        }
        if (_leadActor.value.name.isBlank() || _comedian.value.name.isBlank() || _singer.value.name.isBlank()) {
            _publishResult.value = "Please enter names for all three cast roles"
            return
        }

        _publishLoading.value = true

        viewModelScope.launch {
            val result = FirestoreRepository.publishShow(
                title = _playTitle.value,
                venue = _playVenue.value,
                duration = _playDuration.value,
                posterUrl = _playPosterUrl.value,
                leadActor = _leadActor.value.name to _leadActor.value.photoUrl,
                comedian = _comedian.value.name to _comedian.value.photoUrl,
                singer = _singer.value.name to _singer.value.photoUrl
            )

            if (result.isSuccess) {
                _publishResult.value = "Show published successfully!"
                // Clear forms
                _playTitle.value = ""
                _playVenue.value = ""
                _playDuration.value = ""
                _playPosterUrl.value = ""
                _leadActor.value = CastFormState()
                _comedian.value = CastFormState()
                _singer.value = CastFormState()
            } else {
                _publishResult.value = "Error publishing show. Please try again."
            }

            _publishLoading.value = false
        }
    }

    fun clearPublishResult() {
        _publishResult.value = null
    }
}
