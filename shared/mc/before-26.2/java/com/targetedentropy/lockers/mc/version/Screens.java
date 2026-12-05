package com.targetedentropy.lockers.mc.version;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/**
 * The client's open screen. Client-only.
 */
public final class Screens {

    private Screens() {}

    public static Screen current() {
        return Minecraft.getInstance().screen;
    }
}
