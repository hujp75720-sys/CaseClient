package pl.caseclient.util;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import pl.caseclient.module.Module;
import pl.caseclient.module.ModuleManager;
import pl.caseclient.setting.Setting;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("caseclient.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ConfigManager() {}

    public static void save() {
        JsonObject root = new JsonObject();
        JsonObject mods = new JsonObject();
        for (Module m : ModuleManager.ALL) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled);
            o.addProperty("key", m.key);
            if (m.hud) { o.addProperty("x", m.x); o.addProperty("y", m.y); }
            JsonObject st = new JsonObject();
            for (Setting<?> s : m.settings) st.add(s.name, s.save());
            o.add("settings", st);
            mods.add(m.name, o);
        }
        root.add("modules", mods);
        JsonArray fr = new JsonArray();
        for (String f : Friends.NAMES) fr.add(f);
        root.add("friends", fr);
        try { Files.writeString(FILE, GSON.toJson(root)); } catch (IOException ignored) {}
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            if (root.has("friends"))
                for (JsonElement e : root.getAsJsonArray("friends")) Friends.NAMES.add(e.getAsString());
            if (!root.has("modules")) return;
            JsonObject mods = root.getAsJsonObject("modules");
            for (Module m : ModuleManager.ALL) {
                if (!mods.has(m.name)) continue;
                JsonObject o = mods.getAsJsonObject(m.name);
                if (o.has("enabled")) m.enabled = o.get("enabled").getAsBoolean();
                if (o.has("key")) m.key = o.get("key").getAsInt();
                if (o.has("x")) m.x = o.get("x").getAsInt();
                if (o.has("y")) m.y = o.get("y").getAsInt();
                if (o.has("settings")) {
                    JsonObject st = o.getAsJsonObject("settings");
                    for (Setting<?> s : m.settings) if (st.has(s.name)) s.load(st.get(s.name));
                }
            }
        } catch (Exception ignored) {}
    }
}
