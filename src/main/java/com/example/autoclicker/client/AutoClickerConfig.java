package com.example.autoclicker.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Persists the two user-facing settings in {@code config/autoclicker.json}.
 * A tiny JSON file is enough here and keeps the command able to save changes
 * immediately, without a game restart.
 */
public final class AutoClickerConfig {
    public static final int MIN_SPEED = 1;
    public static final int MAX_SPEED = 500;
    public static final int DEFAULT_SPEED = 10;
    public static final ClickButton DEFAULT_BUTTON = ClickButton.LEFT;

    private static final Logger LOGGER = LoggerFactory.getLogger("autoclicker");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("autoclicker.json");

    private static ClickButton button = DEFAULT_BUTTON;
    private static int speed = DEFAULT_SPEED;

    static {
        load();
    }

    private AutoClickerConfig() {
    }

    public static ClickButton getButton() {
        return button;
    }

    public static int getSpeed() {
        return speed;
    }

    public static void setButton(ClickButton newButton) {
        button = newButton == null ? DEFAULT_BUTTON : newButton;
        save();
    }

    public static void setSpeed(int newSpeed) {
        speed = clamp(newSpeed);
        save();
    }

    public static int clamp(int value) {
        return Math.max(MIN_SPEED, Math.min(MAX_SPEED, value));
    }

    private static void load() {
        if (!Files.exists(FILE)) {
            save();
            return;
        }

        try (Reader reader = Files.newBufferedReader(FILE)) {
            JsonElement root = JsonParser.parseReader(reader);
            if (!root.isJsonObject()) {
                return;
            }

            JsonObject object = root.getAsJsonObject();
            if (object.has("button") && object.get("button").isJsonPrimitive()) {
                ClickButton parsed = ClickButton.byName(object.get("button").getAsString());
                if (parsed != null) {
                    button = parsed;
                }
            }

            if (object.has("speed") && object.get("speed").isJsonPrimitive()) {
                try {
                    speed = clamp(object.get("speed").getAsInt());
                } catch (NumberFormatException e) {
                    LOGGER.warn("Invalid speed in {}, keeping {}", FILE, speed);
                }
            }
        } catch (Exception e) {
            LOGGER.warn("Could not read {}, using defaults", FILE, e);
        }
    }

    private static void save() {
        JsonObject object = new JsonObject();
        object.addProperty("button", button.name());
        object.addProperty("speed", speed);

        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(object, writer);
            }
        } catch (Exception e) {
            LOGGER.error("Could not save {}", FILE, e);
        }
    }
}
