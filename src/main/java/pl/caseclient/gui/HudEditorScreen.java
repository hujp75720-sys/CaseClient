package pl.caseclient.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import pl.caseclient.module.Module;
import pl.caseclient.module.ModuleManager;
import pl.caseclient.util.ConfigManager;

public class HudEditorScreen extends Screen {
    private Module dragging;
    private double offX, offY;

    public HudEditorScreen() { super(Text.literal("Edytor HUD")); }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x66000000);
        for (Module m : ModuleManager.ALL) {
            if (!m.hud || !m.enabled) continue;
            String t = m.getText();
            int w = textRenderer.getWidth(t);
            ctx.fill(m.x - 2, m.y - 2, m.x + w + 2, m.y + 10, m == dragging ? 0xAA2B6CFF : 0x99000000);
            ctx.drawTextWithShadow(textRenderer, t, m.x, m.y, 0xFFFFFFFF);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, "Przeciągnij elementy myszką  |  ESC – zapisz i wyjdź",
                width / 2, height - 20, 0xFFFFFFFF);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = ModuleManager.ALL.size() - 1; i >= 0; i--) {
            Module m = ModuleManager.ALL.get(i);
            if (!m.hud || !m.enabled) continue;
            int w = textRenderer.getWidth(m.getText());
            if (mx >= m.x - 2 && mx <= m.x + w + 2 && my >= m.y - 2 && my <= m.y + 10) {
                dragging = m;
                offX = mx - m.x;
                offY = my - m.y;
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null) {
            int w = textRenderer.getWidth(dragging.getText());
            dragging.x = MathHelper.clamp((int) (mx - offX), 2, Math.max(2, width - w - 2));
            dragging.y = MathHelper.clamp((int) (my - offY), 2, height - 12);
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

    @Override public boolean shouldPause() { return false; }
    @Override public void removed() { ConfigManager.save(); }
}
