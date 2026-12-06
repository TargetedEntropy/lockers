package com.targetedentropy.lockers.mc.client;

import com.targetedentropy.lockers.mc.menu.LockerMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * The Locker GUI for MC 26.1 and later: 26.1 replaced {@code GuiGraphics}
 * with the extract-then-render {@link GuiGraphicsExtractor} and made the
 * screen size constructor arguments. Everything else is {@link LockerPanel}.
 */
public class LockerScreen extends AbstractContainerScreen<LockerMenu> {

    private final LockerPanel panel;

    public LockerScreen(LockerMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title, LockerPanel.WIDTH, LockerPanel.HEIGHT);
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
    public void extractBackground(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTicks) {
        super.extractBackground(gfx, mouseX, mouseY, partialTicks);
        for (LockerPanel.Rect r : LockerPanel.background(leftPos, topPos)) {
            gfx.fill(r.x1(), r.y1(), r.x2(), r.y2(), r.color());
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor gfx, int mouseX, int mouseY) {
        for (LockerPanel.Label label : panel.labels(title)) {
            gfx.text(font, label.text(), label.x(), label.y(), LockerPanel.TEXT, false);
        }
    }
}
