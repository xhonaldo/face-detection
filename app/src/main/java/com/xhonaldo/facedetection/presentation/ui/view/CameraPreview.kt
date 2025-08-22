package com.xhonaldo.facedetection.presentation.ui.view

import android.annotation.SuppressLint
import android.util.Size
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size as ComposeSize
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.google.mlkit.vision.face.Face
import com.xhonaldo.facedetection.core.processor.FaceContourDetectionProcessor
import java.util.concurrent.Executors

@SuppressLint("UnsafeOptInUsageError")
@Composable
fun CameraPreview(
    lifecycleOwner: LifecycleOwner,
    modifier: Modifier = Modifier
) {
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    var cameraSelector by remember { mutableStateOf(CameraSelector.DEFAULT_FRONT_CAMERA) }
    var faces by remember { mutableStateOf(emptyList<Face>()) }

    var imageWidth by remember { mutableStateOf(1280) }
    var imageHeight by remember { mutableStateOf(720) }
    var rotation by remember { mutableStateOf(0) }

    var previewView: PreviewView? = null

    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        AndroidView(factory = { ctx ->
            previewView = PreviewView(ctx)

            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder().build().apply {
                    surfaceProvider = previewView.surfaceProvider
                }

                val imageAnalyzer = ImageAnalysis.Builder()
                    .setTargetResolution(Size(1280, 720))
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { analyzer ->
                        analyzer.setAnalyzer(
                            cameraExecutor,
                            FaceContourDetectionProcessor { detectedFaces, w, h, r ->
                                faces = detectedFaces
                                imageWidth = w
                                imageHeight = h
                                rotation = r
                            }
                        )
                    }

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageAnalyzer
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(ctx))

            previewView
        }, modifier = Modifier.fillMaxSize())


        Canvas(modifier = Modifier.fillMaxSize()) {
            faces.forEach { face ->
                val rect = mapFaceRectToPreview(
                    face.boundingBox,
                    previewView!!,
                    imageWidth = imageWidth,
                    imageHeight = imageHeight,
                    isFrontCamera = true
                )
                drawRect(
                    color = Color.Green,
                    topLeft = Offset(rect.left, rect.top),
                    size = ComposeSize(rect.width, rect.height),
                    style = Stroke(width = 5f)
                )
            }
        }
    }
}

fun mapFaceRectToPreview(
    rect: android.graphics.Rect,
    previewView: PreviewView,
    imageWidth: Int = 1280,
    imageHeight: Int = 720,
    isFrontCamera: Boolean = true
): androidx.compose.ui.geometry.Rect {
    val scaleX = previewView.width / imageWidth.toFloat()
    val scaleY = previewView.height / imageHeight.toFloat()

    // 🔑 use maxOf -> centerCrop (same as PreviewView)
    val scale = maxOf(scaleX, scaleY)

    val offsetX = (previewView.width - imageWidth * scale) / 2f
    val offsetY = (previewView.height - imageHeight * scale) / 2f

    var left = rect.left * scale + offsetX
    val top = rect.top * scale + offsetY
    var right = rect.right * scale + offsetX
    val bottom = rect.bottom * scale + offsetY

    if (isFrontCamera) {
        val tempLeft = left
        left = previewView.width - right
        right = previewView.width - tempLeft
    }

    return androidx.compose.ui.geometry.Rect(left, top, right, bottom)
}