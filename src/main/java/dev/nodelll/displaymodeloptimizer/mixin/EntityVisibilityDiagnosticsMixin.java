package dev.nodelll.displaymodeloptimizer.mixin;

import dev.nodelll.displaymodeloptimizer.debug.DebugMetrics;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EntityRenderer.class, remap = false)
public abstract class EntityVisibilityDiagnosticsMixin {
    @Inject(method = "shouldRender", at = @At(value = "RETURN", ordinal = 0))
    private void displayModelOptimizer$distanceRejected(Entity entity, Frustum frustum, double x, double y, double z,
                                                        float partialTick, CallbackInfoReturnable<Boolean> ci) {
        DebugMetrics.visibility(entity, false, true);
    }

    @Inject(method = "shouldRender", slice = @Slice(from = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;affectedByCulling(Lnet/minecraft/world/entity/Entity;)Z")),
            at = @At("RETURN"))
    private void displayModelOptimizer$visibilityChecked(Entity entity, Frustum frustum, double x, double y, double z,
                                                         float partialTick, CallbackInfoReturnable<Boolean> ci) {
        DebugMetrics.visibility(entity, ci.getReturnValueZ(), false);
    }
}
