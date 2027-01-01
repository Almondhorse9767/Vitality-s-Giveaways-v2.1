package dev.vitality;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class LayoutScreen extends Screen {
    private int dragging = -1;

    public LayoutScreen() { super(Component.literal("Move and resize")); }

    @Override protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Reset"), b -> Layout.reset())
            .bounds(width / 2 - 102, height - 26, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
            .bounds(width / 2 + 2, height - 26, 100, 20).build());
    }

    private int boxAt(double x, double y) {
        for (int i = Layout.NAMES.length - 1; i >= 0; i--) {
            float[] r = Layout.rect(i, width);
            if (x >= r[0] && x <= r[0] + r[2] && y >= r[1] && y <= r[1] + r[3]) return i;
        }
        return -1;
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        dragging = boxAt(event.x(), event.y());
        return dragging >= 0;
    }

    @Override public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging < 0) return super.mouseDragged(event, dx, dy);
        Layout.set(dragging, "x", Layout.get(dragging, "x", 0) + (float) dx);
        Layout.set(dragging, "y", Layout.get(dragging, "y", 0) + (float) dy);
        return true;
    }

    @Override public boolean mouseReleased(MouseButtonEvent event) {
        dragging = -1;
        return super.mouseReleased(event);
    }

    @Override public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        int box = boxAt(x, y);
        if (box < 0) return false;
        float size = Layout.get(box, "s", 1) + (float) Math.signum(scrollY) * 0.05f;
        Layout.set(box, "s", Math.max(0.3f, Math.min(2f, size)));
        return true;
    }

    // No blur, so the game stays visible while arranging.
    @Override public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {}

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        for (int i = 0; i < Layout.NAMES.length; i++) {
            float[] r = Layout.rect(i, width);
            g.fill((int) r[0], (int) r[1], (int) (r[0] + r[2]), (int) (r[1] + r[3]), 0x6040C0FF);
            g.drawCenteredString(font, Layout.NAMES[i], (int) (r[0] + r[2] / 2), (int) (r[1] + r[3] / 2) - 4, 0xFFFFFFFF);
        }
        g.drawCenteredString(font, "Drag to move, scroll to resize", width / 2, height - 40, 0xFFFFFF55);
        super.render(g, mouseX, mouseY, delta);
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void onClose() {
        Mod.save();
        super.onClose();
    }
}
