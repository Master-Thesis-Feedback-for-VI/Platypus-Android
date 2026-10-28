package com.github.dayvil.platypus_android.ui

import org.junit.Assert.*
import org.junit.Test

class SettingsViewModelTest {
    @Test fun newProfilesUseLocalizedBaseAndFirstAvailableNumber() {
        for (baseName in listOf("New Profile", "Neues Profil")) {
            val model = SettingsViewModel()
            model.addProfile(baseName)
            val first = model.profiles.last()
            model.addProfile(baseName)
            assertEquals("$baseName - 1", first.name)
            assertEquals("$baseName - 2", model.profiles.last().name)
            model.deleteProfile(first.id)
            model.addProfile(baseName)
            assertEquals("$baseName - 1", model.profiles.last().name)
        }
    }

    @Test fun lastProfileCannotBeDeleted() {
        val model = SettingsViewModel()
        val remainingId = model.profiles.first().id
        model.profiles.drop(1).forEach { model.deleteProfile(it.id) }
        model.deleteProfile(remainingId)
        assertEquals(1, model.profiles.size)
        assertEquals(remainingId, model.activeId)
    }

    @Test fun activationCyclesAndDeletionCanBeUndone() {
        val model = SettingsViewModel()
        val initialCount = model.profiles.size
        model.addProfile("Profile")
        model.cycle(-1)
        val active = model.activeId
        assertEquals("Profile - 1", model.activeProfile.name)
        model.deleteProfile(active)
        assertEquals(0, model.activeId)
        model.undoDelete()
        assertEquals(initialCount + 1, model.profiles.size)
        assertFalse(model.canUndo)
        model.cycle(-1)
        assertEquals(active, model.activeId)
    }

    @Test fun namesMustBeNonemptyAndUnique() {
        val model = SettingsViewModel()
        model.addProfile("Profile")
        val id = model.profiles.last().id
        assertFalse(model.rename(id, "  "))
        assertFalse(model.rename(id, model.profiles.first().name))
        assertTrue(model.rename(id, "  Outdoors  "))
        assertEquals("Outdoors", model.profiles.last().name)
    }

    @Test fun locationSettingsCopyDefaultsButRemainIndependentAndSurviveDisabling() {
        val model = SettingsViewModel()
        val customized = DetectionSettings(volume = .8f)
        model.changeDetection(0, null, Detection.Person, customized)
        model.enableLocation(0, Location.Forest, true)
        assertEquals(customized, model.activeProfile.overrides[Location.Forest]?.get(Detection.Person))
        model.changeDetection(0, Location.Forest, Detection.Person, customized.copy(volume = .2f))
        assertEquals(.8f, model.activeProfile.defaults.getValue(Detection.Person).volume)
        model.enableLocation(0, Location.Forest, false)
        model.enableLocation(0, Location.Forest, true)
        assertEquals(.2f, model.activeProfile.overrides.getValue(Location.Forest).getValue(Detection.Person).volume)
    }

    @Test fun undoHandlesNamesReusedByNewProfiles() {
        val model = SettingsViewModel()
        model.addProfile("Profile")
        model.deleteProfile(model.profiles.last().id)
        model.addProfile("Profile")
        model.undoDelete()
        assertEquals(model.profiles.size, model.profiles.map { it.name }.distinct().size)
    }

    @Test fun addedProfileIdsStayUniqueAcrossDeletionAndUndo() {
        val model = SettingsViewModel()
        val initialIds = model.profiles.map { it.id }.toSet()
        model.addProfile("New Profile")
        val addedId = model.profiles.last().id
        assertFalse(addedId in initialIds)
        model.deleteProfile(addedId)
        model.addProfile("New Profile")
        assertNotEquals(addedId, model.profiles.last().id)
        model.undoDelete()
        assertEquals(model.profiles.size, model.profiles.map { it.id }.distinct().size)
    }
}
