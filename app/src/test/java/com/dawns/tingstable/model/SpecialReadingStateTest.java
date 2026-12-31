package com.dawns.tingstable.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SpecialReadingStateTest {
    @Test
    public void roundTripPreservesScrollPositionOffsetAnchorAndGridMode() throws Exception {
        SpecialReadingState state = SpecialReadingState.empty("feng")
                .withAnchor(47, -36, "99409", 47, "板栗烧鸡", 123456L)
                .withGridMode(true, 123999L);

        SpecialReadingState parsed = SpecialReadingState.fromJson("feng", state.toJson());

        assertEquals("feng", parsed.specialId);
        assertEquals(47, parsed.position);
        assertEquals(-36, parsed.offsetPx);
        assertEquals("99409", parsed.lastRecipeId);
        assertEquals(47, parsed.lastRecipeIndex);
        assertEquals("板栗烧鸡", parsed.lastRecipeTitle);
        assertTrue(parsed.gridMode);
        assertTrue(parsed.hasAnchor());
        assertTrue(parsed.hasScrollPosition());
    }

    @Test
    public void emptyStateHasNoAnchorAndZeroScroll() {
        SpecialReadingState empty = SpecialReadingState.empty("feng");
        assertFalse(empty.hasAnchor());
        assertFalse(empty.hasScrollPosition());
        assertEquals(0, empty.position);
        assertEquals(-1, empty.lastRecipeIndex);
    }
}
