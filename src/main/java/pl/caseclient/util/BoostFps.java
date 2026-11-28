package pl.caseclient.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.text.Text;

import java.util.ArrayDeque;
import java.util.Deque;

public final class BoostFps {
    private static final Deque<Integer> SAMPLES = new ArrayDeque<>();
    private static int tickCounter;
    private static int measureTicks = -1;
    private static int afterMax;
    public static int beforeMax = -1, afterResult = -1;

    private BoostFps() {}

    public static int currentFps(MinecraftClient mc) {
        try { return Integer.parseInt(mc.fpsDebugString.split(" ")[0]); }
        catch (Exception e) { return 0; }
    }

    /** wołane co tick */
    public static void tick(MinecraftClient mc) {
        int fps = currentFps(mc);
        if (++tickCounter % 20 == 0) {
            SAMPLES.addLast(fps);
            while (SAMPLES.size() > 10) SAMPLES.pollFirst();
        }
        if (measureTicks >= 0) {
            afterMax = Math.max(afterMax, fps);
            if (--measureTicks < 0) {
                afterResult = afterMax;
                if (mc.player != null)
                    mc.player.sendMessage(Text.literal("§b[CaseClient] §fBoost FPS: max FPS §c" + beforeMax + " §f→ §a" + afterResult), false);
            }
        }
    }

    public static void run() {
        MinecraftClient mc = MinecraftClient.getInstance();
        beforeMax = SAMPLES.stream().mapToInt(i -> i).max().orElse(currentFps(mc));
        afterResult = -1;
        afterMax = 0;

        var o = mc.options;
        o.getGraphicsMode().setValue(GraphicsMode.FAST);
        o.getViewDistance().setValue(6);
        o.getSimulationDistance().setValue(5);
        o.getParticles().setValue(ParticlesMode.MINIMAL);
        o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        o.getEntityShadows().setValue(false);
        o.getBiomeBlendRadius().setValue(0);
        o.getMaxFps().setValue(260);          // 260 = bez limitu
        o.getEnableVsync().setValue(false);
        o.write();

        measureTicks = 200;                   // mierz 10 sekund po optymalizacji
    }

    public static boolean measuring() { return measureTicks >= 0; }
}
