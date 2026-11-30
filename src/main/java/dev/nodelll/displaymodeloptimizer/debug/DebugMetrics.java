package dev.nodelll.displaymodeloptimizer.debug;

import dev.nodelll.displaymodeloptimizer.GeometryCacheLifecycle;
import dev.nodelll.displaymodeloptimizer.OptimizerSettings;
import dev.nodelll.displaymodeloptimizer.compat.EntityCullingCompat;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.client.renderer.entity.state.DisplayEntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;

public final class DebugMetrics {
    private static final long SAMPLE_INTERVAL = 250_000_000L;
    // Four vertices with position, color, UV, light and normal, excluding mesh/renderer overhead.
    private static final int ESTIMATED_BYTES_PER_QUAD = 4 * 8 * Integer.BYTES;
    private static final AtomicLong CPU_NANOS = new AtomicLong();
    private static final AtomicLong CACHE_HITS = new AtomicLong();
    private static final AtomicLong CACHE_MISSES = new AtomicLong();
    private static volatile boolean collecting;
    private static volatile Snapshot latest;
    private static volatile GeometryUsage geometry = new GeometryUsage(-1, 0);
    private static Thread visibilityThread;
    private static int items, blocks, rendered, frustum, occlusion, distance;
    private static long windowStart;

    private DebugMetrics() {}

    public record Snapshot(int totalDisplays, int itemDisplays, int blockDisplays, int rendered,
                           int frustumCulled, int occlusionCulled, int distanceCulled,
                           long geometryCacheHits, long geometryCacheMisses, long estimatedGeometryCacheBytes,
                           double dmoCpuMillis, double sampleMillis) {}

    private record GeometryUsage(long generation, int quads) {}

    public static Snapshot latest() { return latest; }

    public static void reset() {
        collecting = false;
        latest = null;
        windowStart = 0;
        CPU_NANOS.set(0);
        CACHE_HITS.set(0);
        CACHE_MISSES.set(0);
    }

    public static void beginVisibility() {
        if (!OptimizerSettings.current().debugHud()) return;
        if (!collecting) {
            windowStart = System.nanoTime();
            collecting = true;
        }
        visibilityThread = Thread.currentThread();
        items = blocks = rendered = frustum = occlusion = distance = 0;
    }

    public static void endVisibility() {
        if (visibilityThread != Thread.currentThread()) return;
        visibilityThread = null;
        if (!collecting) return;
        long now = System.nanoTime();
        long elapsed = now - windowStart;
        if (latest != null && elapsed < SAMPLE_INTERVAL) return;
        GeometryUsage usage = geometry;
        long estimatedBytes = OptimizerSettings.isEnabled() && usage.generation() == GeometryCacheLifecycle.generation()
                ? (long) usage.quads() * ESTIMATED_BYTES_PER_QUAD : 0;
        latest = new Snapshot(items + blocks, items, blocks, rendered, frustum, occlusion, distance,
                CACHE_HITS.getAndSet(0), CACHE_MISSES.getAndSet(0), estimatedBytes,
                CPU_NANOS.getAndSet(0) / 1_000_000.0, elapsed / 1_000_000.0);
        windowStart = now;
    }

    public static void visibility(Entity entity, boolean visible, boolean distanceCheckFailed) {
        if (!collecting || visibilityThread != Thread.currentThread()) return;
        if (entity instanceof Display.ItemDisplay) items++;
        else if (entity instanceof Display.BlockDisplay) blocks++;
        else return;
        if (distanceCheckFailed) distance++;
        else if (!visible) frustum++;
    }

    public static void extracted(Entity entity, EntityRenderState state) {
        if (!collecting || visibilityThread != Thread.currentThread()
                || !(entity instanceof Display.ItemDisplay || entity instanceof Display.BlockDisplay)) return;
        if (state instanceof DisplayEntityRenderState display) {
            if (display.renderState != null && display.hasSubState()) rendered++;
        } else if (state != null && state.getClass() == EntityRenderState.class && EntityCullingCompat.available()) {
            // Entity Culling substitutes a plain render state so the display can submit zero geometry.
            occlusion++;
        }
    }

    public static long startCpu() { return collecting ? System.nanoTime() : 0; }

    public static void finishCpu(long started) {
        if (started != 0 && collecting) CPU_NANOS.addAndGet(System.nanoTime() - started);
    }

    public static void geometryLookup(boolean hit) {
        if (collecting) (hit ? CACHE_HITS : CACHE_MISSES).incrementAndGet();
    }

    public static void geometryUsage(long generation, int quads) {
        if (!collecting) return;
        GeometryUsage previous = geometry;
        if (previous.generation() != generation || previous.quads() != quads)
            geometry = new GeometryUsage(generation, quads);
    }
}
