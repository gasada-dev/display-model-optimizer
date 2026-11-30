package dev.nodelll.displaymodeloptimizer.mixin;

import dev.nodelll.displaymodeloptimizer.debug.DebugMetrics;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LevelExtractor.class, remap = false)
public abstract class DisplayDiagnosticsMixin {
    @Shadow private EntityRenderState extractEntity(Entity entity, float partialTick) {
        throw new AssertionError();
    }

    @Inject(method = "extractVisibleEntities", at = @At("HEAD"))
    private void displayModelOptimizer$beginDiagnostics(CallbackInfo ci) {
        DebugMetrics.beginVisibility();
    }

    @Inject(method = "extractVisibleEntities", at = @At("RETURN"))
    private void displayModelOptimizer$finishDiagnostics(CallbackInfo ci) {
        DebugMetrics.endVisibility();
    }

    @Redirect(method = "extractVisibleEntities", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/extract/LevelExtractor;extractEntity(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;"))
    private EntityRenderState displayModelOptimizer$sampleDisplayState(LevelExtractor extractor, Entity entity, float partialTick) {
        EntityRenderState state = extractEntity(entity, partialTick);
        DebugMetrics.extracted(entity, state);
        return state;
    }
}
