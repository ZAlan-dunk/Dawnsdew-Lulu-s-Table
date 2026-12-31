package com.dawns.tingstable.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ThemeModeTest {
    @Test
    public void defaultsToLightForUnknownValues() {
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromId("unknown"));
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromId(null));
    }

    @Test
    public void modesHaveStableIdsAndDarkState() {
        assertEquals("light", ThemeMode.LIGHT.id());
        assertEquals("night", ThemeMode.NIGHT.id());
        assertEquals("plum", ThemeMode.PLUM.id());
        assertEquals("peach", ThemeMode.PEACH.id());
        assertEquals("sea", ThemeMode.SEA.id());
        assertEquals("star", ThemeMode.STAR.id());
        assertFalse(ThemeMode.LIGHT.isDark());
        assertTrue(ThemeMode.NIGHT.isDark());
        assertFalse(ThemeMode.PLUM.isDark());
        assertFalse(ThemeMode.PEACH.isDark());
        assertFalse(ThemeMode.SEA.isDark());
        assertTrue(ThemeMode.STAR.isDark());
    }

    @Test
    public void minimalistBaselinesDisableAmbientEffectsWhileThematicSkinsEnableThem() {
        assertTrue(ThemeMode.LIGHT.isMinimalist());
        assertTrue(ThemeMode.NIGHT.isMinimalist());
        assertFalse(ThemeMode.LIGHT.supportsAmbientFx());
        assertFalse(ThemeMode.NIGHT.supportsAmbientFx());

        assertFalse(ThemeMode.PLUM.isMinimalist());
        assertTrue(ThemeMode.PLUM.supportsAmbientFx());
        assertTrue(ThemeMode.PEACH.supportsAmbientFx());
        assertTrue(ThemeMode.SEA.supportsAmbientFx());
        assertTrue(ThemeMode.STAR.supportsAmbientFx());
    }

    @Test
    public void fromIdSupportsLegacyDarkAliasAndAllSixSkins() {
        assertEquals(ThemeMode.NIGHT, ThemeMode.fromId("dark"));
        for (ThemeMode mode : ThemeMode.values()) {
            assertEquals(mode, ThemeMode.fromId(mode.id()));
        }
    }

    @Test
    public void toggleReturnsTheOtherSkin() {
        assertEquals(ThemeMode.NIGHT, ThemeMode.LIGHT.toggle());
        assertEquals(ThemeMode.LIGHT, ThemeMode.NIGHT.toggle());
        assertEquals(ThemeMode.LIGHT, ThemeMode.STAR.toggle());
    }
}
