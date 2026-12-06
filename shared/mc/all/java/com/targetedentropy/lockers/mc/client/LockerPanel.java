package com.targetedentropy.lockers.mc.client;

import com.targetedentropy.lockers.common.loadout.LoadoutAction;
import com.targetedentropy.lockers.common.model.AccessControl;
import com.targetedentropy.lockers.common.model.Loadout;
import com.targetedentropy.lockers.common.model.LockerData;
import com.targetedentropy.lockers.mc.network.ChangeAccessPacket;
import com.targetedentropy.lockers.mc.network.LoadoutActionPacket;
import com.targetedentropy.lockers.mc.menu.LockerMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

/**
 * Everything the Locker screen does and shows; only the drawing and input
 * APIs differ per MC version, so the per-version {@code LockerScreen} just
 * forwards its events here and draws {@link #background} and {@link #labels}.
 * <ul>
 *   <li>Each row shows: <code>N: [editable name] [Save] [Load] [X]</code>.</li>
 *   <li>{@code [Save]} on a populated slot and {@code [X]} are destructive:
 *       the first click arms a {@link ConfirmLatch} for
 *       {@value #CONFIRM_WINDOW_MS} ms and a second click within it commits.</li>
 *   <li>Top-right shows {@code [Public]}/{@code [Private]}, visible only to
 *       the owner.</li>
 *   <li>The server is authoritative and sanitizes names; the state shown is
 *       the {@link LockerMenu}'s latest sync, except a name being edited.</li>
 * </ul>
 */
final class LockerPanel {

    static final int WIDTH = 256;
    static final int HEIGHT = 184;
    private static final int ROW_H = 22;
    private static final int ROW_GAP = 4;
    private static final int ROW_Y0 = 24;
    private static final int BACKGROUND = 0xFF2A2A2A;
    private static final int TOP_EDGE = 0xFF808080;
    private static final int BOTTOM_EDGE = 0xFF101010;
    static final int TEXT = 0xFFFFFFFF;

    /** How long a confirm prompt stays armed after the first click. */
    static final long CONFIRM_WINDOW_MS = 2000L;

    private final LockerMenu menu;
    private final List<Row> rows = new ArrayList<>();
    private Button accessToggle;

    LockerPanel(LockerMenu menu) {
        this.menu = menu;
        menu.onDataChanged(this::refresh);
    }

    /** A filled rectangle to draw, in screen coordinates. */
    record Rect(int x1, int y1, int x2, int y2, int color) {}

    /** One line of text to draw in {@link #TEXT}, relative to the panel's top-left corner. */
    record Label(Component text, int x, int y) {}

    /** (Re)create the widgets, as the screen's {@code init} does on every resize. */
    void init(Font font, int left, int top, Function<AbstractWidget, AbstractWidget> add) {
        rows.clear();
        for (int i = 0; i < LockerData.SLOT_COUNT; i++) {
            rows.add(new Row(i, font, left, top, add));
        }
        accessToggle = (Button) add.apply(Button.builder(
                        Component.translatable("gui.lockers.access.private"), btn -> toggleAccess())
                .bounds(left + WIDTH - 76, top + 4, 70, 16)
                .build());
        refresh();
    }

    void tick() {
        rows.forEach(Row::tick);
    }

    /** Enter in a name field commits the rename. Returns whether it was consumed. */
    boolean onEnter() {
        for (Row row : rows) {
            if (row.name.isFocused()) {
                row.commitRename();
                row.name.setFocused(false);
                return true;
            }
        }
        return false;
    }

    /** Clicking away from a name field being edited commits it. */
    void onClick(double x, double y) {
        for (Row row : rows) {
            if (row.name.isFocused() && !row.name.isMouseOver(x, y)) {
                row.commitRename();
            }
        }
    }

    /** The panel: a flat fill with a light top edge and a dark bottom edge. */
    static List<Rect> background(int left, int top) {
        return List.of(
                new Rect(left, top, left + WIDTH, top + HEIGHT, BACKGROUND),
                new Rect(left, top, left + WIDTH, top + 1, TOP_EDGE),
                new Rect(left, top + HEIGHT - 1, left + WIDTH, top + HEIGHT, BOTTOM_EDGE));
    }

    /** The title and the row numbers, relative to the panel. */
    List<Label> labels(Component title) {
        List<Label> labels = new ArrayList<>();
        labels.add(new Label(title, 8, 8));
        rows.forEach(r -> labels.add(new Label(Component.literal((r.slot + 1) + ":"), 8, r.relativeY + 6)));
        return labels;
    }

    private Optional<LockerData> data() {
        return menu.data();
    }

    private boolean populated(int slot) {
        return data().flatMap(d -> d.slot(slot)).isPresent();
    }

    private void refresh() {
        if (accessToggle == null) return;  // not initialised yet
        rows.forEach(Row::refresh);
        var player = Minecraft.getInstance().player;
        boolean isOwner = player != null && data().map(d -> player.getUUID().equals(d.owner())).orElse(false);
        accessToggle.visible = isOwner;
        accessToggle.active = isOwner;
        data().ifPresent(d -> accessToggle.setMessage(Component.translatable(
                d.access() == AccessControl.PUBLIC ? "gui.lockers.access.public" : "gui.lockers.access.private")));
    }

    private void send(LoadoutAction action, int slot, String name) {
        ClientPayloadHandler.sendToServer(new LoadoutActionPacket(menu.containerId, action, slot, name));
    }

    private void toggleAccess() {
        data().ifPresent(d -> ClientPayloadHandler.sendToServer(new ChangeAccessPacket(menu.containerId,
                d.access() == AccessControl.PUBLIC ? AccessControl.OWNER_ONLY : AccessControl.PUBLIC)));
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
        final int relativeY;
        final EditBox name;
        final Button save;
        final Button load;
        final Button delete;
        final ConfirmLatch saveConfirm = new ConfirmLatch();
        final ConfirmLatch deleteConfirm = new ConfirmLatch();
        String lastSyncedName = "";

        Row(int slot, Font font, int left, int top, Function<AbstractWidget, AbstractWidget> add) {
            this.slot = slot;
            this.relativeY = ROW_Y0 + slot * (ROW_H + ROW_GAP);
            int y = top + relativeY;
            name = (EditBox) add.apply(new EditBox(font, left + 26, y + 1, 94, 18,
                    Component.translatable("gui.lockers.name_field")));
            name.setMaxLength(Loadout.MAX_NAME_LENGTH);
            save = (Button) add.apply(Button.builder(Component.translatable("gui.lockers.save"), b -> onSave())
                    .bounds(left + WIDTH - 132, y, 50, 20).build());
            load = (Button) add.apply(Button.builder(Component.translatable("gui.lockers.load"), b -> onLoad())
                    .bounds(left + WIDTH - 76, y, 50, 20).build());
            delete = (Button) add.apply(Button.builder(Component.literal("X"), b -> onDelete())
                    .bounds(left + WIDTH - 22, y, 18, 20).build());
        }

        void refresh() {
            Optional<Loadout> lo = data().flatMap(d -> d.slot(slot));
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
