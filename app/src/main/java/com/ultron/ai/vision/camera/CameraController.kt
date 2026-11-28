package com.ultron.ai.vision.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.ultron.ai.vision.image.ImageProcessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * CameraX controller for ULTRON Vision AI.
 * Coordinates hardware preview, capture, live throttled ImageAnalysis,
 * zoom ratio control, tap-to-focus metering, torch/flash, and lens orientation.
 */
class CameraController(private val context: Context) {

    private var cameraProvider: ProcessCameraProvider? = null
    private var camera: Camera? = null
    private var imageCapture: ImageCapture? = null
    private var imageAnalysis: ImageAnalysis? = null
    private var preview: Preview? = null
    private val analysisExecutor = Executors.newSingleThreadExecutor()
    private val lastAnalysisTimeMs = AtomicLong(0L)

    @Volatile
    var onLiveFrame: ((Bitmap) -> Unit)? = null

    private val _isFlashOn = MutableStateFlow(false)
    val isFlashOn: StateFlow<Boolean> = _isFlashOn.asStateFlow()

    private val _isFrontFacing = MutableStateFlow(false)
    val isFrontFacing: StateFlow<Boolean> = _isFrontFacing.asStateFlow()

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _zoomRatio = MutableStateFlow(1.0f)
    val zoomRatio: StateFlow<Float> = _zoomRatio.asStateFlow()

    suspend fun startCamera(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView
    ): Unit = withContext(Dispatchers.Main) {
        val provider = getCameraProvider()
        cameraProvider = provider

        preview = Preview.Builder()
            .build()
            .also { it.setSurfaceProvider(previewView.surfaceProvider) }

        imageCapture = ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()

        imageAnalysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .also { analysis ->
                analysis.setAnalyzer(analysisExecutor) { proxy ->
                    processLiveProxy(proxy)
                }
            }

        bindCameraSafely(lifecycleOwner, previewView)
    }

    private fun processLiveProxy(proxy: ImageProxy) {
        val callback = onLiveFrame
        val now = System.currentTimeMillis()
        if (callback == null || now - lastAnalysisTimeMs.get() < LIVE_FRAME_INTERVAL_MS) {
            proxy.close()
            return
        }
        lastAnalysisTimeMs.set(now)
        try {
            val bmp = proxy.toBitmap()
            val rotated = ImageProcessor.rotateBitmap(bmp, proxy.imageInfo.rotationDegrees)
            callback(rotated)
        } catch (_: Exception) {
        } finally {
            proxy.close()
        }
    }

    fun setZoomRatio(ratio: Float) {
        val cam = camera ?: return
        val maxZoom = cam.cameraInfo.zoomState.value?.maxZoomRatio ?: 4f
        val minZoom = cam.cameraInfo.zoomState.value?.minZoomRatio ?: 1f
        val clamped = ratio.coerceIn(minZoom, maxZoom)
        _zoomRatio.value = clamped
        cam.cameraControl.setZoomRatio(clamped)
    }

    fun tapToFocus(x: Float, y: Float, previewView: PreviewView) {
        val cam = camera ?: return
        val factory = previewView.meteringPointFactory
        val point = factory.createPoint(x, y)
        val action = FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE)
            .setAutoCancelDuration(3, TimeUnit.SECONDS)
            .build()
        cam.cameraControl.startFocusAndMetering(action)
    }

    fun toggleFlash() {
        if (_isFrontFacing.value) return
        val next = !_isFlashOn.value
        _isFlashOn.value = next
        camera?.cameraControl?.enableTorch(next)
    }

    fun switchCamera(lifecycleOwner: LifecycleOwner, previewView: PreviewView) {
        _isFrontFacing.value = !_isFrontFacing.value
        _zoomRatio.value = 1.0f
        if (_isFrontFacing.value) {
            _isFlashOn.value = false
            camera?.cameraControl?.enableTorch(false)
        }
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            bindCameraSafely(lifecycleOwner, previewView)
        }
    }

    private fun bindCameraSafely(lifecycleOwner: LifecycleOwner, previewView: PreviewView) {
        val provider = cameraProvider ?: return
        val currentPreview = preview ?: Preview.Builder().build().also {
            it.setSurfaceProvider(previewView.surfaceProvider)
        }.also { preview = it }
        val currentCapture = imageCapture ?: ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build().also { imageCapture = it }
        val currentAnalysis = imageAnalysis
        val cameraSelector = if (_isFrontFacing.value) {
            CameraSelector.DEFAULT_FRONT_CAMERA
        } else {
            CameraSelector.DEFAULT_BACK_CAMERA
        }
        try {
            provider.unbindAll()
            camera = if (currentAnalysis != null) {
                provider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    currentPreview,
                    currentCapture,
                    currentAnalysis
                )
            } else {
                provider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    currentPreview,
                    currentCapture
                )
            }
            _isReady.value = true
            if (_isFlashOn.value && !_isFrontFacing.value) {
                camera?.cameraControl?.enableTorch(true)
            }
        } catch (_: Exception) {
            _isReady.value = false
        }
    }

    suspend fun captureImage(): Bitmap = suspendCancellableCoroutine { continuation ->
        val capture = imageCapture
        if (capture == null) {
            continuation.resumeWithException(IllegalStateException("Camera capture is not initialized"))
            return@suspendCancellableCoroutine
        }

        val executor: Executor = ContextCompat.getMainExecutor(context)
        capture.takePicture(
            executor,
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    try {
                        val rotation = image.imageInfo.rotationDegrees
                        val bitmap = imageProxyToBitmap(image)
                        image.close()

                        val orientedBitmap = ImageProcessor.rotateBitmap(bitmap, rotation)
                        val scaled = ImageProcessor.scaleBitmap(orientedBitmap)
                        continuation.resume(scaled)
                    } catch (e: Exception) {
                        image.close()
                        continuation.resumeWithException(e)
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    continuation.resumeWithException(exception)
                }
            }
        )
    }

    private fun imageProxyToBitmap(image: ImageProxy): Bitmap {
        val buffer = image.planes[0].buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }

    private suspend fun getCameraProvider(): ProcessCameraProvider =
        suspendCancellableCoroutine { continuation ->
            val future = ProcessCameraProvider.getInstance(context)
            future.addListener(
                {
                    try {
                        continuation.resume(future.get())
                    } catch (e: Exception) {
                        continuation.resumeWithException(e)
                    }
                },
                ContextCompat.getMainExecutor(context)
            )
        }

    fun stopCamera() {
        try {
            onLiveFrame = null
            camera?.cameraControl?.enableTorch(false)
            cameraProvider?.unbindAll()
            _isReady.value = false
            _isFlashOn.value = false
        } catch (_: Exception) {}
    }

    private companion object {
        const val LIVE_FRAME_INTERVAL_MS = 750L
    }
}
