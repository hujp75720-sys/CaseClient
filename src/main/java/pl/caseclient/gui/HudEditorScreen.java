package pl.caseclient.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import pl.caseclient.module.Module;
import pl.caseclient.module.ModuleManager;
import pl.caseclient.util.ConfigManager;

public class HudEditorScreen extends Screen {
    private static final int XS = 9; // rozmiar przycisku X
    private Module dragging;
    private double offX, offY;

    public HudEditorScreen() { super(Text.literal("Edytor HUD")); }

    private int[] xButton(Module m) {
        int w = m.width(textRenderer), h = m.height(textRenderer);
        int bx = m.x + w + 3 - XS;
        int by = m.y - 3 - XS - 1;
        if (by < 1) by = m.y + h + 4;
        return new int[]{bx, by};
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x44000000);
        for (Module m : ModuleManager.ALL) {
            if (!m.hud || !m.enabled) continue;
            m.render(ctx, textRenderer);
            int w = m.width(textRenderer), h = m.height(textRenderer);
            int c = m == dragging ? 0xFFA855F7 : 0x88FFFFFF;
            ctx.fill(m.x - 3, m.y - 3, m.x + w + 3, m.y - 2, c);
            ctx.fill(m.x - 3, m.y + h + 2, m.x + w + 3, m.y + h + 3, c);
            ctx.fill(m.x - 3, m.y - 3, m.x - 2, m.y + h + 3, c);
            ctx.fill(m.x + w + 2, m.y - 3, m.x + w + 3, m.y + h + 3, c);

            int[] b = xButton(m);
            boolean hover = mouseX >= b[0] && mouseX < b[0] + XS && mouseY >= b[1] && mouseY < b[1] + XS;
            ctx.fill(b[0], b[1], b[0] + XS, b[1] + XS, hover ? 0xFFFF4466 : 0xDDCC3344);
            ctx.drawText(textRenderer, "x", b[0] + 3, b[1] + 1, 0xFFFFFFFF, false);
        }
        super.render(ctx, mouseX, mouseY, delta);
    }

    private Module hit(double mx, double my) {
        for (int i = ModuleManager.ALL.size() - 1; i >= 0; i--) {
            Module m = ModuleManager.ALL.get(i);
            if (!m.hud || !m.enabled) continue;
            int w = m.width(textRenderer), h = m.height(textRenderer);
            if (mx >= m.x - 3 && mx <= m.x + w + 3 && my >= m.y - 3 && my <= m.y + h + 3) return m;
        }
        return null;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        // przycisk X – usuwa element z ekranu
        for (int i = ModuleManager.ALL.size() - 1; i >= 0; i--) {
            Module m = ModuleManager.ALL.get(i);
            if (!m.hud || !m.enabled) continue;
            int[] b = xButton(m);
            if (mx >= b[0] && mx < b[0] + XS && my >= b[1] && my < b[1] + XS) {
                m.enabled = false;
                ConfigManager.save();
                return true;
            }
        }
        Module m = hit(mx, my);
        if (m != null) {
            dragging = m;
            offX = mx - m.x;
            offY = my - m.y;
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null) {
            int w = dragging.width(textRenderer), h = dragging.height(textRenderer);
            dragging.x = MathHelper.clamp((int) (mx - offX), 3, Math.max(3, width - w - 3));
            dragging.y = MathHelper.clamp((int) (my - offY), 3, Math.max(3, height - h - 3));
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        ConfigManager.save();
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        Module m = hit(mx, my);
        if (m != null && m.scale != null) {
            m.scale.set(m.scale.value + amount * 0.1);
            ConfigManager.save();
            return true;
        }
        return super.mouseScrolled(mx, my, amount);
    }

    @Override public boolean shouldPause() { return false; }
    @Override public void removed() { ConfigManager.save(); }
}
