package dev.spen.diagnostic

import org.junit.Assert.*
import org.junit.Test

class ImageRegionTest {
    @Test fun reverseDragIsSortedAndClamped() {
        assertEquals(PixelRegion(20, 0, 100, 40),
            ImageRegion(1.5f, .8f, .2f, -.5f).pixels(100, 50))
    }

    @Test fun rejectsEmptyAndInvalidRegions() {
        assertNull(ImageRegion(.2f, .1f, .2f, .8f).pixels(100, 100))
        assertNull(ImageRegion(0f, 0f, Float.NaN, 1f).pixels(100, 100))
    }
}
