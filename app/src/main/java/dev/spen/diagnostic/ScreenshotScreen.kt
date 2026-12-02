package dev.spen.diagnostic

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun ScreenshotScreen(onBack: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var region by remember { mutableStateOf<ImageRegion?>(null) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) {
            busy = true
            bitmap = null
            region = null
            result = ""
            status = "Opening image…"
            scope.launch {
                try {
                    bitmap = decodeScreenshot(context, uri)
                    status = ""
                } catch (error: CancellationException) {
                    throw error
                } catch (_: Exception) {
                    status = "Could not open the selected image."
                } finally {
                    busy = false
                }
            }
        }
    }
    BackHandler(onBack = onBack)
    Column(
        Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TextButton(onClick = onBack) { Text("Back to pen tools") }
        Text("Read a screenshot", style = MaterialTheme.typography.headlineSmall)
        Button(enabled = !busy, onClick = {
            picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
        }) { Text("Choose image") }
        if (status.isNotEmpty()) Text(status)
        val image = bitmap
        if (image != null) {
            Text("Drag over the text you want to read, or read the full image.")
            val preview = remember(image) { image.asImageBitmap() }
            Box(Modifier.fillMaxWidth().aspectRatio(image.width.toFloat() / image.height)) {
                Image(preview, "Selected screenshot", Modifier.matchParentSize(), contentScale = ContentScale.FillBounds)
                val outline = MaterialTheme.colorScheme.primary
                Canvas(Modifier.matchParentSize().pointerInput(image, busy) {
                    if (!busy) {
                        var start = Offset.Zero
                        detectDragGestures(
                            onDragStart = { start = it; region = null; result = ""; status = "" },
                            onDragCancel = { region = null }
                        ) { change, _ ->
                            change.consume()
                            val end = change.position
                            region = ImageRegion(start.x / size.width, start.y / size.height,
                                end.x / size.width, end.y / size.height)
                        }
                    }
                }) {
                    region?.pixels(size.width.toInt(), size.height.toInt())?.let {
                        val position = Offset(it.left.toFloat(), it.top.toFloat())
                        val area = Size((it.right - it.left).toFloat(), (it.bottom - it.top).toFloat())
                        drawRect(outline.copy(alpha = .18f), position, area)
                        drawRect(outline, position, area, style = Stroke(width = 3.dp.toPx()))
                    }
                }
            }
            val crop = region
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(enabled = !busy && (crop == null || crop.pixels(image.width, image.height) != null),
                    onClick = {
                        busy = true
                        result = ""
                        status = "Reading text on this device…"
                        scope.launch {
                            try {
                                result = recognizeScreenshot(image, crop)
                                status = if (result.isBlank()) "No text found." else ""
                            } catch (error: CancellationException) {
                                throw error
                            } catch (_: Exception) {
                                status = "Could not read text from this image."
                            } finally {
                                busy = false
                            }
                        }
                    }) { Text(if (crop == null) "Read full image" else "Read selection") }
                TextButton(enabled = !busy && crop != null, onClick = {
                    region = null
                    result = ""
                    status = ""
                }) { Text("Clear selection") }
            }
        }
        if (result.isNotBlank()) {
            Button(enabled = !busy && result.length <= MAX_NOTE_LENGTH, onClick = {
                val text = result
                busy = true
                scope.launch {
                    try {
                        QuickNotesDatabase.get(context).notes()
                            .save(QuickNote(text = text, updatedAt = System.currentTimeMillis()))
                        status = "Saved to Quick notes."
                    } catch (error: CancellationException) {
                        throw error
                    } catch (_: Exception) {
                        status = "Could not save the note."
                    } finally {
                        busy = false
                    }
                }
            }) { Text("Save text to Quick notes") }
            if (result.length > MAX_NOTE_LENGTH) Text("This result exceeds the note length limit.")
            SelectionContainer { Text(result) }
        }
    }
}
