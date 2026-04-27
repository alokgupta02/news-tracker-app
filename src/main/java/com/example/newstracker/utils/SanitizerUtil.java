package com.example.newstracker.utils;

public final class SanitizerUtil {

    private SanitizerUtil() {}

    public static String sanitizeString(String input) {
        if (input == null || input.isBlank()) return null;
        return input.trim().replaceAll("\\s{2,}", " ");
    }

    public static String sanitizeStringStrict(String input) {
        if (input == null || input.isBlank()) return null;
        String trimmed = input.trim().replaceAll("\\s{2,}", " ");
        return trimmed.replaceAll("[^a-zA-Z0-9 .\\-]", "");
    }

    public static Long sanitizeLong(Long input) {
        if (input == null || input <= 0) return null;
        return input;
    }

    public static Double sanitizeDouble(Double input) {
        if (input == null || input < 0) return null;
        return input;
    }
}
