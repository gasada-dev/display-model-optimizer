package dev.nodelll.displaymodeloptimizer.mixin;

import dev.nodelll.displaymodeloptimizer.OptimizerSettings;
import dev.nodelll.displaymodeloptimizer.debug.DebugHud;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Hud.class, remap = false)
public abstract class DebugHudMixin {
    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void displayModelOptimizer$drawDebugHud(GuiGraphicsExtractor graphics, DeltaTracker tick, CallbackInfo ci) {
        if (!OptimizerSettings.current().debugHud()) return;
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.gui.screen() != null || ((Hud) (Object) this).isHidden()) return;
        DebugHud.draw(client.font, graphics.guiWidth(), graphics.guiHeight(), graphics::fill,
                (text, x, y, color) -> graphics.text(client.font, text, x, y, color, false));
    }
}
