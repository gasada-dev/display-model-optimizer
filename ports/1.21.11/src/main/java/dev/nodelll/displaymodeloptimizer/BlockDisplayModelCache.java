package dev.nodelll.displaymodeloptimizer;

import dev.nodelll.displaymodeloptimizer.debug.DebugMetrics;
import java.util.List;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.block.model.SingleVariant;
import net.minecraft.client.renderer.block.model.multipart.MultiPartModel;
import net.minecraft.client.resources.model.WeightedVariants;
import net.minecraft.util.RandomSource;

/** 1.21.11 prepares model parts during drawing rather than extracting BlockModelRenderState. */
public final class BlockDisplayModelCache {
    private static final ThreadLocal<FrameModelCache<List<BlockModelPart>>> FRAMES = new ThreadLocal<>();
    private BlockDisplayModelCache() {}
    public static void beginFrame() {
        var settings = OptimizerSettings.current();
        if (!OptimizerSettings.isEnabled() || !settings.cacheBlockDisplayModels() || settings.modelCacheLimit() == 0) return;
        var cache = FRAMES.get();
        if (cache == null) {
            cache = new FrameModelCache<>(0);
            FRAMES.set(cache);
        }
        cache.begin(settings.modelCacheLimit());
    }
    public static void finishFrame() {
        var cache = FRAMES.get();
        if (cache != null) cache.finish();
    }
    public static boolean supported(BlockStateModel model) {
        // Unknown or animated mod models retain their normal preparation on every draw.
        return model.getClass() == SingleVariant.class || model.getClass() == WeightedVariants.class
                || model.getClass() == MultiPartModel.class;
    }
    public static List<BlockModelPart> collect(BlockStateModel model, RandomSource random) {
        var frame = OptimizerSettings.isEnabled() && LegacyDisplayScope.rendering() ? FRAMES.get() : null;
        if (frame == null || !frame.isActive() || !supported(model))
            return model.collectParts(random);
        // Vanilla ModelBlockRenderer.renderModel constructs a fresh random source with seed 42.
        long started = DebugMetrics.startCpu();
        try {
            var parts = frame.get(model, null, null, 42);
            if (parts != null) return parts;
            parts = model.collectParts(random);
            if (frame.canStore()) frame.put(model, null, null, 42, List.copyOf(parts));
            return parts;
        } finally {
            DebugMetrics.finishCpu(started);
        }
    }
}
