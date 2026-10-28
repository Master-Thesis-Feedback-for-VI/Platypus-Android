package com.github.dayvil.platypus_android.ui

import org.junit.Assert.*
import org.junit.Test

class SettingsViewModelTest {
    @Test fun newProfilesUseLocalizedBaseAndFirstAvailableNumber() {
        for (baseName in listOf("New Profile", "Neues Profil")) {
            val model = SettingsViewModel()
            model.addProfile(baseName)
            model.addProfile(baseName)
            assertEquals("$baseName - 1", model.profiles[1].name)
            assertEquals("$baseName - 2", model.profiles[2].name)
            model.deleteProfile(1)
            model.addProfile(baseName)
            assertEquals("$baseName - 1", model.profiles.last().name)
        }
    }

    @Test fun lastProfileCannotBeDeleted() {
        val model = SettingsViewModel()
        model.deleteProfile(0)
        assertEquals(1, model.profiles.size)
        assertFalse(model.canUndo)
    }

    @Test fun activationCyclesAndDeletionCanBeUndone() {
        val model = SettingsViewModel()
        model.addProfile("Profile")
        model.cycle(-1)
        val active = model.activeId
        assertEquals("Profile - 1", model.activeProfile.name)
        model.deleteProfile(active)
        assertEquals(0, model.activeId)
        model.undoDelete()
        assertEquals(2, model.profiles.size)
        assertFalse(model.canUndo)
        model.cycle(1)
        assertEquals(active, model.activeId)
    }

    @Test fun namesMustBeNonemptyAndUnique() {
        val model = SettingsViewModel()
        model.addProfile("Profile")
        assertFalse(model.rename(1, "  "))
        assertFalse(model.rename(1, "Default"))
        assertTrue(model.rename(1, "  Outdoors  "))
        assertEquals("Outdoors", model.profiles[1].name)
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
        model.deleteProfile(1)
        model.addProfile("Profile")
        model.undoDelete()
        assertEquals(model.profiles.size, model.profiles.map { it.name }.distinct().size)
    }
}
