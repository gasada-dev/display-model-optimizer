package dev.nodelll.displaymodeloptimizer;

import java.util.Properties;
import java.util.Set;

public record SettingsValues(boolean enabled, int minimumListSize, int verifyEvery,
                             boolean cacheBlockDisplayModels, int modelCacheLimit, int displayRenderDistance,
                             boolean cullOccludedDisplays, boolean cullOffscreenDisplays,
                             boolean cacheBlockDisplayGeometry, boolean debugHud) {
    public static final int UNLIMITED_DISPLAY_DISTANCE = 0;
    public static final int MAX_DISPLAY_DISTANCE = 50;
    private static final String UNLIMITED = "unlimited";
    public static final SettingsValues DEFAULTS = new SettingsValues(true, 32, 256, true, 1024, 18, true, true, true, false);
    public static final Set<String> KEYS = Set.of("enabled", "minimumListSize", "verifyEvery",
            "cacheBlockDisplayModels", "modelCacheLimit", "displayRenderDistance", "cullOccludedDisplays", "cullOffscreenDisplays",
            "cacheBlockDisplayGeometry", "debugHud");
    // Keep recognizing complete configurations written before the off-screen option existed.
    public static final Set<String> TRANSFER_KEYS = Set.of("enabled", "minimumListSize", "verifyEvery",
            "cacheBlockDisplayModels", "modelCacheLimit", "displayRenderDistance", "cullOccludedDisplays");

    // Retain the constructor used by existing benchmark helpers and older integrations.
    public SettingsValues(boolean enabled, int minimumListSize, int verifyEvery,
                          boolean cacheBlockDisplayModels, int modelCacheLimit, int displayRenderDistance,
                          boolean cullOccludedDisplays, boolean cullOffscreenDisplays, boolean cacheBlockDisplayGeometry) {
        this(enabled, minimumListSize, verifyEvery, cacheBlockDisplayModels, modelCacheLimit,
                normalizeLimitedDistance(displayRenderDistance), cullOccludedDisplays, cullOffscreenDisplays,
                cacheBlockDisplayGeometry, false);
    }

    public SettingsValues(boolean enabled, int minimumListSize, int verifyEvery,
                          boolean cacheBlockDisplayModels, int modelCacheLimit, int displayRenderDistance,
                          boolean cullOccludedDisplays, boolean cullOffscreenDisplays) {
        this(enabled, minimumListSize, verifyEvery, cacheBlockDisplayModels, modelCacheLimit, displayRenderDistance,
                cullOccludedDisplays, cullOffscreenDisplays, true);
    }

    public SettingsValues(boolean enabled, int minimumListSize, int verifyEvery,
                          boolean cacheBlockDisplayModels, int modelCacheLimit, int displayRenderDistance,
                          boolean cullOccludedDisplays) {
        this(enabled, minimumListSize, verifyEvery, cacheBlockDisplayModels, modelCacheLimit, displayRenderDistance,
                cullOccludedDisplays, true);
    }

    public SettingsValues(boolean enabled, int minimumListSize, int verifyEvery,
                          boolean cacheBlockDisplayModels, int modelCacheLimit, int displayRenderDistance) {
        this(enabled, minimumListSize, verifyEvery, cacheBlockDisplayModels, modelCacheLimit, displayRenderDistance, true);
    }

    public SettingsValues {
        minimumListSize = clamp(minimumListSize, 65536);
        verifyEvery = clamp(verifyEvery, 1048576);
        modelCacheLimit = clamp(modelCacheLimit, 16384);
        if (displayRenderDistance != UNLIMITED_DISPLAY_DISTANCE)
            displayRenderDistance = normalizeLimitedDistance(displayRenderDistance);
    }

    public static SettingsValues from(Properties values) {
        int distance = UNLIMITED.equalsIgnoreCase(values.getProperty("displayRenderDistance", "").trim())
                ? UNLIMITED_DISPLAY_DISTANCE : normalizeLimitedDistance(integer(values, "displayRenderDistance", 18));
        return new SettingsValues(bool(values, "enabled", true), integer(values, "minimumListSize", 32),
                integer(values, "verifyEvery", 256), bool(values, "cacheBlockDisplayModels", true),
                integer(values, "modelCacheLimit", 1024), distance,
                bool(values, "cullOccludedDisplays", true), bool(values, "cullOffscreenDisplays", true),
                bool(values, "cacheBlockDisplayGeometry", true), bool(values, "debugHud", false));
    }

    public void writeTo(Properties values) {
        values.setProperty("enabled", Boolean.toString(enabled));
        values.setProperty("minimumListSize", Integer.toString(minimumListSize));
        values.setProperty("verifyEvery", Integer.toString(verifyEvery));
        values.setProperty("cacheBlockDisplayModels", Boolean.toString(cacheBlockDisplayModels));
        values.setProperty("modelCacheLimit", Integer.toString(modelCacheLimit));
        values.setProperty("displayRenderDistance", displayRenderDistance == UNLIMITED_DISPLAY_DISTANCE
                ? UNLIMITED : Integer.toString(displayRenderDistance));
        values.setProperty("cullOccludedDisplays", Boolean.toString(cullOccludedDisplays));
        values.setProperty("cullOffscreenDisplays", Boolean.toString(cullOffscreenDisplays));
        values.setProperty("cacheBlockDisplayGeometry", Boolean.toString(cacheBlockDisplayGeometry));
        values.setProperty("debugHud", Boolean.toString(debugHud));
    }

    private static int normalizeLimitedDistance(int value) {
        return value <= 0 ? MAX_DISPLAY_DISTANCE : Math.min(value, MAX_DISPLAY_DISTANCE);
    }

    private static int integer(Properties values, String key, int fallback) {
        try { return Integer.parseInt(values.getProperty(key, Integer.toString(fallback)).trim()); }
        catch (NumberFormatException e) { return fallback; }
    }

    private static boolean bool(Properties values, String key, boolean fallback) {
        String value = values.getProperty(key, Boolean.toString(fallback)).trim();
        return value.equalsIgnoreCase("true") || (!value.equalsIgnoreCase("false") && fallback);
    }

    private static int clamp(int value, int maximum) {
        return Math.max(0, Math.min(maximum, value));
    }
}
