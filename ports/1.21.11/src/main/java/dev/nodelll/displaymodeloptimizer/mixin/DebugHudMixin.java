package dev.nodelll.displaymodeloptimizer.mixin;

import dev.nodelll.displaymodeloptimizer.OptimizerSettings;
import dev.nodelll.displaymodeloptimizer.debug.DebugHud;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class DebugHudMixin {
    @Inject(method = "render", at = @At("RETURN"))
    private void displayModelOptimizer$drawDebugHud(GuiGraphics graphics, DeltaTracker tick, CallbackInfo ci) {
        if (!OptimizerSettings.current().debugHud()) return;
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.screen != null || client.options.hideGui) return;
        DebugHud.draw(client.font, graphics.guiWidth(), graphics.guiHeight(), graphics::fill,
                (text, x, y, color) -> graphics.drawString(client.font, text, x, y, color, false));
    }
}
