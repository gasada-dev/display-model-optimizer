// SPDX-License-Identifier: BSD-3-Clause
package dev.nodelll.displaymodeloptimizer;

import net.minecraft.client.KeyMapping;

public final class DisplayDistanceKey {
    // GLFW_KEY_K. Minecraft's Controls screen manages rebinding.
    public static final KeyMapping OPEN_SETTINGS =
            new KeyMapping("key.display_model_optimizer.distance", 75, KeyMapping.Category.MISC);

    private DisplayDistanceKey() {}
}
