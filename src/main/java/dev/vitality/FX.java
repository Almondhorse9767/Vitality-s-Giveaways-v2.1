package dev.vitality;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

public class FX {
    private record Dot(float x, float y, float vx, float vy, long born, int life, int color, int size) {}
    private static final List<Dot> DOTS = new ArrayList<>();
    private static final Random R = new Random();
    private static long hitAt;
    private static int hitX, hitY;

    public static void clear() { DOTS.clear(); hitAt = 0; }

    private static void spray(int x, int y, int count, int speed, int life, int... colors) {
        for (int i = 0; i < count; i++) {
            double a = R.nextDouble() * Math.PI * 2, v = 10 + R.nextInt(speed);
            DOTS.add(new Dot(x, y, (float) (Math.cos(a) * v), (float) (Math.sin(a) * v) - 40,
                System.currentTimeMillis(), life / 2 + R.nextInt(life / 2), colors[R.nextInt(colors.length)], 1 + R.nextInt(3)));
        }
    }

    public static void tick() {
        if (Mod.on("sound", true))
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.6f));
    }

    public static void hit(int x, int y) {
        if (!Mod.on("anim", true)) { // sound only
            if (Mod.on("sound", true))
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.PLAYER_ATTACK_CRIT, 1.0f));
            return;
        }
        hitAt = System.currentTimeMillis();
        hitX = x;
        hitY = y;
        if (!"false".equals(Mod.CONFIG.getProperty("blood")))
            spray(x, y, 35, 70, 1200, 0xFFB00000, 0xFF8A0000, 0xFFD01010);
        spray(x, y, 14, 110, 500, 0xFFFFFFFF, 0xFFFFE060, 0xFFFF9020);
        if (Mod.on("sound", true)) Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.PLAYER_ATTACK_CRIT, 1.0f));
    }

    public static void win(int x, int y) {
        for (int i = -3; i <= 3 && Mod.on("anim", true); i++)
            spray(x + i * 45, y, 30, 100, 3000, 0xFFFFD700, 0xFF55FFFF, 0xFFFF55FF, 0xFF55FF55);
        if (Mod.on("sound", true)) Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.FIREWORK_ROCKET_BLAST, 1.0f));
    }

    public static int shake() {
        long t = System.currentTimeMillis() - hitAt;
        return t < 250 ? (int) (Math.sin(t / 15.0) * 4 * (250 - t) / 250) : 0;
    }

    public static void draw(GuiGraphics g) {
        long now = System.currentTimeMillis();
        DOTS.removeIf(d -> now - d.born() > d.life());
        for (Dot d : DOTS) {
            float t = (now - d.born()) / 1000f;
            int x = (int) (d.x() + d.vx() * t), y = (int) (d.y() + d.vy() * t + 70 * t * t);
            g.fill(x, y, x + d.size(), y + d.size(), d.color());
        }
        if (now - hitAt < 180) // slash
            for (int i = -10; i <= 10; i++) g.fill(hitX + i, hitY - i, hitX + i + 3, hitY - i + 2, 0xFFFFFFFF);
    }
}
