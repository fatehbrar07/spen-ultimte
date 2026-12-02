package dev.spen.diagnostic

import org.junit.Assert.assertEquals
import org.junit.Test

class TraceTest {
    @Test fun keepsNewestEntriesInOrder() {
        val trace = Trace(2)
        listOf("a", "b", "c").forEach(trace::add)
        assertEquals(listOf("b", "c"), trace.entries.value)
    }

    @Test fun clearRemovesAllEntries() {
        val trace = Trace(2)
        trace.add("sample")
        trace.clear()
        assertEquals(emptyList<String>(), trace.entries.value)
    }
}
