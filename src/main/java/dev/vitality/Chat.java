package dev.vitality;

import com.google.gson.*;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletionStage;
import net.minecraft.client.Minecraft;

public class Chat {
    private static final HttpClient HTTP = HttpClient.newHttpClient();
    public static volatile String twitchStatus = "off", youtubeStatus = "off";
    private static WebSocket socket;
    private static Thread youtube;

    private static void message(String name, String text) { Minecraft.getInstance().execute(() -> Mod.message(name, text)); }

    public static void connect() {
        disconnect();
        String channel = Mod.CONFIG.getProperty("twitch", "").trim().toLowerCase();
        if (!channel.isEmpty()) twitch(channel);
        String video = Mod.CONFIG.getProperty("youtubeVideo", "").trim();
        String key = Mod.CONFIG.getProperty("youtubeKey", "").trim();
        if (!video.isEmpty() && !key.isEmpty()) youtube(video, key);
    }

    public static void disconnect() {
        if (socket != null) socket.abort();
        if (youtube != null) youtube.interrupt();
        socket = null;
        youtube = null;
        twitchStatus = youtubeStatus = "off";
    }

    // Anonymous read-only login, so no Twitch token is needed.
    private static void twitch(String channel) {
        twitchStatus = "connecting";
        HTTP.newWebSocketBuilder().buildAsync(URI.create("wss://irc-ws.chat.twitch.tv:443"), new WebSocket.Listener() {
            private final StringBuilder buffer = new StringBuilder();
            @Override public void onOpen(WebSocket ws) {
                socket = ws;
                ws.sendText("NICK justinfan12345\r\n", true)
                  .thenCompose(w -> w.sendText("JOIN #" + channel + "\r\n", true));
                twitchStatus = "connected";
                ws.request(1);
            }
            @Override public CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
                buffer.append(data);
                if (last) {
                    for (String line : buffer.toString().split("\r\n")) {
                        if (line.startsWith("PING")) ws.sendText("PONG :tmi.twitch.tv\r\n", true);
                        int bang = line.indexOf('!'), msg = line.indexOf(" :", 1);
                        if (line.contains(" PRIVMSG ") && bang > 1 && msg > 0)
                            message(line.substring(1, bang), line.substring(msg + 2));
                    }
                    buffer.setLength(0);
                }
                ws.request(1);
                return null;
            }
            @Override public CompletionStage<?> onClose(WebSocket ws, int code, String reason) {
                twitchStatus = "closed"; return null;
            }
            @Override public void onError(WebSocket ws, Throwable error) { twitchStatus = "error"; }
        }).exceptionally(e -> { twitchStatus = "error"; return null; });
    }

    private static JsonObject get(String url) throws Exception {
        var res = HTTP.send(HttpRequest.newBuilder(URI.create(url)).build(), HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200) throw new IllegalStateException("HTTP " + res.statusCode());
        return JsonParser.parseString(res.body()).getAsJsonObject();
    }

    private static void youtube(String video, String key) {
        youtubeStatus = "connecting";
        youtube = new Thread(() -> {
            try {
                String api = "https://www.googleapis.com/youtube/v3/", k = "&key=" + URLEncoder.encode(key, StandardCharsets.UTF_8);
                String chat = get(api + "videos?part=liveStreamingDetails&id=" + URLEncoder.encode(video, StandardCharsets.UTF_8) + k)
                    .getAsJsonArray("items").get(0).getAsJsonObject()
                    .getAsJsonObject("liveStreamingDetails").get("activeLiveChatId").getAsString();
                String page = "";
                boolean history = true;
                while (!Thread.currentThread().isInterrupted()) {
                    JsonObject data = get(api + "liveChat/messages?part=snippet,authorDetails&liveChatId=" + chat + page + k);
                    youtubeStatus = "connected";
                    if (!history) for (JsonElement e : data.getAsJsonArray("items")) {
                        JsonObject item = e.getAsJsonObject();
                        JsonElement text = item.getAsJsonObject("snippet").get("displayMessage");
                        if (text != null)
                            message(item.getAsJsonObject("authorDetails").get("displayName").getAsString(), text.getAsString());
                    }
                    history = false;
                    page = "&pageToken=" + data.get("nextPageToken").getAsString();
                    Thread.sleep(Math.max(5000, data.get("pollingIntervalMillis").getAsLong()));
                }
            } catch (InterruptedException ignored) {
            } catch (Exception e) { youtubeStatus = "error (check video ID, key, quota)"; }
        }, "vg-youtube");
        youtube.setDaemon(true);
        youtube.start();
    }
}
