// SPDX-License-Identifier: GPL-3.0-only
package dev.nodelll.displaymodeloptimizer;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

public final class DisplayDistanceKey {
    public static final KeyMapping OPEN_SETTINGS =
            new KeyMapping("key.display_model_optimizer.open_settings", InputConstants.KEY_UP, KeyMapping.Category.MISC);

    private DisplayDistanceKey() {}
}
