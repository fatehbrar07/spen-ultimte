package dev.spen.diagnostic

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class Trace(private val limit: Int) {
    private val state = MutableStateFlow<List<String>>(emptyList())
    val entries = state.asStateFlow()

    fun add(entry: String) {
        state.update { (it + entry).takeLast(limit) }
    }

    fun clear() {
        state.value = emptyList()
    }
}
