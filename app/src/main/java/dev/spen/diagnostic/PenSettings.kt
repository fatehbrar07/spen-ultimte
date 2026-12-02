package dev.spen.diagnostic

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.penData by preferencesDataStore("pen_input")

data class PenPreferences(val gestures: Boolean = false, val calibration: Calibration = Calibration())

class PenSettings(context: Context) {
    private val store = context.applicationContext.penData
    val preferences = store.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }.map {
        PenPreferences(it[GESTURES] ?: false, Calibration(read(it, PRESSURE), read(it, TILT)))
    }

    suspend fun gestures(enabled: Boolean) {
        store.edit { it[GESTURES] = enabled }
    }

    suspend fun calibration(calibration: Calibration) {
        store.edit {
            write(it, PRESSURE, calibration.pressure)
            write(it, TILT, calibration.tilt)
        }
    }

    private fun read(prefs: Preferences, key: Preferences.Key<String>): AxisRange? {
        val parts = prefs[key]?.split(',') ?: return null
        if (parts.size != 2) return null
        val low = parts[0].toFloatOrNull() ?: return null
        val high = parts[1].toFloatOrNull() ?: return null
        return AxisRange(low, high).takeIf { it.valid }
    }

    private fun write(prefs: MutablePreferences, key: Preferences.Key<String>, range: AxisRange?) {
        if (range?.valid == true) prefs[key] = "${range.min},${range.max}" else prefs.remove(key)
    }

    private companion object {
        val GESTURES = booleanPreferencesKey("command_gestures")
        val PRESSURE = stringPreferencesKey("pressure_range")
        val TILT = stringPreferencesKey("tilt_range")
    }
}
