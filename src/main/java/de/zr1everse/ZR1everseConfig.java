package de.zr1everse;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class ZR1everseConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("zr1everse.json");

    public String killEffect = "kill";
    public String totemEffect = "maze";
    public boolean onlyMyKills = true;
    public boolean killSound = true;
    public float soundVolume = 0.75f;

    public static ZR1everseConfig INSTANCE = new ZR1everseConfig();

    private ZR1everseConfig() {}

    public static void load() {
        if (Files.exists(FILE)) {
            try {
                String json = Files.readString(FILE, StandardCharsets.UTF_8);
                ZR1everseConfig loaded = GSON.fromJson(json, ZR1everseConfig.class);
                if (loaded != null) {
                    INSTANCE = loaded;
                    return;
                }
            } catch (Exception ignored) {
            }
        }
        INSTANCE = new ZR1everseConfig();
        save();
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(INSTANCE), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    public static void reset() {
        INSTANCE = new ZR1everseConfig();
        save();
    }
}
