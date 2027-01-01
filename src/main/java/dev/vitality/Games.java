package dev.vitality;

import java.security.SecureRandom;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class Games {
    public record Game(String name, Item icon, String outWord) {}
    // 50 games: every 5 in a row share one play style (10 styles).
    public static final Game[] ALL = {
        new Game("Lava Rise", Items.LAVA_BUCKET, "melted"),
        new Game("Flood Escape", Items.WATER_BUCKET, "soaked"),
        new Game("Blizzard", Items.POWDER_SNOW_BUCKET, "frozen"),
        new Game("Slime Tide", Items.SLIME_BLOCK, "slimed"),
        new Game("Sandstorm", Items.SAND, "buried"),
        new Game("Loot Chest Pick", Items.CHEST, "empty"),
        new Game("Ender Vault", Items.ENDER_CHEST, "lost"),
        new Game("Barrel Bust", Items.BARREL, "rotten"),
        new Game("Shulker Shuffle", Items.SHULKER_BOX, "bitten"),
        new Game("Pot Smash", Items.DECORATED_POT, "smashed"),
        new Game("TNT Tag", Items.TNT, "boom"),
        new Game("Fireball Pass", Items.FIRE_CHARGE, "toasted"),
        new Game("Snowball Potato", Items.SNOWBALL, "splat"),
        new Game("Rotten Egg", Items.EGG, "egged"),
        new Game("Spider Bite", Items.SPIDER_EYE, "bitten"),
        new Game("Crystal Clash", Items.END_CRYSTAL, "popped"),
        new Game("Sword Duel", Items.DIAMOND_SWORD, "slain"),
        new Game("Mace Brawl", Items.MACE, "smashed"),
        new Game("Archer Showdown", Items.BOW, "sniped"),
        new Game("Trident Joust", Items.TRIDENT, "speared"),
        new Game("Horse Derby", Items.SADDLE, "tripped"),
        new Game("Boat Race", Items.OAK_BOAT, "sunk"),
        new Game("Minecart Dash", Items.MINECART, "derailed"),
        new Game("Elytra Rally", Items.ELYTRA, "crashed"),
        new Game("Turtle Sprint", Items.TURTLE_HELMET, "napping"),
        new Game("Clock Wheel", Items.CLOCK, "out"),
        new Game("Compass Spin", Items.COMPASS, "lost"),
        new Game("Star Roulette", Items.NETHER_STAR, "faded"),
        new Game("Eye of Fate", Items.ENDER_EYE, "gone"),
        new Game("Amethyst Spinner", Items.AMETHYST_SHARD, "cracked"),
        new Game("Boss Raid", Items.DRAGON_HEAD, "down"),
        new Game("Wither Siege", Items.WITHER_SKELETON_SKULL, "withered"),
        new Game("Totem Trials", Items.TOTEM_OF_UNDYING, "popped"),
        new Game("Shield Wall", Items.SHIELD, "broken"),
        new Game("Golden Gauntlet", Items.GOLDEN_APPLE, "starved"),
        new Game("Trapdoor Drop", Items.LADDER, "fell"),
        new Game("Anvil Alley", Items.ANVIL, "flat"),
        new Game("Dripstone Cave", Items.POINTED_DRIPSTONE, "poked"),
        new Game("Scaffold Collapse", Items.SCAFFOLDING, "fell"),
        new Game("Feather Fall", Items.FEATHER, "splat"),
        new Game("Searchlight", Items.LANTERN, "spotted"),
        new Game("Redstone Lights", Items.REDSTONE_TORCH, "caught"),
        new Game("Sculk Silence", Items.SCULK_SENSOR, "heard"),
        new Game("Spyglass Hunt", Items.SPYGLASS, "found"),
        new Game("Glowstone Gaze", Items.GLOWSTONE, "zapped"),
        new Game("Border Shrink", Items.BEACON, "outside"),
        new Game("Cactus Ring", Items.CACTUS, "pricked"),
        new Game("Magma Circle", Items.MAGMA_BLOCK, "burned"),
        new Game("Web Closing", Items.COBWEB, "stuck"),
        new Game("Anchor Blast", Items.RESPAWN_ANCHOR, "blasted")
    };
    private static final SecureRandom RANDOM = new SecureRandom();
    private static List<String> order;   // elimination order; the last name wins
    private static List<String> seats;   // screen order, shuffled separately
    private static int game;
    private static long start, step;

    public record Win(String when, String name, String prize) {}
    public static final List<Win> HISTORY = new ArrayList<>();
    private static final List<String> winners = new ArrayList<>();
    private static final Set<String> claimed = new HashSet<>();
    private static long claimUntil;
    private static int places = 1;

    public static void forgetWinners() {
        winners.clear();
        claimed.clear();
    }

    public static void heard(String name) {
        if (System.currentTimeMillis() >= claimUntil) return;
        for (String w : winners) if (w.equalsIgnoreCase(name)) claimed.add(w);
    }

    // Draws again for the winners who never claimed.
    public static void reroll() {
        if (running() || System.currentTimeMillis() < claimUntil) return;
        List<String> missing = new ArrayList<>(winners);
        missing.removeAll(claimed);
        if (missing.isEmpty()) return;
        for (String w : winners) Mod.ENTRIES.remove(w.toLowerCase(Locale.ROOT));
        begin(game, missing.size(), false);
    }

    public static boolean running() { return order != null; }
    public static void stop() { order = null; }

    public static void playRandom() { play(RANDOM.nextInt(ALL.length)); }

    public static void play(int which) { begin(which, Giveaway.winners, false); }

    public static void instant() { begin(0, Giveaway.winners, true); }

    private static void begin(int which, int wanted, boolean quick) {
        if (running() || Mod.ENTRIES.isEmpty() || (Mod.ENTRIES.size() < 2 && wanted > 1)) return;
        forgetWinners();
        lastOut = 0;
        SPOTS.clear();
        FX.clear();
        order = new ArrayList<>(Mod.ENTRIES.values());
        Collections.shuffle(order, RANDOM);
        seats = new ArrayList<>(order);
        Collections.shuffle(seats, RANDOM);
        game = which;
        Mod.open = false;
        places = Math.max(1, Math.min(wanted, order.size() - 1));
        step = quick ? 1 : Math.max(40, Math.min(2500, 20000 / Math.max(1, order.size() - 1)));
        start = System.currentTimeMillis();
    }

    private static void center(GuiGraphics g, String s, int x, int y, int color) {
        var font = Minecraft.getInstance().font;
        g.drawString(font, s, x - font.width(s) / 2, y, color, true);
    }

    private static String cut(String s) { return s.length() > 10 ? s.substring(0, 9) + "." : s; }

    private static final String BOSS = "Vitality___";
    private static final String[] INTROS = {
        "So, you came to raid me? Bold.",
        "My Withers are hungry. Step closer.",
        "How many totems did you bring? Not enough.",
        "Hold those shields up. You'll need them.",
        "Welcome to my gauntlet. No snacks."
    };
    private static final String[] TAUNTS = {
        "%s, was that your best hit?", "One down. Goodbye, %s!",
        "%s forgot to dodge.", "I'll be keeping your loot, %s.",
        "Nice try, %s. Who's next?"
    };

    private static void boss(GuiGraphics g, int mid, int y, long time, int out, int total) {
        String line;
        if (out == total - places) line = "Impossible... %s beat me. Take the prize!".formatted(order.get(total - 1));
        else if (time < 3000 || out == 0) line = INTROS[game % 5];
        else line = TAUNTS[out % TAUNTS.length].formatted(order.get(out - 1));
        g.fill(mid - 190, y, mid + 190, y + 40, 0xE0000000);
        figure(g, mid - 184, y + 4);
        var font = Minecraft.getInstance().font;
        g.drawString(font, BOSS, mid - 160, y + 8, 0xFF55FF55, true);
        g.drawString(font, line, mid - 160, y + 23, 0xFFFFFFFF, true);
    }

    // 16x32 front view of the skin, drawn pixel by pixel.
    private static void figure(GuiGraphics g, int x, int y) {
        int white = 0xFFD4D4D4, shade = 0xFFBDBDBD, grey = 0xFF555555, red = 0xFF8B1E1E;
        g.fill(x + 4, y, x + 12, y + 8, white);          // head
        g.fill(x + 7, y + 1, x + 9, y + 5, grey);        // cross
        g.fill(x + 6, y + 2, x + 10, y + 3, grey);
        g.fill(x + 5, y + 4, x + 6, y + 6, red);         // eyes
        g.fill(x + 10, y + 4, x + 11, y + 6, red);
        g.fill(x, y + 8, x + 4, y + 20, shade);          // arms
        g.fill(x + 12, y + 8, x + 16, y + 20, shade);
        g.fill(x + 4, y + 8, x + 12, y + 20, white);     // body
        g.fill(x + 4, y + 20, x + 8, y + 32, white);     // legs
        g.fill(x + 8, y + 20, x + 12, y + 32, shade);
    }

    public static void draw(GuiGraphics g) {
        int box = order == null ? 2 : 0;
        Layout.push(g, box);
        content(g);
        g.pose().popMatrix();
    }

    private static void content(GuiGraphics g) {
        int mid = g.guiWidth() / 2, top = 20;
        if (order == null) {
            if (!winners.isEmpty() && claimUntil > 0) {
                long left = (claimUntil - System.currentTimeMillis()) / 1000;
                String waiting = String.join(", ", winners.stream().filter(w -> !claimed.contains(w)).toList());
                if (waiting.isEmpty()) { if (left > 0) center(g, "Prize claimed!", mid, 22, 0xFF55FF55); }
                else center(g, left > 0 ? waiting + ": chat within " + left + "s" : waiting + " did not claim. Reroll in /vg",
                    mid, 22, 0xFFFFD700);
            }
            if (Mod.open || Giveaway.active()) center(g, Giveaway.prize + " - type !join (" + Mod.ENTRIES.size() + " in)"
                + (Giveaway.active() ? " " + Giveaway.left() + "s" : ""), mid, 8, 0xFF55FFFF);
            return;
        }
        long time = System.currentTimeMillis() - start;
        int total = order.size(), out = (int) Math.min(total - places, time / step);
        if (out > lastOut) {
            int[] spot = SPOTS.getOrDefault(order.get(out - 1), new int[] {mid, top + 90});
            FX.hit(spot[0], spot[1]);
            if (out == total - places) FX.win(mid, top + 60);
            lastOut = out;
        }
        mid += FX.shake();
        g.fill(mid - 190, top, mid + 190, top + 180, 0xD0101828);
        center(g, ALL[game].name(), mid, top + 6, 0xFF55FFFF);
        if (game / 5 == 6) {
            g.pose().popMatrix();
            Layout.push(g, 1);
            boss(g, mid, top + 182, time, out, total);
            g.pose().popMatrix();
            Layout.push(g, 0);
        }
        if (out == total - places) {
            g.renderItem(new ItemStack(Items.NETHER_STAR), mid - 8, top + 30);
            center(g, Giveaway.prize, mid, top + 52, 0xFF55FFFF);
            List<String> won = order.subList(total - places, total);
            for (int i = 0; i < places; i++)
                center(g, won.get(i) + " WINS!", mid, top + 68 + i * 11, 0xFFFFD700);
            if (winners.isEmpty()) {
                winners.addAll(won);
                claimUntil = Mod.on("replyOn", true) ? System.currentTimeMillis() + Mod.num("reply", 60) * 1000L : 0;
                for (String w : won) HISTORY.add(0, new Win(java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("MM-dd HH:mm")), w, Giveaway.prize));
            }
            FX.draw(g);
            if (time > step * (total - places) + Mod.num("show", 10) * 1000L) stop();
            return;
        }
        int alive = total - out;
        center(g, alive + " players left", mid, top + 18, 0xFFFFFFFF);
        if (alive > 24) {
            center(g, order.get(out) + " is in danger...", mid, top + 90, 0xFFFF5555);
            FX.draw(g);
            return;
        }
        Set<String> living = new HashSet<>(order.subList(out, total));
        Set<String> finalists = new HashSet<>(order.subList(Math.max(0, total - 24), total));
        List<String> shown = new ArrayList<>(seats);
        shown.removeIf(n -> !finalists.contains(n));
        int style = game / 5, count = shown.size();
        Game info = ALL[game];
        ItemStack icon = new ItemStack(info.icon());
        int pointer = (int) (time / 150 % alive), index = 0;
        for (int i = 0; i < count; i++) {
            String name = shown.get(i);
            boolean in = living.contains(name);
            boolean marked = in && index == pointer;
            if (in) index++;
            if (style == 4) { // race: two columns of lanes
                int x = mid - 184 + (i / 12) * 188, y = top + 32 + (i % 12) * 12;
                int place = order.indexOf(name) - Math.max(0, total - count);
                long stopAt = in ? time : step * (order.indexOf(name) + 1);
                int run = (int) Math.min(100, 100 * stopAt / (step * (total - places)));
                if (place >= count - places) run = (int) Math.min(100, 100 * time / (step * (total - places)));
                if (in) run = Math.max(0, run - (int) Math.floorMod(name.hashCode() + time / 200 * (i + 3), 9L));
                g.drawString(Minecraft.getInstance().font, cut(name), x, y + 2, in ? 0xFFFFFFFF : 0xFF777777, true);
                g.fill(x + 64, y + 9, x + 180, y + 10, 0xFF555555);
                if (in) SPOTS.put(name, new int[] {x + 64 + run, y + 5});
                g.pose().pushMatrix();
                g.pose().translate(x + 64 + run, y);
                g.pose().scale(0.65f, 0.65f);
                g.renderItem(icon, 0, 0);
                g.pose().popMatrix();
                continue;
            }
            int x = mid - 150 + (i % 6) * 60, y = top + 34 + (i / 6) * 34;
            if (style == 5 || style == 9) { // ring layouts
                double angle = Math.PI * 2 * i / count;
                int radius = style == 9 ? (in ? 150 - 60 * out / (total - 1) : 160) : 150;
                x = mid + (int) (Math.cos(angle) * radius);
                y = top + 88 + (int) (Math.sin(angle) * radius * 0.4);
            }
            if (in) SPOTS.put(name, new int[] {x, y + 8});
            if (!in) {
                if (style == 7) { // fall away
                    long since = time - step * (order.indexOf(name) + 1);
                    int fall = (int) (since / 4);
                    if (y + fall < top + 165) center(g, cut(name), x, y + fall, 0xFFFF5555);
                } else center(g, info.outWord(), x, y + 10, 0xFF777777);
                continue;
            }
            if (style == 8 && (i % 6) == (time / 200 % 6)) g.fill(x - 28, y - 2, x + 28, y + 30, 0x60FFFF88);
            if (marked && (style == 2 || style == 5)) g.fill(x - 28, y - 2, x + 28, y + 30, 0x90FF3333);
            if (style != 2 || marked) g.renderItem(icon, x - 8, y);
            else g.renderItem(new ItemStack(Items.PLAYER_HEAD), x - 8, y);
            center(g, cut(name), x, y + 19, 0xFFFFFFFF);
            if (style == 6) { // health bars; the next one out drains
                int hp = name.equals(order.get(out)) ? (int) (40 - 38 * (time % step) / step) : 40;
                g.fill(x - 20, y + 29, x - 20 + hp, y + 31, hp > 15 ? 0xFF55FF55 : 0xFFFF5555);
            }
        }
        if (style == 0) {
            int height = 8 + 30 * out / Math.max(1, total - 1);
            int[] colors = {0xB0FF6A00, 0xB03070FF, 0xB0E0F4FF, 0xB050D050, 0xB0D8C070};
            g.fill(mid - 190, top + 180 - height, mid + 190, top + 180, colors[game % 5]);
        }
        if (style == 3) center(g, order.get(out) + "  vs  " + order.get(out + 1), mid, top + 170, 0xFFFF77FF);
        FX.draw(g);
    }
}
