package dev.spen.diagnostic

import kotlin.math.abs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AxisRange(val min: Float, val max: Float) {
    val valid get() = min.isFinite() && max.isFinite() && (max - min).isFinite() && max > min

    fun normalize(value: Float): Float? =
        if (valid && value.isFinite()) (value.coerceIn(min, max) - min) / (max - min) else null

    fun include(value: Float) = AxisRange(minOf(min, value), maxOf(max, value))
}

data class PenAxis(val raw: Float, val advertised: AxisRange) {
    fun normalized(calibration: AxisRange?): Float? =
        if (advertised.valid) (calibration?.takeIf { it.valid } ?: advertised).normalize(raw) else null
}

enum class PenAction { DOWN, MOVE, UP, CANCEL, HOVER_ENTER, HOVER_MOVE, HOVER_EXIT, BUTTON }

data class PenSample(
    val action: PenAction,
    val device: Int,
    val pointer: Int,
    val source: Int,
    val eraser: Boolean,
    val time: Long,
    val x: Float,
    val y: Float,
    val pressure: PenAxis?,
    val tilt: PenAxis?,
    val buttons: Int = 0
)

data class Calibration(val pressure: AxisRange? = null, val tilt: AxisRange? = null) {
    fun observe(sample: PenSample): Calibration {
        fun update(range: AxisRange?, axis: PenAxis?): AxisRange? {
            if (axis == null || !axis.advertised.valid || !axis.raw.isFinite()) return range
            val value = axis.raw.coerceIn(axis.advertised.min, axis.advertised.max)
            return range?.include(value) ?: AxisRange(value, value)
        }
        return Calibration(update(pressure, sample.pressure), update(tilt, sample.tilt))
    }
}

class PenEngine {
    private val mode = MutableStateFlow(false)
    val armed = mode.asStateFlow()
    private val samples = MutableStateFlow<PenSample?>(null)
    val latest = samples.asStateFlow()
    private var start: PenSample? = null

    fun disarm() {
        start = null
        mode.value = false
    }

    fun accept(sample: PenSample, gesturesEnabled: Boolean) {
        samples.value = sample
        if (sample.action == PenAction.CANCEL) {
            disarm()
            return
        }
        if (!gesturesEnabled || sample.eraser) {
            start = null
            return
        }
        if (sample.action == PenAction.DOWN) {
            val fromEdge = if (mode.value) sample.x >= .72f else sample.x <= .28f
            start = sample.takeIf { fromEdge && it.x in 0f..1f && it.y in 0f..1f }
            return
        }
        val origin = start ?: return
        if (sample.action != PenAction.MOVE && sample.action != PenAction.UP) return
        val duration = sample.time - origin.time
        val displacement = (sample.x - origin.x) * if (mode.value) -1 else 1
        if (sample.device != origin.device || sample.pointer != origin.pointer ||
            sample.source != origin.source || duration !in 0L..1500L ||
            sample.x !in 0f..1f || sample.y !in 0f..1f || abs(sample.y - origin.y) > .18f ||
            displacement < -.05f) {
            start = null
            return
        }
        if (sample.action == PenAction.UP) {
            start = null
            val reachedEdge = if (mode.value) sample.x <= .28f else sample.x >= .72f
            if (duration >= 350 && displacement >= .50f && reachedEdge) mode.value = !mode.value
        }
    }
}
