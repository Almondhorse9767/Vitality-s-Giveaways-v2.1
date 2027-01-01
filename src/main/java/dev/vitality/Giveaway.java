package dev.vitality;

// The timed giveaway started from the Start tab.
public class Giveaway {
    public static String duration = "2m", prize = "Mystery Prize";
    public static int winners = 1;
    public static boolean games = true, manual = false;
    private static long endsAt;
    private static boolean active;
    private static long nextAt, lastTick;

    // Accepts "90", "90s", "5m" or "1h". Returns 0 if it can't be read.
    public static int seconds() {
        String s = duration.trim().toLowerCase();
        int unit = s.endsWith("h") ? 3600 : s.endsWith("m") ? 60 : 1;
        if (s.matches("\\d{1,4}[smh]")) s = s.substring(0, s.length() - 1);
        return s.matches("\\d{1,4}") ? Integer.parseInt(s) * unit : 0;
    }

    public static boolean active() { return active; }
    public static long left() { return Math.max(0, (endsAt - System.currentTimeMillis() + 999) / 1000); }

    public static void start() {
        if (seconds() == 0 || Games.running()) return;
        nextAt = 0;
        Mod.ENTRIES.clear();
        Games.stop();
        Games.forgetWinners();
        Mod.open = true;
        active = true;
        endsAt = System.currentTimeMillis() + seconds() * 1000L;
    }

    public static void cancel() {
        active = false;
        nextAt = 0;
        Mod.open = false;
    }

    public static void draw() {
        if (Mod.ENTRIES.size() < 2 || Games.running()) return;
        active = false;
        if (Mod.on("repeatOn", false)) nextAt = System.currentTimeMillis() + Mod.num("repeat", 10) * 60000L;
        if (games) Games.playRandom();
        else Games.instant();
    }

    public static void tick() {
        if (!active) {
            if (nextAt > 0 && System.currentTimeMillis() >= nextAt && !Games.running()) start();
            return;
        }
        if (left() > 0) {
            if (left() <= 5 && left() != lastTick && Mod.on("ticks", true)) FX.tick();
            lastTick = left();
            return;
        }
        Mod.open = false;
        if (!manual) draw(); // with under 2 entries it waits on the Start tab
    }
}
