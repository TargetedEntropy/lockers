package com.targetedentropy.lockers.mc.client;

import com.targetedentropy.lockers.mc.menu.LockerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * The Locker GUI for MC 1.21.9 to 1.21.11: {@code GuiGraphics} drawing and
 * key/mouse input as event records (new in 1.21.9). Everything else is
 * {@link LockerPanel}.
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
    public boolean keyPressed(KeyEvent event) {
        return (event.isConfirmation() && panel.onEnter()) || super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        panel.onClick(event.x(), event.y());
        return super.mouseClicked(event, doubleClick);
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
