package dev.nodelll.displaymodeloptimizer.debug;

import dev.nodelll.displaymodeloptimizer.OptimizerSettings;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

public final class DebugHud {
    private static final String PREFIX = "display_model_optimizer.debug.";
    private static final int GREEN = 0xff83f0aa;
    private static final int LABEL = 0xffd3d8df;
    private static final Component TITLE = Component.translatable(PREFIX + "title");
    private static final Component UNAVAILABLE = Component.literal("—");
    private static final String[] KEYS = {"dmo", "total", "items", "blocks", "rendered", "frustum", "occlusion",
            "distance", "geometry_hits", "geometry_memory", "cpu", "frapi", "sodium", "iris"};
    private static final Component[] LABELS = java.util.Arrays.stream(KEYS)
            .map(key -> Component.translatable(PREFIX + key)).toArray(Component[]::new);

    private DebugHud() {}

    @FunctionalInterface public interface Fill { void draw(int x1, int y1, int x2, int y2, int color); }
    @FunctionalInterface public interface Text { void draw(Component text, int x, int y, int color); }

    public static void draw(Font font, int screenWidth, int screenHeight, Fill fill, Text text) {
        DebugMetrics.Snapshot sample = DebugMetrics.latest();
        int rowHeight = font.lineHeight + 2;
        int bottom = 24 + LABELS.length * rowHeight;
        if (screenHeight < bottom + 6) return;
        Component[] values = {
                status(OptimizerSettings.isEnabled() ? "active" : "off"),
                sample == null ? UNAVAILABLE : count(sample.totalDisplays()),
                sample == null ? UNAVAILABLE : count(sample.itemDisplays()),
                sample == null ? UNAVAILABLE : count(sample.blockDisplays()),
                sample == null ? UNAVAILABLE : count(sample.rendered()),
                sample == null ? UNAVAILABLE : count(sample.frustumCulled()),
                sample == null ? UNAVAILABLE : count(sample.occlusionCulled()),
                sample == null ? UNAVAILABLE : count(sample.distanceCulled()),
                sample == null ? UNAVAILABLE : hitRate(sample),
                sample == null ? UNAVAILABLE : decimal("%.2f MiB", sample.estimatedGeometryCacheBytes() / 1048576.0),
                sample == null || sample.sampleMillis() == 0 ? UNAVAILABLE
                        : decimal("%.2f ms", 1000.0 * sample.dmoCpuMillis() / sample.sampleMillis()),
                status(DebugReport.frapiCacheActive() ? "active"
                        : DebugReport.ENVIRONMENT.fabricRendererApi() == null ? "missing" : "off"),
                status(DebugReport.ENVIRONMENT.sodium() == null ? "missing" : "loaded"),
                status(DebugReport.ENVIRONMENT.iris() == null ? "missing" : "loaded")
        };
        int width = font.width(TITLE) + 16;
        for (int i = 0; i < LABELS.length; i++)
            width = Math.max(width, font.width(LABELS[i]) + font.width(values[i]) + 28);
        int right = screenWidth - 6;
        int left = right - width;
        if (left < 6) return;
        fill.draw(left, 6, right, bottom, 0xdd151515);
        text.draw(TITLE, left + 8, 11, GREEN);
        fill.draw(left + 8, 21, right - 8, 22, 0xff454545);
        for (int i = 0; i < LABELS.length; i++) {
            int y = 24 + i * rowHeight;
            text.draw(LABELS[i], left + 8, y, LABEL);
            text.draw(values[i], right - 8 - font.width(values[i]), y, GREEN);
        }
    }

    private static Component count(int value) { return Component.literal(Integer.toString(value)); }
    private static Component decimal(String format, double value) { return Component.literal(String.format(Locale.ROOT, format, value)); }
    private static Component status(String key) { return Component.translatable(PREFIX + key); }

    private static Component hitRate(DebugMetrics.Snapshot sample) {
        long lookups = sample.geometryCacheHits() + sample.geometryCacheMisses();
        return lookups == 0 ? UNAVAILABLE : decimal("%.1f%%", 100.0 * sample.geometryCacheHits() / lookups);
    }
}
