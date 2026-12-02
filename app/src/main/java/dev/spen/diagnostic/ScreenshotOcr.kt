package dev.spen.diagnostic

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

internal suspend fun decodeScreenshot(context: Context, uri: Uri): Bitmap =
    withContext(Dispatchers.IO) {
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
            val width = info.size.width
            val height = info.size.height
            val scale = minOf(1.0, 2560.0 / maxOf(width, height))
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.setTargetSize((width * scale).toInt().coerceAtLeast(1),
                (height * scale).toInt().coerceAtLeast(1))
        }
    }

internal suspend fun recognizeScreenshot(bitmap: Bitmap, region: ImageRegion?): String {
    val input = withContext(Dispatchers.Default) {
        if (region == null) return@withContext bitmap
        val crop = requireNotNull(region.pixels(bitmap.width, bitmap.height))
        Bitmap.createBitmap(bitmap, crop.left, crop.top, crop.right - crop.left, crop.bottom - crop.top)
    }
    return suspendCancellableCoroutine { continuation ->
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        try {
            recognizer.process(InputImage.fromBitmap(input, 0)).addOnCompleteListener { task ->
                recognizer.close()
                if (task.isSuccessful) continuation.resume(task.result.text)
                else continuation.resumeWithException(task.exception ?: IllegalStateException("OCR stopped"))
            }
        } catch (error: RuntimeException) {
            recognizer.close()
            continuation.resumeWithException(error)
        }
    }
}
