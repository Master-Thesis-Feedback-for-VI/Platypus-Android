package com.github.dayvil.platypus_android.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.github.dayvil.platypus_android.R

enum class Detection(val label: Int) {
    Person(R.string.person), Car(R.string.car), Cyclist(R.string.cyclist),
    Bicycle(R.string.bicycle), Bench(R.string.bench),
}

enum class Location(val label: Int) {
    Forest(R.string.forest), Outside(R.string.outside), Inside(R.string.inside),
    Street(R.string.street), Pedestrian(R.string.pedestrian), Intersection(R.string.intersection),
    Elevator(R.string.elevator), Parking(R.string.parking), Railway(R.string.railway),
}

enum class Sound(val label: Int) {
    Earcon(R.string.earcon), Speech(R.string.text_to_speech), Off(R.string.off),
}

data class DetectionSettings(
    val sound: Sound = Sound.Earcon,
    val volume: Float = .5f,
    val haptics: Boolean = true,
    val intensity: Float = .5f,
    val direction: Boolean = false,
    val distance: Boolean = false,
    val group: Boolean = false,
)

data class PrototypeProfile(
    val id: Int,
    val name: String,
    val defaults: Map<Detection, DetectionSettings> = Detection.entries.associateWith { DetectionSettings() },
    val enabledLocations: Set<Location> = emptySet(),
    val overrides: Map<Location, Map<Detection, DetectionSettings>> = emptyMap(),
)

/** In-memory UI state only: no detection, audio, vibration, or storage services. */
class SettingsViewModel : ViewModel() {
    var profiles by mutableStateOf(listOf(
        PrototypeProfile(0, "Nur Sprache"),
        PrototypeProfile(1, "Nur Ton"),
        PrototypeProfile(2, "Nur Vibration"),
        PrototypeProfile(3, "Minimal"),
        PrototypeProfile(4, "Bitte Löschen"),
        PrototypeProfile(5, "Alles Aus"),
        PrototypeProfile(6, "Volle Information"),
    ))
        private set
    var activeId by mutableIntStateOf(0)
        private set
    private var nextId = (profiles.maxOfOrNull { it.id } ?: -1) + 1
    private var deleted = emptyList<Pair<Int, PrototypeProfile>>()
    var canUndo by mutableStateOf(false)
        private set

    val activeProfile: PrototypeProfile get() = profiles.first { it.id == activeId }

    fun addProfile(baseName: String) {
        var number = 1
        while (profiles.any { it.name == "$baseName - $number" }) number++
        profiles = listOf(PrototypeProfile(nextId++, "$baseName - $number")) + profiles
    }

    fun activate(id: Int) {
        if (profiles.any { it.id == id }) activeId = id
    }

    fun cycle(offset: Int) {
        val index = profiles.indexOfFirst { it.id == activeId }
        activeId = profiles[Math.floorMod(index + offset, profiles.size)].id
    }

    fun deleteProfile(id: Int) {
        if (profiles.size <= 1) return
        val index = profiles.indexOfFirst { it.id == id }
        if (index < 0) return
        deleted = deleted + (index to profiles[index])
        profiles = profiles.filterNot { it.id == id }
        if (activeId == id) activeId = profiles.first().id
        canUndo = true
    }

    fun undoDelete() {
        val (index, profile) = deleted.lastOrNull() ?: return
        // A name may have been reused while this profile was in the undo stack.
        var name = profile.name
        var suffix = 2
        while (profiles.any { it.name == name }) name = "${profile.name} (${suffix++})"
        profiles = profiles.toMutableList().apply { add(index.coerceAtMost(size), profile.copy(name = name)) }
        deleted = deleted.dropLast(1)
        canUndo = deleted.isNotEmpty()
    }

    fun rename(id: Int, name: String): Boolean {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || profiles.any { it.id != id && it.name == trimmed }) return false
        update(id) { it.copy(name = trimmed) }
        return true
    }

    fun enableLocation(id: Int, location: Location, enabled: Boolean) = update(id) { profile ->
        profile.copy(
            enabledLocations = if (enabled) profile.enabledLocations + location else profile.enabledLocations - location,
            overrides = if (enabled && location !in profile.overrides) {
                profile.overrides + (location to profile.defaults.toMap())
            } else profile.overrides,
        )
    }

    fun changeDetection(id: Int, location: Location?, detection: Detection, value: DetectionSettings) = update(id) { profile ->
        if (location == null) profile.copy(defaults = profile.defaults + (detection to value))
        else profile.copy(overrides = profile.overrides +
            (location to ((profile.overrides[location] ?: profile.defaults) + (detection to value))))
    }

    private fun update(id: Int, transform: (PrototypeProfile) -> PrototypeProfile) {
        profiles = profiles.map { if (it.id == id) transform(it) else it }
    }
}
