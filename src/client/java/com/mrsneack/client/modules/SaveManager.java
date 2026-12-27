package com.mrsneack.client.modules;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class SaveManager {

    public static class BrokenWarningsData {
        public boolean debug = false;
        public int durabilityPercentage = 15;
        public int chatMessageDurabilityPercentage = 30;
        public int stopDurabilityPercentage = 5;
        public boolean isBreakProtectionEnabled = false;
        public boolean isChatMessageEnabled = true;
        public boolean isNotificationEnabled = true;
        public String titleColor = "FF5555";
        public String attentionColor = "AA0000";
        public String warningColor = "FFAA00";
        public String chatColor = "FFFF55";
        public String brokenProtectionCommandOutput = "FF5D00";
        public String chatCommandOutput = "FFD600";
        public String enabled_text = "00FF26";
        public String disabled_text = "FF0015";
        public String mod_name_from = "FF3400";
        public String mod_name_to = "FF7200";
        public String commands = "FF5D00";
        public String info_1 = "66DB5F";
        public String info_2 = "66DB5F";
        public String info_3 = "";
    }

    private final DebugTraceManager traceManager = new DebugTraceManager();
    private final Path path = FabricLoader.getInstance().getConfigDir().resolve("BrokenWarnings.json");
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private BrokenWarningsData brokenWarningsData = new BrokenWarningsData();

    public void save() {
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            try (BufferedWriter writer = Files.newBufferedWriter(path)) {
                gson.toJson(brokenWarningsData, writer);
            }
        } catch (IOException e) {
            traceManager.error("Error saving BrokenWarnings.json: " + e.getMessage());
        }
    }

    public BrokenWarningsData load() {
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            if (Files.notExists(path)) {
                brokenWarningsData = new BrokenWarningsData();
                save();
                return brokenWarningsData;
            }

            try (BufferedReader reader = Files.newBufferedReader(path)) {
                BrokenWarningsData loaded = gson.fromJson(reader, BrokenWarningsData.class);
                if (loaded == null) {
                    recoverInvalidConfig();
                    return brokenWarningsData;
                }

                brokenWarningsData = loaded;
                if (brokenWarningsData.durabilityPercentage < 10 || brokenWarningsData.durabilityPercentage > 45) {
                    traceManager.warn("Invalid durabilityPercentage in BrokenWarnings.json; clamping to 10..45");
                    brokenWarningsData.durabilityPercentage = Math.max(10, Math.min(45, brokenWarningsData.durabilityPercentage));
                    save();
                }

                return brokenWarningsData;
            }
        } catch (JsonParseException e) {
            traceManager.error("Invalid JSON in BrokenWarnings.json: " + e.getMessage());
            recoverInvalidConfig();
            return brokenWarningsData;
        } catch (IOException e) {
            traceManager.error("Error loading BrokenWarnings.json: " + e.getMessage());
            brokenWarningsData = new BrokenWarningsData();
            return brokenWarningsData;
        }
    }

    private void recoverInvalidConfig() {
        brokenWarningsData = new BrokenWarningsData();

        try {
            if (Files.exists(path)) {
                Path backupPath = path.resolveSibling(path.getFileName() + ".corrupt");
                Files.copy(path, backupPath, StandardCopyOption.REPLACE_EXISTING);
            }
            save();
        } catch (IOException e) {
            traceManager.error("Unable to back up invalid BrokenWarnings.json: " + e.getMessage());
        }
    }
}
