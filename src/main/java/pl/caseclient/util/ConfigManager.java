package pl.caseclient.util;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import pl.caseclient.module.Module;
import pl.caseclient.module.ModuleManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("caseclient.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ConfigManager() {}

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module m : ModuleManager.ALL) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled);
            if (m.hud) { o.addProperty("x", m.x); o.addProperty("y", m.y); }
            root.add(m.name, o);
        }
        try { Files.writeString(FILE, GSON.toJson(root)); } catch (IOException ignored) {}
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            for (Module m : ModuleManager.ALL) {
                if (!root.has(m.name)) continue;
                JsonObject o = root.getAsJsonObject(m.name);
                if (o.has("enabled")) m.enabled = o.get("enabled").getAsBoolean();
                if (o.has("x")) m.x = o.get("x").getAsInt();
                if (o.has("y")) m.y = o.get("y").getAsInt();
            }
        } catch (Exception ignored) {}
    }
}
