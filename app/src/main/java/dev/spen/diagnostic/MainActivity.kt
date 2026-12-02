package dev.spen.diagnostic

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.ViewModelProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import java.io.IOException
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    private val pen = PenEngine()
    private var readingScreenshot by mutableStateOf(false)
    private var showingNotes by mutableStateOf(false)
    private val notesEditor by lazy { ViewModelProvider(this)[QuickNotesEditor::class.java] }
    private val phoneControls = PhoneControls(this)
    private lateinit var settings: PenSettings
    private var preferences by mutableStateOf(PenPreferences())
    private var calibrationDraft by mutableStateOf<Calibration?>(null)
    private var saving by mutableStateOf(false)
    private val trace = Trace(180)
    private val shizuku = ShizukuProbe(::record)
    private var target: View? = null
    private var raw: RawProbe? = null
    private var lastMove = 0L
    private var observingSlot = false
    private val slot = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            record("Unverified OEM slot signal. penInsert=${intent.extras?.getBoolean("penInsert")?.takeIf { intent.hasExtra("penInsert") }}")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showingNotes = savedInstanceState?.getBoolean("showingNotes") == true
        shizuku.start()
        settings = PenSettings(this)
        lifecycleScope.launch {
            settings.preferences.collect {
                preferences = it
                if (!it.gestures) pen.disarm()
            }
        }
        setContent {
            val entries by trace.entries.collectAsState()
            val armed by pen.armed.collectAsState()
            val latest by pen.latest.collectAsState()
            MaterialTheme {
                if (showingNotes) {
                    QuickNotesScreen(notesEditor) { showingNotes = false }
                    return@MaterialTheme
                }
                if (readingScreenshot) {
                    ScreenshotScreen { readingScreenshot = false }
                    return@MaterialTheme
                }
                LazyColumn(
                    Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item { Text("S Pen Ultimate Diagnostic", style = MaterialTheme.typography.headlineSmall) }
                    item {
                        OutlinedButton(onClick = {
                            pen.disarm()
                            calibrationDraft = null
                            target = null
                            readingScreenshot = true
                        }) { Text("Read a screenshot") }
                    }
                    item {
                        OutlinedButton(onClick = {
                            pen.disarm()
                            calibrationDraft = null
                            target = null
                            showingNotes = true
                        }) { Text("Quick notes") }
                    }
                    item { Text("${Build.MODEL} · Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\nBuild ${Build.DISPLAY} · patch ${Build.VERSION.SECURITY_PATCH}") }
                    item {
                        AndroidView(
                            factory = { context ->
                                View(context).also { view ->
                                    target = view
                                    view.setBackgroundColor(0xffcadbf6.toInt())
                                    view.contentDescription = "Pen and accessibility test surface"
                                    view.setOnTouchListener { touched, event ->
                                        handlePen(touched, event)
                                        if (event.actionMasked == MotionEvent.ACTION_UP) touched.performClick()
                                        true
                                    }
                                    view.setOnHoverListener { touched, event ->
                                        handlePen(touched, event)
                                        true
                                    }
                                    view.setOnGenericMotionListener { touched, event ->
                                        handlePen(touched, event)
                                        false
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(105.dp)
                        )
                        Text("Hover, press the side button, tilt and draw on the blue surface.")
                    }
                    item {
                        Text(if (armed) "Command Mode armed" else "Command Mode disarmed")
                        if (preferences.gestures) {
                            Text("Slowly draw left edge to right to enter. Draw right to left to exit.")
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(enabled = !saving, onClick = {
                                pen.disarm()
                                savePreferences { settings.gestures(!preferences.gestures) }
                            }) { Text(if (preferences.gestures) "Disable gestures" else "Enable gestures") }
                            if (armed) TextButton(onClick = pen::disarm) { Text("Disarm") }
                        }
                        val pressure = latest?.pressure?.normalized(preferences.calibration.pressure)
                        val tilt = latest?.tilt?.normalized(preferences.calibration.tilt)
                        Text("Normalized pressure ${formatAxis(pressure)} · tilt ${formatAxis(tilt)}")
                        val draft = calibrationDraft
                        if (draft != null) Text("Draw lightly and firmly at different angles, then save.")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(enabled = !saving, onClick = {
                                if (draft == null) {
                                    pen.disarm()
                                    calibrationDraft = Calibration()
                                } else {
                                    calibrationDraft = null
                                    val prior = preferences.calibration
                                    if (draft.pressure?.valid != true && draft.tilt?.valid != true) {
                                        record("Calibration needs two distinct samples on an axis")
                                    } else savePreferences {
                                        settings.calibration(Calibration(
                                            draft.pressure?.takeIf { it.valid } ?: prior.pressure,
                                            draft.tilt?.takeIf { it.valid } ?: prior.tilt
                                        ))
                                    }
                                }
                            }) { Text(if (draft == null) "Calibrate pen" else "Save calibration") }
                            TextButton(enabled = !saving, onClick = {
                                calibrationDraft = null
                                savePreferences { settings.calibration(Calibration()) }
                            }) { Text("Reset calibration") }
                        }
                    }
                    if (armed) {
                        item {
                            Text("Phone controls", style = MaterialTheme.typography.titleMedium)
                            Text("Recent apps and Quick settings require the optional accessibility service.")
                        }
                        items(PhoneCommand.entries, key = { it.name }) { command ->
                            OutlinedButton(onClick = { executePhoneCommand(command) }) {
                                Text(command.label)
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = ::inspectBattery) { Text("Pen battery") }
                            OutlinedButton(onClick = ::toggleSlot) { Text("Toggle slot probe") }
                        }
                        OutlinedButton(onClick = {
                            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        }) { Text("Accessibility settings") }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { gesture(false) }) { Text("Test tap") }
                            Button(onClick = { gesture(true) }) { Text("Test swipe") }
                        }
                        Button(onClick = { shizuku.inspect(true) }) { Text("Check optional Shizuku") }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = ::startRaw) { Text("Raw SDK test") }
                            TextButton(onClick = { raw?.stop() }) { Text("Stop raw SDK") }
                        }
                        TextButton(onClick = trace::clear) { Text("Clear trace") }
                    }
                    items(entries.asReversed()) { Text(it, style = MaterialTheme.typography.bodySmall) }
                }
            }
        }
    }

    private fun record(message: String) = trace.add("${SystemClock.elapsedRealtime()} ms  $message")

    override fun onResume() {
        super.onResume()
        record("Activity resumed")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("showingNotes", showingNotes)
        super.onSaveInstanceState(outState)
    }

    override fun onPause() {
        pen.disarm()
        calibrationDraft = null
        record("Activity paused")
        super.onPause()
    }

    override fun onStop() {
        record("Activity stopped")
        super.onStop()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) {
            pen.disarm()
            calibrationDraft = null
        }
        record("Window focus=$hasFocus")
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        sample(event)
        return super.dispatchTouchEvent(event)
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        sample(event)
        return super.dispatchGenericMotionEvent(event)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        sampleKey(event)
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        sampleKey(event)
        return super.onKeyUp(keyCode, event)
    }

    private fun sampleKey(event: KeyEvent) {
        if (event.keyCode == KeyEvent.KEYCODE_F9 || event.keyCode == KeyEvent.KEYCODE_F10 ||
            event.keyCode == KeyEvent.KEYCODE_STYLUS_BUTTON_PRIMARY ||
            event.keyCode == KeyEvent.KEYCODE_STYLUS_BUTTON_SECONDARY) {
            record("Key candidate ${KeyEvent.keyCodeToString(event.keyCode)} action=${event.action} source=${event.source} device=${event.deviceId} focus=${hasWindowFocus()}")
        }
    }

    private fun executePhoneCommand(command: PhoneCommand) {
        val success = try {
            phoneControls.execute(command, pen.armed.value)
        } catch (_: SecurityException) {
            false
        }
        record("${command.label}: ${if (success) "requested" else "unavailable"}")
    }

    private fun savePreferences(write: suspend () -> Unit) {
        saving = true
        lifecycleScope.launch {
            try {
                write()
            } catch (_: IOException) {
                record("Could not save pen settings")
            } finally {
                saving = false
            }
        }
    }

    private fun formatAxis(value: Float?) = value?.let { "%.2f".format(it) } ?: "unknown"

    private fun handlePen(view: View, event: MotionEvent) {
        if (event.actionMasked == MotionEvent.ACTION_CANCEL || event.pointerCount != 1 ||
            (event.flags and MotionEvent.FLAG_CANCELED) != 0) {
            pen.disarm()
            return
        }
        if (!hasWindowFocus() || view.width == 0 || view.height == 0) return
        val stylus = event.getToolType(0)
        if (stylus != MotionEvent.TOOL_TYPE_STYLUS && stylus != MotionEvent.TOOL_TYPE_ERASER) return
        val action = when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> PenAction.DOWN
            MotionEvent.ACTION_MOVE -> PenAction.MOVE
            MotionEvent.ACTION_UP -> PenAction.UP
            MotionEvent.ACTION_HOVER_ENTER -> PenAction.HOVER_ENTER
            MotionEvent.ACTION_HOVER_MOVE -> PenAction.HOVER_MOVE
            MotionEvent.ACTION_HOVER_EXIT -> PenAction.HOVER_EXIT
            MotionEvent.ACTION_BUTTON_PRESS, MotionEvent.ACTION_BUTTON_RELEASE -> PenAction.BUTTON
            else -> return
        }
        fun axis(axis: Int, history: Int?): PenAxis? {
            val range = event.device?.getMotionRange(axis, event.source) ?: return null
            val value = if (history == null) event.getAxisValue(axis, 0)
                else event.getHistoricalAxisValue(axis, 0, history)
            return PenAxis(value, AxisRange(range.min, range.max))
        }
        fun send(kind: PenAction, history: Int?) {
            val sample = PenSample(
                kind, event.deviceId, event.getPointerId(0), event.source,
                stylus == MotionEvent.TOOL_TYPE_ERASER,
                if (history == null) event.eventTime else event.getHistoricalEventTime(history),
                (if (history == null) event.x else event.getHistoricalX(0, history)) / view.width,
                (if (history == null) event.y else event.getHistoricalY(0, history)) / view.height,
                axis(MotionEvent.AXIS_PRESSURE, history), axis(MotionEvent.AXIS_TILT, history),
                event.buttonState
            )
            if (!sample.eraser && (kind == PenAction.DOWN || kind == PenAction.MOVE)) {
                calibrationDraft = calibrationDraft?.observe(sample)
            }
            pen.accept(sample, preferences.gestures && !saving && calibrationDraft == null &&
                event.isFromSource(InputDevice.SOURCE_STYLUS))
        }
        if (action == PenAction.MOVE) {
            repeat(event.historySize) { send(PenAction.MOVE, it) }
        }
        send(action, null)
    }

    private fun sample(event: MotionEvent) {
        val index = event.actionIndex
        val tool = event.getToolType(index)
        val isPen = tool == MotionEvent.TOOL_TYPE_STYLUS || tool == MotionEvent.TOOL_TYPE_ERASER
        val view = target ?: return
        val location = IntArray(2).also(view::getLocationOnScreen)
        val inside = event.rawX >= location[0] && event.rawX < location[0] + view.width &&
            event.rawY >= location[1] && event.rawY < location[1] + view.height
        if (!isPen && !inside) return
        val action = event.actionMasked
        if (action == MotionEvent.ACTION_MOVE || action == MotionEvent.ACTION_HOVER_MOVE) {
            if (event.eventTime - lastMove < 80) return
            lastMove = event.eventTime
        }
        val device = event.device
        fun axis(axis: Int): String {
            val range = device?.getMotionRange(axis, event.source) ?: return "unadvertised"
            return "%.3f [%.2f..%.2f]".format(event.getAxisValue(axis, index), range.min, range.max)
        }
        record("${MotionEvent.actionToString(event.action)} pen=$isPen tool=$tool source=${event.source} " +
            "buttons=${event.buttonState} changed=${event.actionButton} pressure=${axis(MotionEvent.AXIS_PRESSURE)} " +
            "tilt=${axis(MotionEvent.AXIS_TILT)} distance=${axis(MotionEvent.AXIS_DISTANCE)}")
    }

    private fun startRaw() {
        try {
            val probe = raw ?: (Class.forName("dev.spen.diagnostic.SamsungRawProbe")
                .getConstructor(android.app.Activity::class.java, kotlin.jvm.functions.Function1::class.java)
                .newInstance(this, ::record) as RawProbe).also { raw = it }
            probe.start()
        } catch (_: ClassNotFoundException) {
            record("Raw Samsung SDK unavailable in this APK")
        } catch (error: ReflectiveOperationException) {
            record("Raw SDK initialization failed: ${error.javaClass.simpleName}")
        } catch (error: LinkageError) {
            record("Raw SDK linkage failed: ${error.javaClass.simpleName}")
        }
    }

    private fun toggleSlot() {
        if (observingSlot) unregisterReceiver(slot)
        else registerReceiver(slot, IntentFilter("com.samsung.pen.INSERT"), RECEIVER_EXPORTED)
        observingSlot = !observingSlot
        record("Candidate OEM slot observer=$observingSlot. Incoming signals are untrusted.")
    }

    private fun inspectBattery() {
        var count = 0
        for (id in InputDevice.getDeviceIds()) {
            val device = InputDevice.getDevice(id) ?: continue
            if (!device.supportsSource(InputDevice.SOURCE_STYLUS)) continue
            count++
            val battery = device.batteryState
            val capacity = battery.capacity
            record("Stylus-capable input id=$id battery present=${battery.isPresent} " +
                "capacity=${if (battery.isPresent && capacity.isFinite() && capacity in 0f..1f) capacity else "unknown"}")
        }
        if (count == 0) record("No input device advertises SOURCE_STYLUS")
    }

    private fun gesture(swipe: Boolean) {
        val service = GestureProbe.connected
        val view = target
        if (service == null || view == null || !hasWindowFocus() || !view.isShown || view.width < 4) {
            record("Gesture unavailable. Enable the service and keep the test surface visible.")
            return
        }
        val visible = android.graphics.Rect()
        if (!view.getLocalVisibleRect(visible) || visible.width() != view.width ||
            visible.height() != view.height) {
            record("Gesture blocked. Show the entire blue surface.")
            return
        }
        val location = IntArray(2).also(view::getLocationOnScreen)
        val x = location[0] + view.width / 4f
        val endX = if (swipe) x + view.width / 2f else x
        service.dispatch(x, location[1] + view.height / 2f, endX) {
            record("Accessibility ${if (swipe) "swipe" else "tap"} $it")
        }
    }

    override fun onDestroy() {
        if (observingSlot) unregisterReceiver(slot)
        raw?.stop()
        shizuku.stop()
        super.onDestroy()
    }
}
