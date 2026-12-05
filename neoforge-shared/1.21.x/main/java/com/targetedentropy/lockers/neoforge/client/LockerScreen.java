package com.targetedentropy.lockers.neoforge.client;

import com.targetedentropy.lockers.common.loadout.LoadoutAction;
import com.targetedentropy.lockers.common.model.AccessControl;
import com.targetedentropy.lockers.common.model.Loadout;
import com.targetedentropy.lockers.common.model.LockerData;
import com.targetedentropy.lockers.neoforge.menu.LockerMenu;
import com.targetedentropy.lockers.neoforge.network.ChangeAccessPacket;
import com.targetedentropy.lockers.neoforge.network.LoadoutActionPacket;
import com.targetedentropy.lockers.neoforge.network.SyncLockerPacket;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Six-row loadout grid + owner-only access toggle.
 * <ul>
 *   <li>Each row shows: <code>N: [editable name] [Save] [Load] [X]</code>.</li>
 *   <li>{@code [Save]} on a populated slot and {@code [X]} are destructive:
 *       the first click arms a {@link ConfirmLatch} for
 *       {@value #CONFIRM_WINDOW_MS} ms and a second click within it commits.</li>
 *   <li>Top-right shows {@code [Public]}/{@code [Private]}, visible only to
 *       the owner.</li>
 *   <li>The server is authoritative and sanitizes names; sync packets
 *       overwrite local state, except a name being edited.</li>
 * </ul>
 */
public class LockerScreen extends AbstractContainerScreen<LockerMenu> {

    private static final int GUI_W = 256;
    private static final int GUI_H = 184;
    private static final int ROW_H = 22;
    private static final int ROW_GAP = 4;
    private static final int ROW_Y0 = 24;

    /** How long a confirm prompt stays armed after the first click. */
    static final long CONFIRM_WINDOW_MS = 2000L;

    private Optional<LockerData> data = Optional.empty();
    private final List<Row> rows = new ArrayList<>();
    private Button accessToggle;

    public LockerScreen(LockerMenu menu, Inventory playerInv, Component title) {
        super(menu, playerInv, title);
        this.imageWidth = GUI_W;
        this.imageHeight = GUI_H;
        this.inventoryLabelY = -10000;
    }

    @Override
    protected void init() {
        super.init();
        rows.clear();
        for (int i = 0; i < LockerData.SLOT_COUNT; i++) {
            rows.add(new Row(i));
        }
        accessToggle = addRenderableWidget(Button.builder(
                        Component.translatable("gui.lockers.access.private"), btn -> toggleAccess())
                .bounds(leftPos + GUI_W - 76, topPos + 4, 70, 16)
                .build());
        refreshFromData();
    }

    public void onSync(SyncLockerPacket pkt) {
        if (!pkt.pos().equals(menu.getPos())) return;
        this.data = Optional.of(pkt.data());
        refreshFromData();
    }

    private boolean populated(int slot) {
        return data.flatMap(d -> d.slot(slot)).isPresent();
    }

    private void refreshFromData() {
        rows.forEach(Row::refresh);
        boolean isOwner = data.isPresent() && minecraft != null && minecraft.player != null
                && minecraft.player.getUUID().equals(data.get().owner());
        accessToggle.visible = isOwner;
        accessToggle.active = isOwner;
        data.ifPresent(d -> accessToggle.setMessage(Component.translatable(
                d.access() == AccessControl.PUBLIC ? "gui.lockers.access.public" : "gui.lockers.access.private")));
    }

    private void send(LoadoutAction action, int slot, String name) {
        PacketDistributor.sendToServer(new LoadoutActionPacket(menu.getPos(), action, slot, name));
    }

    private void toggleAccess() {
        data.ifPresent(d -> PacketDistributor.sendToServer(new ChangeAccessPacket(menu.getPos(),
                d.access() == AccessControl.PUBLIC ? AccessControl.OWNER_ONLY : AccessControl.PUBLIC)));
    }

    // --- keyboard / mouse ------------------------------------------------------

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            for (Row row : rows) {
                if (row.name.isFocused()) {
                    row.commitRename();
                    row.name.setFocused(false);
                    return true;
                }
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (Row row : rows) {
            if (row.name.isFocused() && !row.name.isMouseOver(mouseX, mouseY)) {
                row.commitRename();
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    // --- tick / render ---------------------------------------------------------

    @Override
    public void containerTick() {
        super.containerTick();
        rows.forEach(Row::tick);
    }

    @Override
    protected void renderBg(GuiGraphics gfx, float partialTicks, int mouseX, int mouseY) {
        gfx.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF2A2A2A);
        gfx.fill(leftPos, topPos, leftPos + imageWidth, topPos + 1, 0xFF808080);
        gfx.fill(leftPos, topPos + imageHeight - 1, leftPos + imageWidth, topPos + imageHeight, 0xFF101010);
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTicks) {
        renderBackground(gfx, mouseX, mouseY, partialTicks);
        super.render(gfx, mouseX, mouseY, partialTicks);
        for (Row row : rows) {
            gfx.drawString(font, (row.slot + 1) + ":", leftPos + 8, row.y + 6, 0xFFFFFFFF, false);
        }
        renderTooltip(gfx, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics gfx, int mouseX, int mouseY) {
        gfx.drawString(font, this.title, 8, 8, 0xFFFFFFFF, false);
    }

    /** A destructive button's "click again to confirm" window. */
    private static final class ConfirmLatch {
        private long expiresAt;

        boolean armed() { return expiresAt > System.currentTimeMillis(); }
        void arm() { expiresAt = System.currentTimeMillis() + CONFIRM_WINDOW_MS; }
        void disarm() { expiresAt = 0L; }

        /** Arm on the first click; on a click while armed, disarm and run {@code commit}. */
        void click(Runnable commit) {
            if (!armed()) {
                arm();
                return;
            }
            disarm();
            commit.run();
        }
    }

    /** One loadout slot's widgets and UI state. */
    private final class Row {
        final int slot;
        final int y;
        final EditBox name;
        final Button save;
        final Button load;
        final Button delete;
        final ConfirmLatch saveConfirm = new ConfirmLatch();
        final ConfirmLatch deleteConfirm = new ConfirmLatch();
        String lastSyncedName = "";

        Row(int slot) {
            this.slot = slot;
            this.y = topPos + ROW_Y0 + slot * (ROW_H + ROW_GAP);
            name = addRenderableWidget(new EditBox(font, leftPos + 26, y + 1, 110, 18,
                    Component.translatable("gui.lockers.name_field")));
            name.setMaxLength(Loadout.MAX_NAME_LENGTH);
            save = addRenderableWidget(Button.builder(Component.translatable("gui.lockers.save"), b -> onSave())
                    .bounds(leftPos + GUI_W - 132, y, 50, 20).build());
            load = addRenderableWidget(Button.builder(Component.translatable("gui.lockers.load"), b -> onLoad())
                    .bounds(leftPos + GUI_W - 76, y, 50, 20).build());
            delete = addRenderableWidget(Button.builder(Component.literal("X"), b -> onDelete())
                    .bounds(leftPos + GUI_W - 22, y, 18, 20).build());
        }

        void refresh() {
            Optional<Loadout> lo = data.flatMap(d -> d.slot(slot));
            load.active = lo.isPresent();
            delete.active = lo.isPresent();
            lastSyncedName = lo.map(Loadout::name).orElse("");
            if (!name.isFocused()) name.setValue(lastSyncedName);
        }

        void tick() {
            if (!populated(slot)) {
                saveConfirm.disarm();
                deleteConfirm.disarm();
            }
            save.setMessage(Component.translatable(saveConfirm.armed() ? "gui.lockers.confirm" : "gui.lockers.save"));
            delete.setMessage(Component.literal(deleteConfirm.armed() ? "?" : "X"));
        }

        void onSave() {
            Runnable commit = () -> send(LoadoutAction.SAVE, slot, name.getValue());
            if (populated(slot)) {
                saveConfirm.click(commit);
            } else {
                commit.run();
            }
        }

        void onLoad() {
            // Loading returns displaced gear to the inventory, so it needs no confirm.
            rows.forEach(r -> {
                r.saveConfirm.disarm();
                r.deleteConfirm.disarm();
            });
            send(LoadoutAction.LOAD, slot, "");
        }

        void onDelete() {
            deleteConfirm.click(() -> send(LoadoutAction.DELETE, slot, ""));
        }

        void commitRename() {
            String value = name.getValue().strip();
            if (!populated(slot) || value.isEmpty() || value.equals(lastSyncedName)) return;
            send(LoadoutAction.RENAME, slot, value);
            lastSyncedName = value;
        }
    }
}
