package pl.caseclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import pl.caseclient.util.BoostFps;
import pl.caseclient.util.Cps;
import pl.caseclient.util.Tps;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class ModuleManager {
    public static final List<Module> ALL = new ArrayList<>();
    public static double speed; // bloki/s

    public static final String[] PARTICLE_MODES = {"Crit", "Stars", "Sparks", "Hearts", "Flames", "Souls", "Snow", "Totem", "Notes", "Cloud"};
    public static final String[] TARGET_MODES = {"Arcs", "Cards", "Comets", "Crystals", "Cubes", "Frost", "Halo", "Lightning", "Scan", "Shards", "Spirit", "Stardust"};

    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");

    private ModuleManager() {}

    private static MinecraftClient mc() { return MinecraftClient.getInstance(); }

    public static Module get(String name) {
        for (Module m : ALL) if (m.name.equals(name)) return m;
        return null;
    }

    public static boolean isEnabled(String name) {
        Module m = get(name);
        return m != null && m.enabled;
    }

    public static double num(String module, String setting) {
        Module m = get(module);
        return m == null ? 0 : m.getNum(setting);
    }

    public static boolean bool(String module, String setting) {
        Module m = get(module);
        return m != null && m.getBool(setting);
    }

    private static Module hud(String name, String desc, boolean on, Supplier<String> s) {
        Module m = new Module(name, "HUD", desc, s);
        m.enabled = on;
        ALL.add(m);
        return m;
    }

    private static Module mod(String name, String cat, String desc, boolean on) {
        Module m = new Module(name, cat, desc, null);
        m.enabled = on;
        ALL.add(m);
        return m;
    }

    private static int pingMs() {
        var e = mc().getNetworkHandler().getPlayerListEntry(mc().player.getUuid());
        return e == null ? 0 : e.getLatency();
    }

    public static void init() {
        if (!ALL.isEmpty()) return;

        // ===================== HUD =====================
        Module fps = hud("FPS", "Klatki na sekundę, z maks. FPS", true,
                () -> "FPS: " + BoostFps.currentFps(mc()) + (bool("FPS", "Show Max FPS") ? "  (maks. " + BoostFps.peakFps + ")" : ""));
        fps.addBool("Show Max FPS", true);
        fps.autoColor(() -> { int f = BoostFps.currentFps(mc()); return f >= 120 ? 0x55FF55 : f >= 60 ? 0xFFFF55 : 0xFF5555; });

        Module tps = hud("TPS", "Ticki serwera na sekundę", true, () -> {
            double t = Tps.get();
            return t < 0 ? "TPS: --" : String.format("TPS: %.1f", t);
        });
        tps.autoColor(() -> { double t = Tps.get(); return t >= 19 ? 0x55FF55 : t >= 15 ? 0xFFFF55 : 0xFF5555; });

        Module ping = hud("Ping", "Opóźnienie do serwera", true, () -> "Ping: " + pingMs() + " ms");
        ping.autoColor(() -> { int p = pingMs(); return p <= 60 ? 0x55FF55 : p <= 150 ? 0xFFFF55 : 0xFF5555; });

        hud("CPS", "Kliknięcia na sekundę", true, () -> "CPS: " + Cps.left() + " | " + Cps.right());

        hud("Coordinates", "Twoja pozycja XYZ", true, () -> {
            var p = mc().player;
            return String.format("XYZ: %.1f / %.1f / %.1f", p.getX(), p.getY(), p.getZ());
        });

        Module armor = new ArmorModule();
        armor.enabled = true;
        ALL.add(armor);

        hud("Potion Status", "Aktywne efekty mikstur", false, () -> {
            var effects = mc().player.getStatusEffects();
            if (effects.isEmpty()) return "";
            StringBuilder sb = new StringBuilder();
            for (StatusEffectInstance e : effects) {
                if (sb.length() > 0) sb.append('\n');
                int s = e.getDuration() / 20;
                sb.append(e.getEffectType().getName().getString()).append(' ').append(e.getAmplifier() + 1)
                        .append("  ").append(e.getDuration() < 0 ? "**" : String.format("%d:%02d", s / 60, s % 60));
            }
            return sb.toString();
        });

        Module keys = new KeystrokesModule();
        ALL.add(keys);

        hud("Toggle Modifiers", "Sprint / skradanie", false, () -> {
            var p = mc().player;
            return p.isSneaking() ? "[Skradanie]" : p.isSprinting() ? "[Sprint]" : "[Chód]";
        });
        hud("Server IP", "Adres aktualnego serwera", false, () -> {
            var s = mc().getCurrentServerEntry();
            return "IP: " + (s == null ? "Jeden gracz" : s.address);
        });
        hud("Speed", "Prędkość w blokach na sekundę", false, () -> String.format("Prędkość: %.2f b/s", speed));
        hud("Real Time", "Zegar twojego komputera", false, () -> "Godzina: " + LocalTime.now().format(CLOCK));
        hud("Memory", "Zużycie pamięci przez grę", false, () -> {
            Runtime r = Runtime.getRuntime();
            long used = (r.totalMemory() - r.freeMemory()) / 1048576L;
            return "RAM: " + used + "/" + (r.maxMemory() / 1048576L) + " MB";
        });
        hud("Player Count", "Liczba graczy na serwerze", false, () -> "Gracze: " + mc().getNetworkHandler().getPlayerList().size());
        hud("Compass", "Kierunek patrzenia i yaw", false, () -> {
            String[] d = {"Pd", "Pd-Z", "Z", "Pn-Z", "Pn", "Pn-W", "W", "Pd-W"};
            float yaw = ((MathHelper.wrapDegrees(mc().player.getYaw()) % 360f) + 360f) % 360f;
            return d[Math.round(yaw / 45f) % 8] + String.format("  %.1f", MathHelper.wrapDegrees(mc().player.getYaw()));
        });
        hud("Biome", "Aktualny biom", false, () -> "Biom: " + mc().world.getBiome(mc().player.getBlockPos())
                .getKey().map(k -> k.getValue().getPath()).orElse("?"));
        hud("Arrow Count", "Strzały w ekwipunku", false, () -> {
            int c = 0;
            for (ItemStack s : mc().player.getInventory().main) if (s.isOf(Items.ARROW)) c += s.getCount();
            return "Strzały: " + c;
        });
        hud("Held Item", "Przedmiot trzymany w ręce", false, () -> {
            ItemStack s = mc().player.getMainHandStack();
            if (s.isEmpty()) return "Przedmiot: ręka";
            String n = s.getName().getString();
            return s.isDamageable() ? n + " " + (s.getMaxDamage() - s.getDamage()) + "/" + s.getMaxDamage() : n + " x" + s.getCount();
        });
        hud("Health", "Twoje zdrowie", false, () -> String.format("HP: %.1f", mc().player.getHealth()));
        hud("Hunger", "Poziom najedzenia", false, () -> "Głód: " + mc().player.getHungerManager().getFoodLevel());
        hud("XP Level", "Twój poziom doświadczenia", false, () -> "Poziom: " + mc().player.experienceLevel);
        hud("Light Level", "Poziom światła pod nogami", false, () -> "Światło: " + mc().world.getLightLevel(mc().player.getBlockPos()));
        hud("Day Counter", "Numer dnia w grze", false, () -> "Dzień: " + (mc().world.getTimeOfDay() / 24000L));
        hud("Entities", "Załadowane moby i obiekty", false, () -> "Moby: " + mc().world.getRegularEntityCount());
        hud("Gamemode", "Twój tryb gry", false, () -> "Tryb: " + mc().interactionManager.getCurrentGameMode().getName());
        hud("Dimension", "Aktualny wymiar", false, () -> "Wymiar: " + mc().world.getRegistryKey().getValue().getPath());
        hud("Weather", "Aktualna pogoda", false, () -> {
            var w = mc().world;
            return "Pogoda: " + (w.isThundering() ? "Burza" : w.isRaining() ? "Deszcz" : "Czysto");
        });
        hud("World Time", "Zegar w świecie gry", false, () -> {
            long t = mc().world.getTimeOfDay() % 24000L;
            return String.format("Czas gry: %02d:%02d", (t / 1000 + 6) % 24, (t % 1000) * 60 / 1000);
        });
        hud("Nick", "Twój nick", false, () -> "Nick: " + mc().getSession().getUsername());

        // ===================== WIZUALNE =====================
        Module lf = mod("Low Fire", "Visual", "Obniża nakładkę ognia", true);
        lf.addNum("Height", 0.35, 0.0, 0.6, 0.05);
        Module ls = mod("Low Shield", "Visual", "Obniża tarczę w pierwszej osobie", false);
        ls.addNum("Height", 0.25, 0.0, 0.6, 0.05);
        mod("Fullbright", "Visual", "Maksymalna jasność wszędzie", false);
        mod("No Hurt Cam", "Visual", "Usuwa trzęsienie kamery po ciosie", false);
        Module zoom = mod("Zoom", "Visual", "Przytrzymaj C, aby przybliżyć", true);
        zoom.addNum("Zoom Level", 4.0, 1.5, 10.0, 0.5);
        Module tc = mod("Time Changer", "Visual", "Stała pora dnia (tylko u ciebie)", false);
        tc.addNum("Time", 6000, 0, 24000, 500);

        // ===================== WYDAJNOŚĆ =====================
        Module lim = mod("Limit FPS", "Performance", "Ustaw maksymalną liczbę FPS", false);
        lim.addNum("Limit", 60, 10, 260, 10);

        // ===================== ROZGRYWKA =====================
        mod("Toggle Sprint", "Gameplay", "Sprint automatycznie podczas ruchu", false);
        Module fr = mod("Friends", "Gameplay", "/friend add|remove|list <nick>", false);
        fr.addBool("Protect Friends", true);

        // ===================== EFEKTY =====================
        Module te = mod("Target Effects", "Effects", "Efekt wokół gracza, z którym walczysz", true);
        te.addMode("Mode", "Halo", TARGET_MODES);
        te.addNum("Intensity", 2, 1, 5, 1);
        Module he = mod("Hit Effects", "Effects", "Cząsteczki na trafionym celu", true);
        he.addMode("Mode", "Crit", PARTICLE_MODES);
        he.addNum("Intensity", 2, 1, 5, 1);
        Module ke = mod("Kill Effects", "Effects", "Efekt po zabiciu gracza", false);
        ke.addMode("Mode", "Totem", PARTICLE_MODES);
        Module tr = mod("Trail", "Effects", "Cząsteczki za tobą", false);
        tr.addMode("Mode", "Stars", PARTICLE_MODES);
        tr.addNum("Intensity", 2, 1, 5, 1);
        Module jc = mod("Jump Circle", "Effects", "Pierścień w miejscu skoku", false);
        jc.addMode("Mode", "Stars", PARTICLE_MODES);

        for (Module m : ALL) m.addHudSettings();

        int a = 0, b = 0;
        for (Module m : ALL) {
            if (!m.hud) continue;
            if (m.enabled && !(m instanceof ArmorModule)) { m.x = 4; m.y = 4 + 12 * a++; }
            else { m.x = 190; m.y = 4 + 12 * b++; }
        }
        armor.x = 4;
        armor.y = 100;
        keys.x = 4;
        keys.y = 190;
    }
}
