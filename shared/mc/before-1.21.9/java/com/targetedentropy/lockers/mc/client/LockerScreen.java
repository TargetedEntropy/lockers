package com.targetedentropy.lockers.mc.client;

import com.targetedentropy.lockers.mc.menu.LockerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.lwjgl.glfw.GLFW;

/**
 * The Locker GUI for MC before 1.21.9: {@code GuiGraphics} drawing and
 * key/mouse input as raw ints. Everything else is {@link LockerPanel}.
 */
public class LockerScreen extends AbstractContainerScreen<LockerMenu> {

    private final LockerPanel panel;

    public LockerScreen(LockerMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
        this.imageWidth = LockerPanel.WIDTH;
        this.imageHeight = LockerPanel.HEIGHT;
        this.panel = new LockerPanel(menu);
    }

    @Override
    protected void init() {
        super.init();
        panel.init(font, leftPos, topPos, this::addRenderableWidget);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        boolean enter = keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER;
        return (enter && panel.onEnter()) || super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        panel.onClick(mouseX, mouseY);
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void containerTick() {
        super.containerTick();
        panel.tick();
    }

    @Override
    protected void renderBg(GuiGraphics gfx, float partialTicks, int mouseX, int mouseY) {
        for (LockerPanel.Rect r : LockerPanel.background(leftPos, topPos)) {
            gfx.fill(r.x1(), r.y1(), r.x2(), r.y2(), r.color());
        }
    }

    @Override
    protected void renderLabels(GuiGraphics gfx, int mouseX, int mouseY) {
        for (LockerPanel.Label label : panel.labels(title)) {
            gfx.drawString(font, label.text(), label.x(), label.y(), LockerPanel.TEXT, false);
        }
    }
}
