package compose.xray.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import compose.xray.model.ScanResult
import compose.xray.model.Technology
import compose.xray.scanner.AnalyzerService
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

sealed class UiState {
    object Idle : UiState()
    data class Loading(val phase: String = "INITIALIZING") : UiState()
    data class Success(val result: ScanResult, val grouped: Map<String, List<Technology>>) : UiState()
    data class Error(val message: String) : UiState()
}

class AppViewModel : ViewModel() {
    private val analyzerService = AnalyzerService()
    
    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState

    private val _isAboutVisible = MutableStateFlow(false)
    val isAboutVisible: StateFlow<Boolean> = _isAboutVisible

    private var analysisJob: Job? = null

    /**
     * Fix for Subdirectory Bug (GitHub Pages):
     * Preserves the full URL path for HTML analysis while extracting the domain for network info.
     */
    fun analyze(input: String) {
        // 1. Sanitize input: Remove illegal characters and trim
        val sanitized = input.replace(Regex("[^a-zA-Z0-9.:/\\-_]"), "").trim()
        
        if (sanitized.isEmpty()) {
            triggerError("AWAITING_TARGET\n\nEXAMPLE: domain.com")
            return
        }

        // 2. Strict Validation: Must have at least one dot and look like a domain/url
        val domainPattern = Regex("^(https?://)?([a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}(/.*)?$")
        if (!domainPattern.matches(sanitized)) {
            triggerError("INVALID_SIGNATURE\n\nUSE: domain.com\nOR: https://domain.com/path")
            return
        }

        analysisJob?.cancel()
        analysisJob = viewModelScope.launch {
            _uiState.value = UiState.Loading("SCAN_DEEP_LINK_CORE")
            
            try {
                val result = withTimeout(35.seconds) { 
                    analyzerService.analyzeUrl(sanitized)
                }
                
                result.onSuccess { scanResult ->
                    if (isActive) {
                        _uiState.value = UiState.Success(
                            scanResult, 
                            scanResult.technologies.groupBy { it.category }
                        )
                    }
                }.onFailure { e ->
                    if (isActive) triggerError(e.message ?: "CORE_NODE_CONNECTION_ERROR")
                }
            } catch (e: CancellationException) {
                // Ignore
            } catch (e: TimeoutCancellationException) {
                if (isActive) triggerError("SCAN_TIMEOUT_ERROR\n\nTARGET_IS_TOO_SLOW_OR_BLOCKED")
            } catch (e: Exception) {
                if (isActive) triggerError(e.message ?: "UNEXPECTED_CORE_ERROR")
            }
        }
    }

    fun stopAnalyze() {
        analysisJob?.cancel()
        _uiState.value = UiState.Idle
    }

    private fun triggerError(msg: String) {
        _uiState.value = UiState.Error(msg)
    }

    fun toggleAbout(visible: Boolean) {
        _isAboutVisible.value = visible
    }

    fun resetState() {
        analysisJob?.cancel()
        _uiState.value = UiState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        analyzerService.close()
    }
}
