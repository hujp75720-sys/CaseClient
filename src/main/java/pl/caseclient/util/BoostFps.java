package pl.caseclient.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.text.Text;
import pl.caseclient.module.ModuleManager;

import java.util.ArrayDeque;
import java.util.Deque;

public final class BoostFps {
    private static final int SETTLE = 100, MEASURE = 100; // 5 s czekania po przeładowaniu + 5 s pomiaru
    private static final Deque<Integer> SAMPLES = new ArrayDeque<>();
    private static int tickCounter;
    private static int phase = -1;
    private static long sum;
    private static int count;
    public static int beforeAvg = -1, afterResult = -1;
    public static int peakFps = 0;

    private BoostFps() {}

    public static int currentFps(MinecraftClient mc) {
        try { return Integer.parseInt(mc.fpsDebugString.split(" ")[0]); }
        catch (Exception e) { return 0; }
    }

    public static void tick(MinecraftClient mc) {
        int fps = currentFps(mc);
        peakFps = Math.max(peakFps, fps);
        if (++tickCounter % 20 == 0) {
            SAMPLES.addLast(fps);
            while (SAMPLES.size() > 10) SAMPLES.pollFirst();
        }
        if (phase >= 0) {
            phase--;
            if (phase < MEASURE) { sum += fps; count++; }
            if (phase < 0) {
                afterResult = count > 0 ? (int) (sum / count) : fps;
                if (mc.player != null)
                    mc.player.sendMessage(Text.literal("§b[CaseClient] §fBoost FPS: średnio §c" + beforeAvg + " §f→ §a" + afterResult + " FPS"), false);
            }
        }
    }

    public static void run() {
        MinecraftClient mc = MinecraftClient.getInstance();
        beforeAvg = (int) Math.round(SAMPLES.stream().mapToInt(i -> i).average().orElse(currentFps(mc)));
        afterResult = -1;
        sum = 0;
        count = 0;

        var o = mc.options;
        o.getGraphicsMode().setValue(GraphicsMode.FAST);
        if (o.getViewDistance().getValue() > 8) o.getViewDistance().setValue(8);
        if (o.getSimulationDistance().getValue() > 6) o.getSimulationDistance().setValue(6);
        o.getParticles().setValue(ParticlesMode.DECREASED);
        o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        o.getEntityShadows().setValue(false);
        o.getBiomeBlendRadius().setValue(0);
        o.getEntityDistanceScaling().setValue(0.75);
        o.getEnableVsync().setValue(false);
        if (!ModuleManager.isEnabled("Limit FPS")) o.getMaxFps().setValue(260);
        o.write();

        phase = SETTLE + MEASURE;
    }

    public static boolean measuring() { return phase >= 0; }
}
