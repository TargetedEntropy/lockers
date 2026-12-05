package com.targetedentropy.lockers.mc.version;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/**
 * The client's open screen. Client-only. 26.2 moved it to {@code Minecraft.gui}.
 */
public final class Screens {

    private Screens() {}

    public static Screen current() {
        return Minecraft.getInstance().gui.screen();
    }
}
