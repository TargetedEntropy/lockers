package com.targetedentropy.lockers.mc.client;

import com.targetedentropy.lockers.mc.menu.LockerMenu;
import com.targetedentropy.lockers.mc.network.SyncLockerPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * The Locker GUI for MC 1.21.9 to 1.21.11: {@code GuiGraphics} drawing and
 * key/mouse input as event records (new in 1.21.9). All behaviour is in
 * {@link LockerPanel}.
 */
public class LockerScreen extends AbstractContainerScreen<LockerMenu> {

    private final LockerPanel panel;

    public LockerScreen(LockerMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
        this.imageWidth = LockerPanel.WIDTH;
        this.imageHeight = LockerPanel.HEIGHT;
        this.panel = new LockerPanel(menu.getPos());
    }

    @Override
    protected void init() {
        super.init();
        panel.init(font, leftPos, topPos, this::addRenderableWidget);
    }

    public void onSync(SyncLockerPacket pkt) {
        panel.onSync(pkt);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isConfirmation() && panel.onEnter()) {
            return true;
        }
        return super.keyPressed(event);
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
        gfx.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, LockerPanel.BACKGROUND);
        gfx.fill(leftPos, topPos, leftPos + imageWidth, topPos + 1, LockerPanel.TOP_EDGE);
        gfx.fill(leftPos, topPos + imageHeight - 1, leftPos + imageWidth, topPos + imageHeight, LockerPanel.BOTTOM_EDGE);
    }

    @Override
    protected void renderLabels(GuiGraphics gfx, int mouseX, int mouseY) {
        gfx.drawString(font, title, 8, 8, LockerPanel.TEXT, false);
        for (LockerPanel.Label label : panel.labels()) {
            gfx.drawString(font, label.text(), label.x(), label.y(), LockerPanel.TEXT, false);
        }
    }
}
