// SPDX-License-Identifier: BSD-3-Clause
package dev.nodelll.displaymodeloptimizer.mixin;

import dev.nodelll.displaymodeloptimizer.DisplayDistanceKey;
import dev.nodelll.displaymodeloptimizer.gui.DisplayModelOptimizerConfigScreen;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class DistanceShortcutMixin {
    @Inject(method = "handleKeybinds", at = @At("TAIL"))
    private void dmo$openDistanceSettings(CallbackInfo ci) {
        while (DisplayDistanceKey.OPEN_SETTINGS.consumeClick()) {
            DisplayModelOptimizerConfigScreen.openFromGame(Minecraft.getInstance());
        }
    }
}
