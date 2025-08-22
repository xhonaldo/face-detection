package com.xhonaldo.facedetection.core.analyzer

import android.graphics.Rect
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

abstract class BaseImageAnalyzer<T>: ImageAnalysis.Analyzer {

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image ?: run {
            imageProxy.close()
            return
        }
        val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)


        CoroutineScope(Dispatchers.Default).launch {
            try {
                val results = detectInImageSuspend(inputImage)
                onSuccess(results, imageProxy.width, imageProxy.height, imageProxy.imageInfo.rotationDegrees)
            } catch (e: Exception) {
                onFailure(e)
            } finally {
                imageProxy.close()
            }
        }
    }

    suspend fun <T> Task<T>.awaitResult(): T =
        suspendCancellableCoroutine { cont ->
            addOnSuccessListener { result ->
                if (cont.isActive) cont.resume(result)
            }
            addOnFailureListener { e ->
                if (cont.isActive) cont.resumeWithException(e)
            }
            addOnCanceledListener {
                if (cont.isActive) cont.cancel()
            }
        }

    protected abstract suspend fun detectInImageSuspend(image: InputImage): T

    abstract fun stop()

    protected abstract fun onSuccess(results: T, imageWidth: Int, imageHeight: Int, rotation: Int)

    protected abstract fun onFailure(e: Exception)
}