package com.quadai.shield.ui.analyze

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quadai.shield.BuildConfig
import com.quadai.shield.data.AnalysisResult
import com.quadai.shield.data.GeminiProxyClient
import com.quadai.shield.data.Sample
import com.quadai.shield.data.ScamAnalyzer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AnalyzeUiState(
    val text: String = "",
    val isAnalyzing: Boolean = false,
    val isExplaining: Boolean = false,
    val result: AnalysisResult? = null,
    val aiFailed: Boolean = false,
)

class AnalyzeViewModel(
    private val analyzer: ScamAnalyzer = ScamAnalyzer(),
    private val aiClient: GeminiProxyClient? = BuildConfig.AI_PROXY_URL
        .takeIf { it.isNotBlank() }
        ?.let(::GeminiProxyClient),
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnalyzeUiState())
    val uiState: StateFlow<AnalyzeUiState> = _uiState.asStateFlow()

    val aiAvailable: Boolean get() = aiClient != null

    fun onTextChange(value: String) {
        _uiState.update {
            it.copy(
                text = value.take(MAX_INPUT),
                result = null,
                aiFailed = false,
            )
        }
    }

    fun clear() {
        _uiState.value = AnalyzeUiState()
    }

    fun useSample(sample: Sample) {
        _uiState.update {
            it.copy(
                text = sample.text,
                result = null,
                aiFailed = false,
            )
        }
        analyze()
    }

    /** Loads text shared from another app and checks it immediately. */
    fun checkIncoming(value: String) {
        val trimmed = value.trim().take(MAX_INPUT)
        if (trimmed.isEmpty()) return
        _uiState.value = AnalyzeUiState(text = trimmed)
        analyze()
    }

    fun analyze() {
        val text = _uiState.value.text.trim()
        if (text.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzing = true, aiFailed = false) }
            // Rules are cheap, but keep parsing off the main thread so large
            // pasted messages never jank the UI.
            val result = withContext(Dispatchers.Default) { analyzer.analyze(text) }
            _uiState.update { it.copy(isAnalyzing = false, result = result) }
        }
    }

    fun explainWithAi() {
        val client = aiClient ?: return
        val text = _uiState.value.text.trim()
        if (text.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isExplaining = true, aiFailed = false) }
            runCatching { client.analyze(text) }
                .onSuccess { result ->
                    _uiState.update { it.copy(isExplaining = false, result = result) }
                }
                .onFailure {
                    _uiState.update { it.copy(isExplaining = false, aiFailed = true) }
                }
        }
    }

    companion object {
        const val MAX_INPUT = 4_000
    }
}
