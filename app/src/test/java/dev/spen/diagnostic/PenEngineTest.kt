package dev.spen.diagnostic

import org.junit.Assert.*
import org.junit.Test

class PenEngineTest {
    @Test fun normalizesClampsAndRejectsInvalidAxes() {
        assertEquals(.5f, AxisRange(1f, 3f).normalize(2f))
        assertEquals(1f, AxisRange(1f, 3f).normalize(4f))
        assertNull(AxisRange(1f, 1f).normalize(1f))
        assertNull(AxisRange(0f, 1f).normalize(Float.NaN))
    }

    @Test fun deliberateOppositeStrokesEnterAndExit() {
        val engine = PenEngine()
        fun swipe(start: Float, end: Float) {
            engine.accept(sample(PenAction.DOWN, start, 0), true)
            engine.accept(sample(PenAction.UP, end, 500), true)
        }
        swipe(.2f, .8f)
        assertTrue(engine.armed.value)
        swipe(.8f, .2f)
        assertFalse(engine.armed.value)
    }

    @Test fun rejectsUnarmedInputsAndResetsOnCancel() {
        val engine = PenEngine()
        engine.accept(sample(PenAction.DOWN, .2f, 0), false)
        engine.accept(sample(PenAction.UP, .8f, 500), true)
        assertFalse(engine.armed.value)
        engine.accept(sample(PenAction.DOWN, .2f, 0), true)
        engine.accept(sample(PenAction.MOVE, .5f, 200).copy(y = .8f), true)
        engine.accept(sample(PenAction.UP, .8f, 500), true)
        assertFalse(engine.armed.value)
        engine.accept(sample(PenAction.DOWN, .2f, 0), true)
        engine.accept(sample(PenAction.UP, .8f, 500), true)
        assertTrue(engine.armed.value)
        engine.accept(sample(PenAction.CANCEL, .8f, 600), false)
        assertFalse(engine.armed.value)
    }

    @Test fun calibrationCollectsDistinctValuesAndKeepsUnknownAxesUnknown() {
        val advertised = AxisRange(0f, 1f)
        val low = sample(PenAction.DOWN, .2f, 0).copy(pressure = PenAxis(.2f, advertised))
        val high = low.copy(pressure = PenAxis(.8f, advertised))
        val calibration = Calibration().observe(low).observe(high)
        assertEquals(AxisRange(.2f, .8f), calibration.pressure)
        assertNull(calibration.tilt)
        assertEquals(.5f, PenAxis(.5f, advertised).normalized(calibration.pressure)!!, .001f)
    }

    @Test fun rejectsFastSwipeAndPointerChange() {
        val engine = PenEngine()
        engine.accept(sample(PenAction.DOWN, .2f, 0), true)
        engine.accept(sample(PenAction.UP, .8f, 200), true)
        assertFalse(engine.armed.value)
        engine.accept(sample(PenAction.DOWN, .2f, 0), true)
        engine.accept(sample(PenAction.UP, .8f, 500).copy(pointer = 9), true)
        assertFalse(engine.armed.value)
    }

    private fun sample(action: PenAction, x: Float, time: Long) =
        PenSample(action, 1, 2, 3, false, time, x, .4f, null, null)
}
