package dev.vitality;

import net.minecraft.client.gui.GuiGraphics;

// Position and size of the three overlay boxes: 0 game, 1 boss dialogue, 2 status.
public class Layout {
    public static final String[] NAMES = {"Game box", "Boss dialogue", "Status text"};
    private static final int[][] BASE = {{-190, 20, 380, 180}, {-190, 202, 380, 40}, {-170, 6, 340, 28}};

    public static float get(int box, String key, float fallback) {
        try { return Float.parseFloat(Mod.CONFIG.getProperty("box" + box + key)); }
        catch (Exception e) { return fallback; }
    }

    public static void set(int box, String key, float value) {
        Mod.CONFIG.setProperty("box" + box + key, Float.toString(value));
    }

    // Current on-screen rectangle as x, y, width, height.
    public static float[] rect(int box, int screenWidth) {
        int[] b = BASE[box];
        float s = get(box, "s", 1);
        return new float[] {screenWidth / 2 + b[0] + get(box, "x", 0), b[1] + get(box, "y", 0), b[2] * s, b[3] * s};
    }

    public static void push(GuiGraphics g, int box) {
        float[] r = rect(box, g.guiWidth());
        float s = get(box, "s", 1);
        g.pose().pushMatrix();
        g.pose().translate(r[0], r[1]);
        g.pose().scale(s, s);
        g.pose().translate(-(g.guiWidth() / 2 + BASE[box][0]), -BASE[box][1]);
    }

    public static void reset() {
        for (int i = 0; i < NAMES.length; i++)
            for (String key : new String[] {"x", "y", "s"}) Mod.CONFIG.remove("box" + i + key);
    }
}
