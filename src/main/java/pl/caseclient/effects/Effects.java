package pl.caseclient.effects;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import pl.caseclient.module.Module;
import pl.caseclient.module.ModuleManager;

import java.util.concurrent.ThreadLocalRandom;

public final class Effects {
    private static Entity target;
    private static long until;
    private static boolean prevGround = true;

    private Effects() {}

    private static ParticleEffect pe(String mode) {
        ParticleEffect p = ParticleTypes.CRIT;
        switch (mode) {
            case "Stars" -> p = ParticleTypes.END_ROD;
            case "Sparks" -> p = ParticleTypes.ELECTRIC_SPARK;
            case "Hearts" -> p = ParticleTypes.HEART;
            case "Flames" -> p = ParticleTypes.FLAME;
            case "Souls" -> p = ParticleTypes.SOUL;
            case "Snow" -> p = ParticleTypes.SNOWFLAKE;
            case "Totem" -> p = ParticleTypes.TOTEM_OF_UNDYING;
            case "Notes" -> p = ParticleTypes.NOTE;
            case "Cloud" -> p = ParticleTypes.CLOUD;
            default -> p = ParticleTypes.CRIT;
        }
        return p;
    }

    private static void put(MinecraftClient mc, ParticleEffect p, double x, double y, double z, double vx, double vy, double vz) {
        mc.particleManager.addParticle(p, x, y, z, vx, vy, vz); // omija ustawienie „Cząsteczki” w grze
    }

    private static void burst(MinecraftClient mc, Entity e, ParticleEffect p, int n) {
        var r = ThreadLocalRandom.current();
        double cx = e.getX(), cy = e.getY() + e.getHeight() * 0.6, cz = e.getZ();
        for (int i = 0; i < n; i++) {
            put(mc, p,
                    cx + (r.nextDouble() - 0.5) * e.getWidth(),
                    cy + (r.nextDouble() - 0.5) * e.getHeight() * 0.6,
                    cz + (r.nextDouble() - 0.5) * e.getWidth(),
                    (r.nextDouble() - 0.5) * 0.3, r.nextDouble() * 0.2, (r.nextDouble() - 0.5) * 0.3);
        }
    }

    public static void onAttack(Entity e) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return;
        if (ModuleManager.isEnabled("Hit Effects")) {
            Module m = ModuleManager.get("Hit Effects");
            burst(mc, e, pe(m.getMode("Mode")), (int) m.getNum("Intensity") * 8);
        }
        if (ModuleManager.isEnabled("Target Effects") || ModuleManager.isEnabled("Kill Effects")) {
            target = e;
            until = System.currentTimeMillis() + 4000;
        }
    }

    /** Podgląd efektu na sobie (widoczny najlepiej w F5). */
    public static void preview(String moduleName) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        Module m = ModuleManager.get(moduleName);
        if (m == null) return;
        switch (moduleName) {
            case "Target Effects" -> { target = mc.player; until = System.currentTimeMillis() + 3000; }
            case "Hit Effects" -> burst(mc, mc.player, pe(m.getMode("Mode")), (int) m.getNum("Intensity") * 8);
            case "Kill Effects" -> burst(mc, mc.player, pe(m.getMode("Mode")), 30);
            default -> { }
        }
    }

    public static void tick(MinecraftClient mc) {
        if (mc.world == null || mc.player == null) { target = null; return; }
        var p = mc.player;
        var r = ThreadLocalRandom.current();

        if (target != null) {
            if (!target.isAlive()) {
                if (ModuleManager.isEnabled("Kill Effects"))
                    burst(mc, target, pe(ModuleManager.get("Kill Effects").getMode("Mode")), 30);
                target = null;
            } else if (System.currentTimeMillis() > until) {
                target = null;
            } else if (ModuleManager.isEnabled("Target Effects") || target == p) {
                Module t = ModuleManager.get("Target Effects");
                targetTick(mc, target, t.getMode("Mode"), (int) t.getNum("Intensity"));
            }
        }

        if (ModuleManager.isEnabled("Trail") && ModuleManager.speed > 1.0) {
            Module t = ModuleManager.get("Trail");
            ParticleEffect pt = pe(t.getMode("Mode"));
            int k = (int) t.getNum("Intensity");
            for (int i = 0; i < k; i++)
                put(mc, pt, p.getX() + (r.nextDouble() - 0.5) * 0.4, p.getY() + 0.1, p.getZ() + (r.nextDouble() - 0.5) * 0.4, 0, 0.01, 0);
        }

        boolean ground = p.isOnGround();
        if (ModuleManager.isEnabled("Jump Circle") && prevGround && !ground && p.getVelocity().y > 0.1) {
            ParticleEffect pt = pe(ModuleManager.get("Jump Circle").getMode("Mode"));
            for (int i = 0; i < 24; i++) {
                double a = i * Math.PI * 2 / 24;
                put(mc, pt, p.getX() + Math.cos(a) * 0.8, p.getY() + 0.05, p.getZ() + Math.sin(a) * 0.8, Math.cos(a) * 0.08, 0.0, Math.sin(a) * 0.08);
            }
        }
        prevGround = ground;
    }

    private static void targetTick(MinecraftClient mc, Entity e, String mode, int k) {
        double t = mc.world.getTime() + mc.getTickDelta();
        double x = e.getX(), y = e.getY(), z = e.getZ();
        double h = e.getHeight(), w = Math.max(0.5, e.getWidth());
        var r = ThreadLocalRandom.current();

        switch (mode) {
            case "Halo" -> {
                int n = 4 + k * 2;
                for (int i = 0; i < n; i++) {
                    double a = t * 0.15 + i * Math.PI * 2 / n;
                    put(mc, ParticleTypes.END_ROD, x + Math.cos(a) * 0.45, y + h + 0.2, z + Math.sin(a) * 0.45, 0, 0, 0);
                }
            }
            case "Scan" -> {
                double yy = y + ((t * 0.04) % 1.0) * h;
                int n = 6 + k * 2;
                for (int i = 0; i < n; i++) {
                    double a = i * Math.PI * 2 / n;
                    put(mc, ParticleTypes.END_ROD, x + Math.cos(a) * w, yy, z + Math.sin(a) * w, 0, 0, 0);
                }
            }
            case "Arcs" -> {
                double yy = y + h * 0.5 + Math.sin(t * 0.1) * h * 0.4;
                for (int j = 0; j < 2; j++) {
                    double a = t * 0.3 + j * Math.PI;
                    put(mc, ParticleTypes.ELECTRIC_SPARK, x + Math.cos(a) * 0.7, yy, z + Math.sin(a) * 0.7, 0, 0, 0);
                }
            }
            case "Comets" -> {
                for (int j = 0; j < 3; j++) {
                    double a = t * 0.25 + j * 2.09;
                    put(mc, ParticleTypes.END_ROD, x + Math.cos(a) * 0.8, y + h * 0.6, z + Math.sin(a) * 0.8,
                            -Math.sin(a) * 0.05, 0, Math.cos(a) * 0.05);
                }
            }
            case "Cards" -> {
                for (int i = 0; i < k; i++)
                    put(mc, ParticleTypes.CRIT, x + (r.nextDouble() - 0.5) * 1.6, y + r.nextDouble() * h, z + (r.nextDouble() - 0.5) * 1.6, 0, 0.02, 0);
            }
            case "Crystals" -> {
                for (int i = 0; i < k; i++) {
                    double a = r.nextDouble() * Math.PI * 2;
                    put(mc, ParticleTypes.END_ROD, x + Math.cos(a) * 0.7, y + r.nextDouble() * 0.5, z + Math.sin(a) * 0.7, 0, 0.04, 0);
                }
            }
            case "Cubes" -> {
                for (int i = 0; i < k; i++)
                    put(mc, ParticleTypes.WAX_ON, x + (r.nextDouble() - 0.5) * 1.4, y + r.nextDouble() * h, z + (r.nextDouble() - 0.5) * 1.4, 0, 0, 0);
            }
            case "Frost" -> {
                int n = 3 + k;
                for (int i = 0; i < n; i++) {
                    double a = t * 0.2 + i * Math.PI * 2 / n;
                    put(mc, ParticleTypes.SNOWFLAKE, x + Math.cos(a) * 0.7, y + h * 0.5 + Math.sin(t * 0.15 + i) * h * 0.4, z + Math.sin(a) * 0.7, 0, 0, 0);
                }
            }
            case "Lightning" -> {
                for (int i = 0; i < k; i++)
                    put(mc, ParticleTypes.ELECTRIC_SPARK, x + (r.nextDouble() - 0.5) * 0.4, y + h + r.nextDouble() * 1.5, z + (r.nextDouble() - 0.5) * 0.4, 0, -0.1, 0);
            }
            case "Shards" -> {
                for (int i = 0; i < k; i++) {
                    double a = r.nextDouble() * Math.PI * 2;
                    put(mc, ParticleTypes.CRIT, x, y + r.nextDouble() * h, z, Math.cos(a) * 0.15, 0.02, Math.sin(a) * 0.15);
                }
            }
            case "Spirit" -> {
                for (int i = 0; i < k; i++)
                    put(mc, ParticleTypes.SOUL, x + (r.nextDouble() - 0.5) * 0.8, y + r.nextDouble() * 0.5, z + (r.nextDouble() - 0.5) * 0.8, 0, 0.05, 0);
            }
            default -> { // Stardust
                for (int i = 0; i < k * 2; i++)
                    put(mc, ParticleTypes.END_ROD, x + (r.nextDouble() - 0.5) * 1.6, y + r.nextDouble() * (h + 0.5), z + (r.nextDouble() - 0.5) * 1.6, 0, -0.01, 0);
            }
        }
    }
}
