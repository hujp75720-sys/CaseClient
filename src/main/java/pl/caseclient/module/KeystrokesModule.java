package pl.caseclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.util.math.MatrixStack;

public class KeystrokesModule extends Module {
    public KeystrokesModule() {
        super("Keystrokes", "HUD", "Pressed keys and mouse buttons", () -> "");
        addBool("Show Mouse", true);
        addBool("Show Space", true);
    }

    private int h() {
        int h = 38;
        if (getBool("Show Mouse")) h += 20;
        if (getBool("Show Space")) h += 14;
        return h;
    }

    @Override public int width(TextRenderer tr) { return (int) Math.ceil(60 * s()); }
    @Override public int height(TextRenderer tr) { return (int) Math.ceil(h() * s()); }

    private void box(DrawContext ctx, TextRenderer tr, int x, int y, int w, int h, String label, boolean down) {
        ctx.fill(x, y, x + w, y + h, down ? 0xB0FFFFFF : 0x80000000);
        int c = down ? 0xFF101010 : textColor();
        ctx.drawText(tr, label, x + (w - tr.getWidth(label)) / 2, y + (h - 8) / 2, c, false);
    }

    @Override
    public void render(DrawContext ctx, TextRenderer tr) {
        GameOptions o = MinecraftClient.getInstance().options;
        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(x, y, 0);
        m.scale(s(), s(), 1f);
        box(ctx, tr, 20, 0, 18, 18, "W", o.forwardKey.isPressed());
        box(ctx, tr, 0, 20, 18, 18, "A", o.leftKey.isPressed());
        box(ctx, tr, 20, 20, 18, 18, "S", o.backKey.isPressed());
        box(ctx, tr, 40, 20, 18, 18, "D", o.rightKey.isPressed());
        int yy = 40;
        if (getBool("Show Mouse")) {
            box(ctx, tr, 0, yy, 29, 18, "LMB", o.attackKey.isPressed());
            box(ctx, tr, 31, yy, 29, 18, "RMB", o.useKey.isPressed());
            yy += 20;
        }
        if (getBool("Show Space")) box(ctx, tr, 0, yy, 60, 12, "SPACE", o.jumpKey.isPressed());
        m.pop();
    }
}
