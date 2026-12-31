package com.dawns.tingstable.util;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Extracts cooking timer durations from Chinese recipe step text. */
public final class RecipeStepTimers {
    private static final Pattern MINUTES_PATTERN = Pattern.compile(
            "(\\d{1,3})\\s*(?:[至到\\-~～]\\s*\\d{1,3}\\s*)?分钟");
    private static final Pattern HOURS_PATTERN = Pattern.compile(
            "(\\d{1,2})\\s*(?:[至到\\-~～]\\s*\\d{1,2}\\s*)?(?:个)?小时");
    private static final Pattern SECONDS_PATTERN = Pattern.compile(
            "(\\d{1,3})\\s*(?:[至到\\-~～]\\s*\\d{1,3}\\s*)?秒");

    private RecipeStepTimers() { }

    public static int extractSeconds(String step) {
        if (step == null || step.trim().isEmpty()) return 0;
        String text = step.trim();
        Matcher minutes = MINUTES_PATTERN.matcher(text);
        if (minutes.find()) {
            return clamp(parseInt(minutes.group(1)) * 60);
        }
        if (text.contains("半小时") || text.contains("半个小时")) {
            return 1800;
        }
        Matcher hours = HOURS_PATTERN.matcher(text);
        if (hours.find()) {
            return clamp(parseInt(hours.group(1)) * 3600);
        }
        Matcher seconds = SECONDS_PATTERN.matcher(text);
        if (seconds.find()) {
            return clamp(parseInt(seconds.group(1)));
        }
        return 0;
    }

    public static String formatCountdown(int totalSeconds) {
        int clamped = Math.max(0, totalSeconds);
        int hours = clamped / 3600;
        int minutes = (clamped % 3600) / 60;
        int seconds = clamped % 60;
        if (hours > 0) {
            return String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format(Locale.US, "%02d:%02d", minutes, seconds);
    }

    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (Exception ignored) {
            return 0;
        }
    }

    private static int clamp(int seconds) {
        if (seconds < 10) return 0;
        return Math.min(seconds, 14_400);
    }
}
