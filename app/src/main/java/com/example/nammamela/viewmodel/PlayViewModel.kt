package com.example.nammamela.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nammamela.data.FirestoreRepository
import com.example.nammamela.data.model.CastMember
import com.example.nammamela.data.model.Play
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PlayViewModel : ViewModel() {

    private val _play = MutableStateFlow<Play?>(null)
    val play: StateFlow<Play?> = _play.asStateFlow()

    private val _cast = MutableStateFlow<List<CastMember>>(emptyList())
    val cast: StateFlow<List<CastMember>> = _cast.asStateFlow()

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _castLoading = MutableStateFlow(true)
    val castLoading: StateFlow<Boolean> = _castLoading.asStateFlow()

    init {
        observePlay()
        observeCast()
    }

    private fun observePlay() {
        viewModelScope.launch {
            FirestoreRepository.observePlay().collect { play ->
                _play.value = play
                _loading.value = false
            }
        }
    }

    private fun observeCast() {
        viewModelScope.launch {
            FirestoreRepository.observeCast().collect { cast ->
                _cast.value = cast
                _castLoading.value = false
            }
        }
    }
}
