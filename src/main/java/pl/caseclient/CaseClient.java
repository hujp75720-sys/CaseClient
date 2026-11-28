package pl.caseclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import pl.caseclient.gui.ClickGuiScreen;
import pl.caseclient.gui.HudEditorScreen;
import pl.caseclient.mixin.SimpleOptionAccessor;
import pl.caseclient.module.Module;
import pl.caseclient.module.ModuleManager;
import pl.caseclient.util.BoostFps;
import pl.caseclient.util.ConfigManager;

public class CaseClient implements ClientModInitializer {
    private static KeyBinding guiKey, zoomKey;
    private static boolean lastShift;
    private static long lastShiftTime;
    private static Double savedGamma;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        ConfigManager.load();

        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.caseclient.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.caseclient"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.caseclient.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.caseclient"));

        HudRenderCallback.EVENT.register(CaseClient::renderHud);
        ClientTickEvents.END_CLIENT_TICK.register(CaseClient::tick);
        ClientLifecycleEvents.CLIENT_STOPPING.register(c -> ConfigManager.save());
    }

    public static boolean isZooming() {
        return ModuleManager.isEnabled("Zoom") && zoomKey != null && zoomKey.isPressed()
                && MinecraftClient.getInstance().currentScreen == null;
    }

    private static void renderHud(DrawContext ctx, float delta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
        if (mc.currentScreen instanceof HudEditorScreen) return;
        for (Module m : ModuleManager.ALL) {
            if (!m.hud || !m.enabled) continue;
            String t = m.getText();
            int w = mc.textRenderer.getWidth(t);
            ctx.fill(m.x - 2, m.y - 2, m.x + w + 2, m.y + 10, 0x80000000);
            ctx.drawTextWithShadow(mc.textRenderer, t, m.x, m.y, 0xFFFFFFFF);
        }
    }

    @SuppressWarnings("unchecked")
    private static void tick(MinecraftClient mc) {
        while (guiKey.wasPressed()) {
            if (mc.currentScreen == null) mc.setScreen(new ClickGuiScreen());
        }

        // podwójny lewy Shift -> edytor HUD
        boolean shift = InputUtil.isKeyPressed(mc.getWindow().getHandle(), GLFW.GLFW_KEY_LEFT_SHIFT);
        if (shift && !lastShift && mc.currentScreen == null && mc.player != null) {
            long now = System.currentTimeMillis();
            if (now - lastShiftTime < 350) { mc.setScreen(new HudEditorScreen()); lastShiftTime = 0; }
            else lastShiftTime = now;
        }
        lastShift = shift;

        BoostFps.tick(mc);
        if (mc.player == null) return;

        // prędkość (bloki/s)
        double dx = mc.player.getX() - mc.player.prevX, dz = mc.player.getZ() - mc.player.prevZ;
        ModuleManager.speed = Math.sqrt(dx * dx + dz * dz) * 20.0;

        // Toggle Sprint
        if (ModuleManager.isEnabled("Toggle Sprint")) {
            mc.options.sprintKey.setPressed(mc.options.forwardKey.isPressed());
        }

        // Fullbright (przez gamma)
        var gamma = mc.options.getGamma();
        if (ModuleManager.isEnabled("Fullbright")) {
            if (savedGamma == null) savedGamma = gamma.getValue();
            ((SimpleOptionAccessor<Double>) (Object) gamma).cc$setValueRaw(16.0);
        } else if (savedGamma != null) {
            ((SimpleOptionAccessor<Double>) (Object) gamma).cc$setValueRaw(savedGamma);
            savedGamma = null;
        }
    }
}
