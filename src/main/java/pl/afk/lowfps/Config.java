package pl.afk.lowfps;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public boolean limitFps = false;
    public int fps = 1;
    public boolean smoothChat = false;
    public boolean onlyHostile = true;
    public double delaySeconds = 1.0;
    public boolean autoSign = false;
    public String[] signLines = {"", "", "", ""};
    public Spammer[] spammers = Spammer.defaults();

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("afklowfps.json");
    }

    public static Config load() {
        try {
            Config c = new Gson().fromJson(Files.readString(path()), Config.class);
            if (c != null) {
                c.fps = Math.max(1, Math.min(60, c.fps));
                c.delaySeconds = Math.max(0.5, Math.min(5.0, c.delaySeconds));
                if (c.signLines == null || c.signLines.length != 4) c.signLines = new String[]{"", "", "", ""};
                for (int i = 0; i < 4; i++) if (c.signLines[i] == null) c.signLines[i] = "";
                c.spammers = Spammer.fix(c.spammers);
                return c;
            }
        } catch (Exception ignored) {
            // brak pliku - ustawienia domyslne
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(path(), new Gson().toJson(this));
        } catch (Exception e) {
            System.err.println("[AFK Low FPS] Nie mozna zapisac configu: " + e);
        }
    }
}
