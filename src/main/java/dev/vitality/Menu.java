package dev.vitality;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import java.io.IOException;
import java.nio.file.Files;
import net.fabricmc.loader.api.FabricLoader;

public class Menu extends Screen {
    private static int tab = 0, page = 0;
    private String note = "";

    public Menu() { super(Component.literal("Vitality's Giveaways")); }

    private void button(String label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run()).bounds(x, y, w, 20).build());
    }

    private void box(int x, int y, int w, String value, Consumer<String> onChange) {
        EditBox box = new EditBox(font, x, y, w, 20, Component.literal("input"));
        box.setMaxLength(64);
        box.setValue(value);
        box.setResponder(onChange);
        addRenderableWidget(box);
    }

    private void field(String key, int y) {
        box(width / 2 - 100, y, 200, Mod.CONFIG.getProperty(key, ""), v -> Mod.CONFIG.setProperty(key, v));
    }

    private void closeIfPlaying() { if (Games.running()) onClose(); }

    private void toggle(String label, String key, boolean fallback, int x, int y, int w) {
        boolean on = Mod.on(key, fallback);
        button(label + (on ? "ON" : "OFF"), x, y, w, () -> { Mod.put(key, !on); Mod.save(); rebuildWidgets(); });
    }

    private void setting(String key, int x, int y, int w, String fallback) {
        box(x, y, w, Mod.get(key, fallback), v -> Mod.put(key, v));
    }

    private void addFake(int count) {
        for (int i = 0; i < count; i++) {
            int n = Mod.ENTRIES.size() + 1;
            Mod.ENTRIES.put("test" + n, "Test" + n);
        }
    }

    private void export() {
        StringBuilder csv = new StringBuilder("time,winner,prize\n");
        for (Games.Win w : Games.HISTORY)
            csv.append(cell(w.when())).append(',').append(cell(w.name())).append(',').append(cell(w.prize())).append('\n');
        try {
            Files.writeString(FabricLoader.getInstance().getConfigDir().resolve("vitality_wins.csv"), csv);
            note = "Saved to config/vitality_wins.csv";
        } catch (IOException e) { note = "Export failed"; }
    }

    private static String cell(String s) { // stops spreadsheets running names as formulas
        if (!s.isEmpty() && "=+-@".indexOf(s.charAt(0)) >= 0) s = "'" + s;
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    @Override protected void init() {
        String[] tabs = {"Start", "Games", "Wins", "Extras", "Setup", "Test", "Settings"};
        for (int i = 0; i < tabs.length; i++) {
            int t = i;
            button(tabs[i], width / 2 - 161 + i * 46, 30, 45, () -> { tab = t; note = ""; rebuildWidgets(); });
        }
        int mid = width / 2, x = mid - 100, left = mid - 150, right = mid + 2;
        if (tab == 0) {
            box(left, 68, 176, Giveaway.duration, v -> Giveaway.duration = v);
            String[] presets = {"30s", "1m", "2m", "5m", "10m"};
            for (int i = 0; i < presets.length; i++) {
                String p = presets[i];
                button(p, left + i * 36, 90, 32, () -> { Giveaway.duration = p; rebuildWidgets(); });
            }
            button("-", width / 2 + 60, 68, 20, () -> Giveaway.winners = Math.max(1, Giveaway.winners - 1));
            button("+", width / 2 + 130, 68, 20, () -> Giveaway.winners = Math.min(10, Giveaway.winners + 1));
            box(left, 128, 300, Giveaway.prize, v -> Giveaway.prize = v);
            button("Games: " + (Giveaway.games ? "ON" : "OFF"), left, 156, 148,
                () -> { Giveaway.games = !Giveaway.games; rebuildWidgets(); });
            button("Manual start: " + (Giveaway.manual ? "ON" : "OFF"), width / 2 + 2, 156, 148,
                () -> { Giveaway.manual = !Giveaway.manual; rebuildWidgets(); });
            if (Giveaway.active()) {
                button("Draw now", left, 182, 148, () -> { Giveaway.draw(); closeIfPlaying(); });
                button("Cancel", width / 2 + 2, 182, 148, () -> { Giveaway.cancel(); rebuildWidgets(); });
            } else {
                button("START GIVEAWAY", left, 182, 300, () -> { Giveaway.start(); if (Giveaway.active()) onClose(); });
            }
            button("Reroll unclaimed", x, 208, 200, () -> { Games.reroll(); closeIfPlaying(); });
        } else if (tab == 1) {
            for (int i = 0; i < 10; i++) {
                int g = page * 10 + i;
                button(Games.ALL[g].name(), width / 2 - 153 + (i / 5) * 156, 64 + (i % 5) * 22, 150,
                    () -> { Games.play(g); closeIfPlaying(); });
            }
            button("< Page", width / 2 - 153, 178, 98, () -> { page = (page + 4) % 5; rebuildWidgets(); });
            button("Random", width / 2 - 49, 178, 98, () -> { Games.playRandom(); closeIfPlaying(); });
            button("Page >", width / 2 + 55, 178, 98, () -> { page = (page + 1) % 5; rebuildWidgets(); });
            button("Stop game", x, 202, 200, Games::stop);
        } else if (tab == 2) {
            button("Reroll", left, 208, 148, () -> { Games.reroll(); closeIfPlaying(); });
            button("Clear", right, 208, 148, () -> { Games.HISTORY.clear(); rebuildWidgets(); });
        } else if (tab == 3) {
            setting("max", mid - 45, 60, 60, "100");
            toggle("", "maxOn", false, mid + 90, 60, 60);
            setting("reply", mid - 45, 84, 60, "60");
            toggle("", "replyOn", true, mid + 90, 84, 60);
            setting("repeat", mid - 45, 108, 60, "10");
            toggle("", "repeatOn", false, mid + 90, 108, 60);
            box(mid - 70, 132, 154, Mod.get("ignore", "nightbot,streamelements"), v -> Mod.put("ignore", v));
            toggle("", "ignoreOn", true, mid + 90, 132, 60);
            button("Copy last winner", left, 162, 148, () -> {
                if (Games.HISTORY.isEmpty()) return;
                minecraft.keyboardHandler.setClipboard(Games.HISTORY.get(0).name());
                note = "Copied";
            });
            button("Export wins (CSV)", right, 162, 148, this::export);
        } else if (tab == 4) {
            field("twitch", 68);
            field("youtubeVideo", 106);
            setting("joinWord", x, 144, 200, "!join");
            button("Save and connect", left, 174, 148, () -> { Mod.save(); Chat.connect(); });
            button("Disconnect", right, 174, 148, Chat::disconnect);
        } else if (tab == 5) {
            int[] amounts = {1, 5, 25, 100, 1000};
            for (int i = 0; i < amounts.length; i++) {
                int n = amounts[i];
                button("+" + n, left + i * 61, 68, 56, () -> addFake(n));
            }
            button("Simulate join", left, 96, 148, () ->
                Mod.message("Viewer" + (int) (Math.random() * 10000), Mod.get("joinWord", "!join")));
            button("Start 30s test", right, 96, 148, () -> {
                Giveaway.duration = "30s";
                Giveaway.start();
                addFake(10);
            });
            button(Mod.open ? "Close entries" : "Open entries", left, 124, 148, () -> { Mod.open = !Mod.open; rebuildWidgets(); });
            button("Clear list", right, 124, 148, () -> { Mod.ENTRIES.clear(); Games.stop(); });
        } else {
            toggle("Sound: ", "sound", true, left, 60, 148);
            toggle("Clock ticks: ", "ticks", true, left, 84, 148);
            toggle("Animation: ", "anim", true, right, 60, 148);
            toggle("Blood: ", "blood", true, right, 84, 148);
            button("Winner shown: " + Mod.num("show", 10) + "s", left, 108, 300, () -> {
                Mod.put("show", Mod.num("show", 10) % 20 + 5);
                Mod.save();
                rebuildWidgets();
            });
            button("Play demo", left, 140, 148, () -> { addFake(12); Games.playRandom(); closeIfPlaying(); });
            button("Move / resize boxes", right, 140, 148, () -> minecraft.setScreen(new LayoutScreen()));
        }
    }

    @Override public void onClose() {
        Mod.save();
        super.onClose();
    }

    private void text(GuiGraphics g, String s, int x, int y, int color) { g.drawCenteredString(font, s, x, y, color); }

    @Override public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);
        int x = width / 2 - 165;
        g.fill(x, 6, x + 330, 244, 0xE00B1B33);
        g.fill(x, 6, x + 330, 8, 0xFF55FFFF);
        g.fill(x, 242, x + 330, 244, 0xFF55FFFF);
        g.fill(width / 2 - 161 + tab * 46, 51, width / 2 - 116 + tab * 46, 53, 0xFF55FFFF);
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int mid = width / 2;
        text(g, "Vitality's Giveaways", mid, 16, 0xFF55FFFF);
        if (tab == 0) {
            int s = Giveaway.seconds();
            text(g, "Duration = " + (s == 0 ? "?" : String.format("%d:%02d", s / 60, s % 60)), mid - 62, 57, 0xFF80FFB0);
            text(g, "Winners", mid + 105, 57, 0xFFFFFFFF);
            text(g, String.valueOf(Giveaway.winners), mid + 105, 74, 0xFFFFFFFF);
            text(g, "Prize", mid, 117, 0xFFFFFFFF);
            if (Giveaway.active()) text(g, Mod.ENTRIES.size() + " in, " + Giveaway.left() + "s left", mid, 231, 0xFFFFFFFF);
        } else if (tab == 1) {
            text(g, "Entrants: " + Mod.ENTRIES.size() + " (need 2) - page " + (page + 1) + "/5", mid, 55, 0xFFFFFFFF);
        } else if (tab == 2) {
            text(g, "Winners (" + Games.HISTORY.size() + ")", mid, 55, 0xFF55FFFF);
            if (Games.HISTORY.isEmpty()) text(g, "No winners yet", mid, 80, 0xFFAAAAAA);
            for (int i = 0; i < Math.min(11, Games.HISTORY.size()); i++) {
                Games.Win w = Games.HISTORY.get(i);
                text(g, w.when() + "  " + w.name() + "  " + w.prize(), mid, 70 + i * 12, 0xFFFFFFFF);
            }
        } else if (tab == 3) {
            String[] labels = {"Max entries", "Reply seconds", "Repeat minutes", "Ignore list"};
            for (int i = 0; i < labels.length; i++)
                g.drawString(font, labels[i], mid - 152, 66 + i * 24, 0xFFFFFFFF, true);
            text(g, note.isEmpty() ? "Each name counts once per giveaway." : note, mid, 190, 0xFFAAAAAA);
        } else if (tab == 4) {
            text(g, "Twitch channel - " + Chat.twitchStatus, mid, 56, 0xFFFFFFFF);
            text(g, "YouTube video ID - " + Chat.youtubeStatus, mid, 94, 0xFFFFFFFF);
            text(g, "Join word", mid, 132, 0xFFFFFFFF);
        } else if (tab == 5) {
            text(g, "Add fake viewers", mid, 56, 0xFFFFFFFF);
            text(g, "Entrants: " + Mod.ENTRIES.size() + (Mod.open ? " (open)" : " (closed)"), mid, 154, 0xFFFFFFFF);
        }
    }

    @Override public boolean isPauseScreen() { return false; }
}
