package dev.spen.diagnostic

import android.content.ClipboardManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

internal class QuickNotesEditor : ViewModel() {
    var selected by mutableStateOf<QuickNote?>(null)
    var draft by mutableStateOf("")
    var editing by mutableStateOf(false)
    var busy by mutableStateOf(false)
        private set
    var confirmDiscard by mutableStateOf(false)
    var confirmDelete by mutableStateOf(false)
    var status by mutableStateOf("")

    fun write(operation: suspend () -> Unit) {
        if (busy) return
        busy = true
        status = ""
        viewModelScope.launch {
            try {
                operation()
                clearDraft()
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                status = "Could not update the note."
            } finally {
                busy = false
            }
        }
    }

    fun clearDraft() {
        selected = null
        draft = ""
        editing = false
        confirmDiscard = false
        confirmDelete = false
    }
}

@Composable
internal fun QuickNotesScreen(editor: QuickNotesEditor, onBack: () -> Unit) {
    val context = LocalContext.current
    val notes = remember(context) { QuickNotesDatabase.get(context).notes() }
    var saved by remember { mutableStateOf<List<QuickNote>>(emptyList()) }
    val navigateBack = {
        when {
            editor.busy -> Unit
            !editor.editing -> {
                editor.clearDraft()
                editor.status = ""
                onBack()
            }
            editor.draft != editor.selected?.text.orEmpty() -> editor.confirmDiscard = true
            else -> editor.clearDraft()
        }
    }
    LaunchedEffect(notes) {
        try {
            notes.observe().collect { saved = it }
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            editor.status = "Could not load saved notes."
        }
    }
    BackHandler(onBack = navigateBack)
    Column(
        Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).imePadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextButton(onClick = navigateBack, enabled = !editor.busy) { Text(if (editor.editing) "Back to notes" else "Back to pen tools") }
        Text("Quick notes", style = MaterialTheme.typography.headlineSmall)
        if (editor.status.isNotEmpty()) Text(editor.status)
        if (editor.editing) {
            OutlinedTextField(
                value = editor.draft,
                onValueChange = { if (it.length <= MAX_NOTE_LENGTH) editor.draft = it },
                modifier = Modifier.fillMaxWidth().weight(1f),
                enabled = !editor.busy,
                label = { Text("Note") }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(enabled = !editor.busy && editor.draft.isNotBlank(), onClick = {
                    val note = QuickNote(editor.selected?.id ?: 0, editor.draft, System.currentTimeMillis())
                    editor.write { notes.save(note) }
                }) { Text("Save") }
                if (editor.selected != null) {
                    TextButton(enabled = !editor.busy, onClick = { editor.confirmDelete = true }) { Text("Delete") }
                }
            }
        } else {
            Button(onClick = {
                editor.selected = null
                editor.draft = ""
                editor.status = ""
                editor.editing = true
            }) { Text("New note") }
            OutlinedButton(onClick = {
                val clipboard = context.getSystemService(ClipboardManager::class.java)
                val clip = clipboard?.primaryClip
                val text = if (clip != null && clip.itemCount > 0) clip.getItemAt(0).text else null
                when {
                    text.isNullOrBlank() -> editor.status = "The clipboard has no text to import."
                    text.length > MAX_NOTE_LENGTH -> editor.status = "Clipboard text exceeds the note limit."
                    else -> {
                        editor.selected = null
                        editor.draft = text.toString()
                        editor.status = ""
                        editor.editing = true
                    }
                }
            }) { Text("Paste into new note") }
            LazyColumn {
                items(saved, key = { it.id }) { note ->
                    TextButton(onClick = {
                        editor.selected = note
                        editor.draft = note.text
                        editor.status = ""
                        editor.editing = true
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text(note.text, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
    if (editor.confirmDiscard) {
        AlertDialog(onDismissRequest = { editor.confirmDiscard = false },
            title = { Text("Discard unsaved changes?") },
            confirmButton = { TextButton(onClick = { editor.clearDraft() }) { Text("Discard") } },
            dismissButton = { TextButton(onClick = { editor.confirmDiscard = false }) { Text("Keep editing") } })
    }
    if (editor.confirmDelete) {
        AlertDialog(onDismissRequest = { editor.confirmDelete = false },
            title = { Text("Delete this note?") },
            confirmButton = { TextButton(onClick = {
                editor.confirmDelete = false
                editor.selected?.let { note -> editor.write { notes.delete(note) } }
            }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { editor.confirmDelete = false }) { Text("Cancel") } })
    }
}
