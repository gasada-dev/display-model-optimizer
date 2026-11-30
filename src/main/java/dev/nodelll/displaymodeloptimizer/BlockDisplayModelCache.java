package dev.nodelll.displaymodeloptimizer;

import dev.nodelll.displaymodeloptimizer.mixin.BlockModelStateAccessor;
import dev.nodelll.displaymodeloptimizer.debug.DebugMetrics;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.entity.DisplayRenderer;
import net.minecraft.world.level.block.state.BlockState;

public final class BlockDisplayModelCache {
    private static final ThreadLocal<FrameModelCache<BlockModelSnapshot>> FRAMES = new ThreadLocal<>();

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

    public static void update(BlockModel model, BlockModelRenderState target, BlockState block,
                              BlockDisplayContext context, long seed) {
        FrameModelCache<BlockModelSnapshot> cache = OptimizerSettings.isEnabled() ? FRAMES.get() : null;
        if (cache == null || !cache.isActive() || context != DisplayRenderer.BLOCK_DISPLAY_CONTEXT) {
            model.update(target, block, context, seed);
            return;
        }
        long started = DebugMetrics.startCpu();
        try {
            BlockModelSnapshot previous = cache.get(model, block, context, seed);
            if (previous != null) {
                previous.apply((BlockModelStateAccessor) target);
                return;
            }
            model.update(target, block, context, seed);
            if (cache.canStore()) cache.put(model, block, context, seed, BlockModelSnapshot.capture(target));
        } finally {
            DebugMetrics.finishCpu(started);
        }
    }
}
