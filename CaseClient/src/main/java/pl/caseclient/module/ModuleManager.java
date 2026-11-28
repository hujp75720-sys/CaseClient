package pl.caseclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import pl.caseclient.util.BoostFps;
import pl.caseclient.util.Cps;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class ModuleManager {
    public static final List<Module> ALL = new ArrayList<>();
    public static double speed; // bloki/s, liczone w ticku

    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");

    private ModuleManager() {}

    private static MinecraftClient mc() { return MinecraftClient.getInstance(); }

    private static Module hud(String name, String category, boolean defaultOn, Supplier<String> s) {
        Module m = new Module(name, category, s);
        m.enabled = defaultOn;
        ALL.add(m);
        return m;
    }

    private static Module toggle(String name, boolean defaultOn) {
        Module m = new Module(name, "Gameplay", null);
        m.enabled = defaultOn;
        ALL.add(m);
        return m;
    }

    public static Module get(String name) {
        for (Module m : ALL) if (m.name.equals(name)) return m;
        return null;
    }

    public static boolean isEnabled(String name) {
        Module m = get(name);
        return m != null && m.enabled;
    }

    public static void init() {
        if (!ALL.isEmpty()) return;

        // ---- Wydajność / sieć ----
        hud("FPS", "Info", true, () -> "FPS: " + BoostFps.currentFps(mc()));
        hud("Ping", "Info", true, () -> {
            var e = mc().getNetworkHandler().getPlayerListEntry(mc().player.getUuid());
            return "Ping: " + (e == null ? 0 : e.getLatency()) + " ms";
        });
        hud("CPS", "Info", true, () -> "CPS: " + Cps.left() + " | " + Cps.right());
        hud("Memory", "Info", false, () -> {
            Runtime r = Runtime.getRuntime();
            long used = (r.totalMemory() - r.freeMemory()) / 1048576L;
            return "RAM: " + used + "/" + (r.maxMemory() / 1048576L) + " MB";
        });
        hud("Server IP", "Info", false, () -> {
            var s = mc().getCurrentServerEntry();
            return "IP: " + (s == null ? "Singleplayer" : s.address);
        });
        hud("Clock", "Info", false, () -> "Czas: " + LocalTime.now().format(CLOCK));
        hud("Nick", "Info", false, () -> "Nick: " + mc().getSession().getUsername());
        hud("Entities", "Info", false, () -> "Moby: " + mc().world.getRegularEntityCount());

        // ---- Pozycja / ruch ----
        hud("Coordinates", "Position", true, () -> {
            var p = mc().player;
            return String.format("XYZ: %.1f / %.1f / %.1f", p.getX(), p.getY(), p.getZ());
        });
        hud("Direction", "Position", false, () -> "Kierunek: " + mc().player.getHorizontalFacing().name());
        hud("Yaw/Pitch", "Position", false, () -> String.format("Yaw: %.1f  Pitch: %.1f",
                MathHelper.wrapDegrees(mc().player.getYaw()), mc().player.getPitch()));
        hud("Speed", "Position", false, () -> String.format("Speed: %.2f b/s", speed));
        hud("Fall Distance", "Position", false, () -> String.format("Spadek: %.1f", mc().player.fallDistance));
        hud("Sprint Status", "Position", false, () -> {
            var p = mc().player;
            return p.isSneaking() ? "[Skradanie]" : p.isSprinting() ? "[Sprint]" : "[Chód]";
        });

        // ---- Świat ----
        hud("Biome", "World", false, () -> "Biom: " + mc().world.getBiome(mc().player.getBlockPos())
                .getKey().map(k -> k.getValue().getPath()).orElse("?"));
        hud("Dimension", "World", false, () -> "Wymiar: " + mc().world.getRegistryKey().getValue().getPath());
        hud("World Time", "World", false, () -> {
            long t = mc().world.getTimeOfDay() % 24000L;
            long h = (t / 1000 + 6) % 24;
            long m = (t % 1000) * 60 / 1000;
            return String.format("Czas gry: %02d:%02d", h, m);
        });
        hud("Day", "World", false, () -> "Dzień: " + (mc().world.getTimeOfDay() / 24000L));
        hud("Weather", "World", false, () -> {
            var w = mc().world;
            return "Pogoda: " + (w.isThundering() ? "Burza" : w.isRaining() ? "Deszcz" : "Czysto");
        });
        hud("Light Level", "World", false, () -> "Światło: " + mc().world.getLightLevel(mc().player.getBlockPos()));

        // ---- Gracz ----
        hud("Health", "Player", false, () -> String.format("HP: %.1f", mc().player.getHealth()));
        hud("Hunger", "Player", false, () -> "Głód: " + mc().player.getHungerManager().getFoodLevel());
        hud("XP Level", "Player", false, () -> "Poziom: " + mc().player.experienceLevel);
        hud("Armor", "Player", false, () -> "Zbroja: " + mc().player.getArmor());
        hud("Gamemode", "Player", false, () -> "Tryb: " + mc().interactionManager.getCurrentGameMode().getName());
        hud("Held Item", "Player", false, () -> {
            ItemStack s = mc().player.getMainHandStack();
            if (s.isEmpty()) return "Item: ręka";
            String n = s.getName().getString();
            return s.isDamageable() ? n + " " + (s.getMaxDamage() - s.getDamage()) + "/" + s.getMaxDamage() : n + " x" + s.getCount();
        });
        hud("Inventory Items", "Player", false, () -> {
            int c = 0;
            for (ItemStack s : mc().player.getInventory().main) c += s.getCount();
            return "Przedmioty: " + c;
        });

        // ---- Gameplay (przełączniki) ----
        toggle("Low Fire", true);
        toggle("Fullbright", false);
        toggle("Toggle Sprint", false);
        toggle("No Hurt Cam", false);
        toggle("Zoom", true); // trzymaj C

        // domyślne pozycje HUD (jedna kolumna)
        int i = 0;
        for (Module m : ALL) if (m.hud) { m.x = 4; m.y = 4 + 13 * i++; }
    }
}
