package com.dawns.tingstable.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class RecipeStepTimersTest {
    @Test
    public void extractsMinutesRangeHoursAndSeconds() {
        assertEquals(600, RecipeStepTimers.extractSeconds("猪里脊切丝，腌制10分钟。"));
        assertEquals(480, RecipeStepTimers.extractSeconds("水开上锅蒸8至10分钟。"));
        assertEquals(1800, RecipeStepTimers.extractSeconds("小火慢炖半小时至入味。"));
        assertEquals(3600, RecipeStepTimers.extractSeconds("炖煮1小时。"));
        assertEquals(30, RecipeStepTimers.extractSeconds("生菜焯水30秒即可。"));
        assertEquals(0, RecipeStepTimers.extractSeconds("热锅下油翻炒均匀出锅。"));
    }

    @Test
    public void formatsMinutesAndHoursCleanly() {
        assertEquals("00:30", RecipeStepTimers.formatCountdown(30));
        assertEquals("10:00", RecipeStepTimers.formatCountdown(600));
        assertEquals("1:00:05", RecipeStepTimers.formatCountdown(3605));
    }
}
