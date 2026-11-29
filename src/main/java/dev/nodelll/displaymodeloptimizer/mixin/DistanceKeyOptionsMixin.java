// SPDX-License-Identifier: GPL-3.0-only
package dev.nodelll.displaymodeloptimizer.mixin;

import dev.nodelll.displaymodeloptimizer.DisplayDistanceKey;
import com.mojang.blaze3d.platform.InputConstants;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
abstract class DistanceKeyOptionsMixin {
    @Shadow @Final @Mutable public KeyMapping[] keyMappings;
    @Shadow @Final private File optionsFile;

    @Inject(method = "load", at = @At("HEAD"))
    private void dmo$registerDistanceKey(CallbackInfo ci) {
        KeyMapping shortcut = DisplayDistanceKey.OPEN_SETTINGS;
        for (KeyMapping existing : keyMappings) {
            if (existing == shortcut) return;
        }
        // Preserve a custom binding from the K-based release. Vanilla loads the
        // new binding afterwards, so any choice made since upgrading wins.
        if (optionsFile.isFile()) {
            String prefix = "key_key.display_model_optimizer.distance:";
            try (var lines = Files.lines(optionsFile.toPath())) {
                lines.filter(line -> line.startsWith(prefix))
                        .map(line -> line.substring(prefix.length()))
                        .filter(key -> !key.equals("key.keyboard.k"))
                        .findFirst().ifPresent(key -> shortcut.setKey(InputConstants.getKey(key)));
            } catch (IOException | IllegalArgumentException | java.io.UncheckedIOException ignored) {
                // A missing or invalid legacy binding leaves the new default in place.
            }
        }
        keyMappings = Arrays.copyOf(keyMappings, keyMappings.length + 1);
        keyMappings[keyMappings.length - 1] = shortcut;
    }
}
