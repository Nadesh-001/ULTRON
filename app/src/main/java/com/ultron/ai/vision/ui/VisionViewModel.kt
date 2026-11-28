package com.ultron.ai.vision.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ultron.ai.vision.ai.VisionAIService
import com.ultron.ai.vision.ai.VisionContextManager
import com.ultron.ai.vision.ai.VisionMode
import com.ultron.ai.vision.barcode.BarcodeScanner
import com.ultron.ai.vision.camera.CameraController
import com.ultron.ai.vision.image.ImageProcessor
import com.ultron.ai.vision.ocr.TextRecognitionService
import com.ultron.ai.vision.translation.TranslationService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

/**
 * ViewModel orchestrating CameraX capture, live throttled ML Kit on-device
 * intelligence, hardware zoom, and Groq Vision model streaming.
 */
class VisionViewModel(
    application: Application,
    val cameraController: CameraController,
    val textRecognitionService: TextRecognitionService,
    val barcodeScanner: BarcodeScanner,
    val translationService: TranslationService,
    val contextManager: VisionContextManager,
    val visionAIService: VisionAIService
) : AndroidViewModel(application) {

    val state: StateFlow<VisionContextManager.VisualContextState> = contextManager.state
    val zoomRatio: StateFlow<Float> = cameraController.zoomRatio

    private val _liveScanHint = MutableStateFlow<String?>(null)
    val liveScanHint: StateFlow<String?> = _liveScanHint.asStateFlow()

    private val _translateTargetLang = MutableStateFlow("English")
    val translateTargetLang: StateFlow<String> = _translateTargetLang.asStateFlow()

    private val _liveTranslation = MutableStateFlow<String?>(null)
    val liveTranslation: StateFlow<String?> = _liveTranslation.asStateFlow()

    private val liveScanning = AtomicBoolean(false)
    private var lastLiveOcrForTranslate: String = ""
    private var lastLiveTranslateMs: Long = 0L
    private var activeAnalysisJob: Job? = null

    fun setTranslateTargetLang(lang: String) {
        _translateTargetLang.value = lang
        lastLiveOcrForTranslate = ""
        _liveTranslation.value = null
    }

    fun startLiveScan() {
        cameraController.onLiveFrame = { bitmap ->
            if (liveScanning.compareAndSet(false, true)) {
                viewModelScope.launch(Dispatchers.Default) {
                    try {
                        val mode = state.value.mode
                        val barcodes = if (mode == VisionMode.QR_BARCODE || mode == VisionMode.OBJECT) {
                            runCatching { barcodeScanner.scanBarcodes(bitmap) }.getOrDefault(emptyList())
                        } else emptyList()

                        if (barcodes.isNotEmpty()) {
                            val first = barcodes.first().displayValue.take(40)
                            _liveScanHint.value = "QR/BARCODE: $first"
                        } else {
                            val ocr = runCatching { textRecognitionService.recognizeText(bitmap) }.getOrNull()
                            if (ocr != null && ocr.blockCount > 0) {
                                val snippet = ocr.fullText.lineSequence().firstOrNull()?.take(36).orEmpty()
                                _liveScanHint.value = "OCR (${ocr.blockCount} blocks): $snippet"
                                if (mode == VisionMode.TRANSLATE) {
                                    val clean = ocr.fullText.trim().take(280)
                                    val now = System.currentTimeMillis()
                                    if (clean.length >= 3 &&
                                        clean != lastLiveOcrForTranslate &&
                                        now - lastLiveTranslateMs > 2200L
                                    ) {
                                        lastLiveOcrForTranslate = clean
                                        lastLiveTranslateMs = now
                                        val sb = StringBuilder()
                                        runCatching {
                                            visionAIService.translateLiveText(clean, _translateTargetLang.value).collect { token ->
                                                sb.append(token)
                                                _liveTranslation.value = sb.toString()
                                            }
                                        }
                                    }
                                }
                            } else {
                                _liveScanHint.value = null
                                if (mode != VisionMode.TRANSLATE) _liveTranslation.value = null
                            }
                        }
                    } finally {
                        liveScanning.set(false)
                    }
                }
            }
        }
    }

    fun stopLiveScan() {
        cameraController.onLiveFrame = null
        _liveScanHint.value = null
        _liveTranslation.value = null
    }

    fun setZoom(ratio: Float) {
        cameraController.setZoomRatio(ratio)
    }

    fun selectMode(mode: VisionMode) {
        contextManager.setMode(mode)
    }

    fun captureAndAnalyze(onSuccess: () -> Unit) {
        if (state.value.isAnalyzing) return
        viewModelScope.launch {
            try {
                contextManager.setAnalyzing(true)
                contextManager.setSummary("Capturing high-resolution frame...")
                val bitmap = cameraController.captureImage()
                processBitmap(bitmap)
                onSuccess()
                startAiAnalysis()
            } catch (e: Exception) {
                contextManager.setAnalyzing(false)
                contextManager.setSummary("Capture error: ${e.message}")
            }
        }
    }

    fun onGalleryImageSelected(uri: Uri, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                contextManager.setAnalyzing(true)
                contextManager.setSummary("Importing image from gallery...")
                val bitmap = ImageProcessor.loadAndNormalizeBitmap(getApplication(), uri)
                if (bitmap != null) {
                    processBitmap(bitmap)
                    onSuccess()
                    startAiAnalysis()
                } else {
                    contextManager.setAnalyzing(false)
                    contextManager.setSummary("Failed to load image from gallery")
                }
            } catch (e: Exception) {
                contextManager.setAnalyzing(false)
                contextManager.setSummary("Import error: ${e.message}")
            }
        }
    }

    private suspend fun processBitmap(bitmap: Bitmap) {
        contextManager.setVisualContext(bitmap)
        contextManager.setSummary("Running on-device ML Kit analysis...")

        try {
            val ocr = textRecognitionService.recognizeText(bitmap)
            contextManager.updateOcr(ocr)

            if (ocr.fullText.isNotBlank()) {
                val lang = translationService.identifyLanguage(ocr.fullText)
                contextManager.updateLanguage(translationService.getLanguageDisplayName(lang))
            }
        } catch (_: Exception) {}

        try {
            val barcodes = barcodeScanner.scanBarcodes(bitmap)
            contextManager.updateBarcodes(barcodes)
        } catch (_: Exception) {}

        val ocrCount = state.value.ocrResult?.blockCount ?: 0
        val summary = when {
            state.value.detectedBarcodes.isNotEmpty() -> "Barcode/QR Code detected"
            ocrCount > 0 -> "Text detected ($ocrCount blocks)"
            else -> "Visual object ready for analysis"
        }
        contextManager.setSummary(summary)
    }

    fun startAiAnalysis() {
        val currentState = state.value
        val base64 = currentState.base64Jpeg ?: return
        val prompt = visionAIService.buildInitialPrompt(
            mode = currentState.mode,
            ocrText = currentState.ocrResult?.fullText,
            barcodeText = currentState.detectedBarcodes.firstOrNull()?.displayValue,
            detectedLanguage = currentState.identifiedLanguage,
            targetLanguage = _translateTargetLang.value
        )

        val streamId = UUID.randomUUID().toString()
        contextManager.setAnalyzing(true)
        activeAnalysisJob?.cancel()

        activeAnalysisJob = viewModelScope.launch(Dispatchers.IO) {
            val fullResponse = StringBuilder()
            try {
                visionAIService.analyzeImageStream(base64, prompt).collect { token ->
                    fullResponse.append(token)
                    contextManager.updateAssistantStream(streamId, fullResponse.toString(), isFinished = false)
                }
                contextManager.updateAssistantStream(streamId, fullResponse.toString(), isFinished = true)
            } catch (e: Exception) {
                val err = "AI Analysis Error: ${e.localizedMessage ?: "Unable to complete visual analysis"}"
                contextManager.updateAssistantStream(streamId, err, isFinished = true)
            } finally {
                contextManager.setAnalyzing(false)
            }
        }
    }

    fun askFollowUp(question: String) {
        val q = question.trim()
        if (q.isBlank() || state.value.isAnalyzing) return

        contextManager.addOperatorMessage(q)
        val currentState = state.value
        val base64 = currentState.base64Jpeg ?: return

        val prompt = visionAIService.buildVqaPrompt(
            userQuestion = q,
            history = currentState.conversation,
            ocrSummary = currentState.ocrResult?.fullText?.take(600)
        )

        val streamId = UUID.randomUUID().toString()
        contextManager.setAnalyzing(true)

        viewModelScope.launch(Dispatchers.IO) {
            val responseBuilder = StringBuilder()
            try {
                visionAIService.analyzeImageStream(base64, prompt).collect { token ->
                    responseBuilder.append(token)
                    contextManager.updateAssistantStream(streamId, responseBuilder.toString(), isFinished = false)
                }
                contextManager.updateAssistantStream(streamId, responseBuilder.toString(), isFinished = true)
            } catch (e: Exception) {
                val err = "Error: ${e.localizedMessage ?: "Failed to generate answer"}"
                contextManager.updateAssistantStream(streamId, err, isFinished = true)
            } finally {
                contextManager.setAnalyzing(false)
            }
        }
    }

    fun copyOcrToClipboard(): Boolean {
        val text = state.value.ocrResult?.fullText
        if (text.isNullOrBlank()) return false
        val clipboard = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clip = ClipData.newPlainText("ULTRON OCR", text)
        clipboard?.setPrimaryClip(clip)
        return true
    }

    /**
     * Circle-to-Search: crops the circled region, runs OCR on it, and streams
     * Vision AI identification & search results for that exact region.
     */
    fun circleSearch(leftNorm: Float, topNorm: Float, rightNorm: Float, bottomNorm: Float) {
        val fullBitmap = state.value.bitmap ?: return
        if (state.value.isAnalyzing) return

        contextManager.setAnalyzing(true)
        activeAnalysisJob?.cancel()
        activeAnalysisJob = viewModelScope.launch(Dispatchers.IO) {
            val streamId = UUID.randomUUID().toString()
            val responseBuilder = StringBuilder()
            try {
                val cropped = ImageProcessor.cropNormalized(fullBitmap, leftNorm, topNorm, rightNorm, bottomNorm)
                val ocr = runCatching { textRecognitionService.recognizeText(cropped) }.getOrNull()
                val label = ocr?.fullText?.take(40)?.ifBlank { null } ?: "circled region"
                contextManager.addOperatorMessage("Circle to Search: $label")
                val croppedB64 = ImageProcessor.toBase64Jpeg(cropped)
                val prompt = visionAIService.buildCircleSearchPrompt(ocr?.fullText)
                visionAIService.analyzeImageStream(croppedB64, prompt).collect { token ->
                    responseBuilder.append(token)
                    contextManager.updateAssistantStream(streamId, responseBuilder.toString(), isFinished = false)
                }
                contextManager.updateAssistantStream(streamId, responseBuilder.toString(), isFinished = true)
            } catch (e: Exception) {
                val err = "Circle Search Error: ${e.localizedMessage ?: "Unable to search region"}"
                contextManager.updateAssistantStream(streamId, err, isFinished = true)
            } finally {
                contextManager.setAnalyzing(false)
            }
        }
    }

    /**
     * Select-Text-from-Image Search: searches/explains the user's selected OCR text with AI.
     */
    fun searchSelectedText(selectedText: String) {
        val query = selectedText.trim()
        if (query.isBlank() || state.value.isAnalyzing) return

        contextManager.addOperatorMessage("Search selected text: \"$query\"")
        contextManager.setAnalyzing(true)
        activeAnalysisJob?.cancel()
        activeAnalysisJob = viewModelScope.launch(Dispatchers.IO) {
            val streamId = UUID.randomUUID().toString()
            val responseBuilder = StringBuilder()
            try {
                visionAIService.searchSelectedText(query).collect { token ->
                    responseBuilder.append(token)
                    contextManager.updateAssistantStream(streamId, responseBuilder.toString(), isFinished = false)
                }
                contextManager.updateAssistantStream(streamId, responseBuilder.toString(), isFinished = true)
            } catch (e: Exception) {
                val err = "Text Search Error: ${e.localizedMessage ?: "Failed to search text"}"
                contextManager.updateAssistantStream(streamId, err, isFinished = true)
            } finally {
                contextManager.setAnalyzing(false)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        activeAnalysisJob?.cancel()
        cameraController.stopCamera()
    }
}
