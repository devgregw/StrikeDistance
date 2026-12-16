package dev.gregwhatley.strikedistance.ui.stopwatch

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class StopwatchViewModel : ViewModel() {
    private val _stopwatch = MutableStateFlow("0")
    val stopwatch = _stopwatch.asStateFlow()
    private val _active = MutableStateFlow(false)
    val active = _active.asStateFlow()

    private val _baseMs = MutableStateFlow(0L)

    private var stopwatchJob: Job? = null

    fun start() {
        stopwatchJob?.cancel()
        _stopwatch.value = "0"
        _active.value = true
        _baseMs.value = SystemClock.elapsedRealtime()
        stopwatchJob = viewModelScope.launch {
            while (true) {
                delay(10.milliseconds)
                val now = SystemClock.elapsedRealtime()
                val elapsed = (now - _baseMs.value).toDouble() / 1000f
                _stopwatch.value = "%.2f".format(elapsed)
            }
        }
    }

    fun stop() {
        _active.value = false
        stopwatchJob?.cancel()
    }

    override fun onCleared() {
        stopwatchJob?.cancel()
    }

    fun setTimeValue(value: String) {
        _stopwatch.value = value
    }

    fun reformatTime() {
        _stopwatch.value.toDoubleOrNull()?.let {
            _stopwatch.value = "%.2f".format(it)
        }
    }
}