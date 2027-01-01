package dev.vitality;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.client.Minecraft;

// Lets a bot on this PC add entrants:
// http://127.0.0.1:8765/join?token=YOURTOKEN&name=Viewer
public class BotHook {
    public static void start() {
        String token = Mod.CONFIG.getProperty("botToken", "");
        if (token.isEmpty()) {
            token = UUID.randomUUID().toString().replace("-", "");
            Mod.CONFIG.setProperty("botToken", token);
            Mod.save();
        }
        String expected = token;
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 8765), 0);
            server.createContext("/join", exchange -> {
                Map<String, String> query = new HashMap<>();
                String raw = exchange.getRequestURI().getRawQuery();
                if (raw != null) for (String part : raw.split("&")) {
                    String[] pair = part.split("=", 2);
                    if (pair.length == 2) query.put(pair[0], URLDecoder.decode(pair[1], StandardCharsets.UTF_8));
                }
                String name = query.getOrDefault("name", "").trim();
                boolean ok = expected.equals(query.get("token")) && !name.isEmpty() && name.length() <= 32;
                if (ok) Minecraft.getInstance().execute(() -> Mod.join(name));
                exchange.sendResponseHeaders(ok ? 204 : 403, -1);
                exchange.close();
            });
            server.start();
        } catch (Exception e) { e.printStackTrace(); }
    }
}
