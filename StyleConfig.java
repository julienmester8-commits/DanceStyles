package de.dancestyles;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class StyleConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("dancestyles/selection.json");

    public Map<String, Integer> selected = new HashMap<>();
    public int handSize = 100;
    public static StyleConfig INSTANCE = new StyleConfig();

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            StyleConfig c = new Gson().fromJson(Files.readString(FILE), StyleConfig.class);
            if (c != null && c.selected != null) INSTANCE = c;
        } catch (IOException | RuntimeException e) {
            System.err.println("[Dance Styles] Konnte Auswahl nicht laden: " + e);
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, new Gson().toJson(INSTANCE));
        } catch (IOException e) {
            System.err.println("[Dance Styles] Konnte Auswahl nicht speichern: " + e);
        }
    }
}
