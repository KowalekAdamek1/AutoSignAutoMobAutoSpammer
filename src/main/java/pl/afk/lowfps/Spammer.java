package pl.afk.lowfps;

import net.minecraft.client.Minecraft;

public class Spammer {
    public static final int COUNT = 5;
    public static final int MIN_SECONDS = 3;

    public String message = "";
    public int seconds = 30;

    // nie zapisywane: po wyjsciu z serwera spammery sa wylaczone
    public transient boolean enabled = false;
    private transient long lastSent = 0L;
    private static long lastAny = 0L;

    public static Spammer[] defaults() {
        return fix(null);
    }

    public static Spammer[] fix(Spammer[] old) {
        Spammer[] result = new Spammer[COUNT];
        for (int i = 0; i < COUNT; i++) {
            Spammer s = old != null && i < old.length && old[i] != null ? old[i] : new Spammer();
            if (s.message == null) s.message = "";
            result[i] = s;
        }
        return result;
    }

    public void toggle() {
        enabled = !enabled && !message.isBlank();
        lastSent = 0L; // pierwsza wiadomosc od razu
    }

    public static void stopAll(Spammer[] spammers) {
        for (Spammer s : spammers) s.enabled = false;
    }

    public static void tick(Minecraft mc, Spammer[] spammers) {
        long now = System.nanoTime();
        // odstep miedzy roznymi spammerami, zeby nie wyslac wszystkich naraz
        if (lastAny != 0L && now - lastAny < 1_500_000_000L) return;

        // wysyla ten, ktory najdluzej czeka po swoim czasie
        Spammer next = null;
        long best = Long.MIN_VALUE;
        for (Spammer s : spammers) {
            if (!s.enabled || s.message.isBlank()) continue;
            long overdue = s.lastSent == 0L
                    ? Long.MAX_VALUE
                    : now - s.lastSent - Math.max(MIN_SECONDS, s.seconds) * 1_000_000_000L;
            if (overdue >= 0 && overdue > best) {
                best = overdue;
                next = s;
            }
        }
        if (next == null) return;

        next.lastSent = now;
        lastAny = now;
        String text = next.message.trim();
        if (text.startsWith("/")) {
            mc.player.connection.sendCommand(text.substring(1));
        } else {
            mc.player.connection.sendChat(text);
        }
    }
}
