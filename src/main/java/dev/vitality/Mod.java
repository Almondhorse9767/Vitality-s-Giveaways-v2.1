package dev.vitality;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;

public class Mod implements ClientModInitializer {
    public static final Map<String, String> ENTRIES = new LinkedHashMap<>();
    public static final Properties CONFIG = new Properties();
    public static boolean open = false;
    private static boolean showMenu = false;

    public static void join(String name) {
        if (!open || Games.running()) return;
        String key = name.toLowerCase(Locale.ROOT);
        if (on("ignoreOn", true)) for (String s : get("ignore", "nightbot,streamelements").split(","))
            if (s.trim().equalsIgnoreCase(key)) return;
        if (on("maxOn", false) && ENTRIES.size() >= num("max", 100)) return;
        ENTRIES.putIfAbsent(key, name);
    }

    public static void message(String name, String text) {
        Games.heard(name);
        if (text.trim().equalsIgnoreCase(get("joinWord", "!join").trim())) join(name);
    }

    public static String get(String key, String fallback) { return CONFIG.getProperty(key, fallback); }
    public static boolean on(String key, boolean fallback) { return Boolean.parseBoolean(get(key, "" + fallback)); }
    public static void put(String key, Object value) { CONFIG.setProperty(key, String.valueOf(value)); }
    public static int num(String key, int fallback) {
        try { return Math.max(1, Integer.parseInt(get(key, "").trim())); }
        catch (NumberFormatException e) { return fallback; }
    }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("vitality_giveaway.properties"); }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(file())) { CONFIG.store(w, "Keep youtubeKey private"); }
        catch (IOException e) { e.printStackTrace(); }
    }

    @Override public void onInitializeClient() {
        try (Reader r = Files.newBufferedReader(file())) { CONFIG.load(r); }
        catch (IOException e) {
            CONFIG.setProperty("twitch", "");
            CONFIG.setProperty("youtubeVideo", "");
            CONFIG.setProperty("youtubeKey", "");
            save();
        }
        BotHook.start();
        ClientCommandRegistrationCallback.EVENT.register((d, access) ->
            d.register(ClientCommandManager.literal("vg").executes(c -> { showMenu = true; return 1; })));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            Giveaway.tick();
            if (showMenu) { showMenu = false; mc.setScreen(new Menu()); }
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("vitality_giveaway", "overlay"),
            (g, delta) -> Games.draw(g));
    }
}
