package com.example.infoboard;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class BoardConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("infoboard.json");
    private static BoardConfig instance = new BoardConfig();

    // Position as a fraction of the free screen space (0 = left/top, 1 = right/bottom),
    // so the board stays in place when the window or GUI scale changes.
    public double x = 0.01;
    public double y = 0.02;
    public long totalSeconds = 0;

    public static BoardConfig get() {
        return instance;
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            BoardConfig loaded = GSON.fromJson(Files.readString(FILE), BoardConfig.class);
            if (loaded != null) instance = loaded;
        } catch (IOException | RuntimeException e) {
            System.err.println("[InfoBoard] Could not read config: " + e.getMessage());
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(instance));
        } catch (IOException e) {
            System.err.println("[InfoBoard] Could not save config: " + e.getMessage());
        }
    }
}
