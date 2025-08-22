package com.xhonaldo.facedetection.core.processor

import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.xhonaldo.facedetection.core.analyzer.BaseImageAnalyzer
import java.io.IOException

class FaceContourDetectionProcessor(
    private val onFacesDetected: (faces: List<Face>, imageWidth: Int, imageHeight: Int, rotation: Int) -> Unit
): BaseImageAnalyzer<List<Face>>() {

    private val realTimeOpts = FaceDetectorOptions.Builder()
        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
        .setContourMode(FaceDetectorOptions.CONTOUR_MODE_NONE)
        .build()

    private val detector = FaceDetection.getClient(realTimeOpts)

    override suspend fun detectInImageSuspend(image: InputImage): List<Face> {
        return detector.process(image).awaitResult()
    }

    override fun stop() {
        try {
            detector.close()
        } catch (e: IOException) {
            Log.e(TAG, "Exception thrown while trying to close Face Detector: $e")
        }
    }

    override fun onSuccess(results: List<Face>,imageWidth: Int, imageHeight: Int, rotation: Int) {
        onFacesDetected(results, imageWidth, imageHeight, rotation)
    }

    override fun onFailure(e: Exception) {
        Log.w(TAG, "Face Detector failed.$e")
    }

    companion object {
        private const val TAG = "FaceDetectorProcessor"
    }

}