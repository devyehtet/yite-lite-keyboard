package com.yitelite.keyboard

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.face.FaceLandmark

object FaceFinder {
    private val detector by lazy {
        FaceDetection.getClient(
            FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
                .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
                .setMinFaceSize(.08f)
                .build()
        )
    }

    fun find(photo: Bitmap, done: (List<FaceAnchor>) -> Unit) {
        detector.process(InputImage.fromBitmap(photo, 0))
            .addOnSuccessListener { faces ->
                done(faces.sortedByDescending { it.boundingBox.width() }.take(6).map(::anchorOf))
            }
            .addOnFailureListener { done(emptyList()) }
    }

    private fun anchorOf(face: Face): FaceAnchor {
        val a = face.getLandmark(FaceLandmark.LEFT_EYE)?.position
        val b = face.getLandmark(FaceLandmark.RIGHT_EYE)?.position
        if (a != null && b != null) {
            val (l, r) = if (a.x <= b.x) a to b else b to a
            return FaceAnchor(l.x, l.y, r.x, r.y)
        }
        val box = face.boundingBox
        val y = box.top + box.height() * .4f
        return FaceAnchor(box.left + box.width() * .3f, y, box.left + box.width() * .7f, y)
    }

    fun fallback(photo: Bitmap): FaceAnchor {
        val d = photo.width * .14f
        val y = photo.height * .42f
        return FaceAnchor(photo.width / 2f - d / 2, y, photo.width / 2f + d / 2, y)
    }
}
