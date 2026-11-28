package pl.caseclient.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import pl.caseclient.module.Module;
import pl.caseclient.module.ModuleManager;
import pl.caseclient.util.BoostFps;
import pl.caseclient.util.ConfigManager;

import java.util.List;

public class ClickGuiScreen extends Screen {
    private static final int W = 280, H = 260, ROW = 18;
    private TextFieldWidget search;
    private double scroll;
    private int left, top, listTop, listBottom;

    public ClickGuiScreen() { super(Text.literal("CaseClient")); }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        listTop = top + 48;
        listBottom = top + H - 62;

        search = new TextFieldWidget(textRenderer, left + 10, top + 26, W - 20, 16, Text.literal("Szukaj"));
        search.setSuggestion("Szukaj modułu...");
        search.setChangedListener(s -> { scroll = 0; search.setSuggestion(s.isEmpty() ? "Szukaj modułu..." : ""); });
        addDrawableChild(search);
        setInitialFocus(search);

        addDrawableChild(ButtonWidget.builder(Text.literal("Boost FPS"), b -> BoostFps.run())
                .dimensions(left + 10, top + H - 28, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Edytuj HUD"), b -> client.setScreen(new HudEditorScreen()))
                .dimensions(left + W - 110, top + H - 28, 100, 20).build());
    }

    private List<Module> filtered() {
        String q = search == null ? "" : search.getText().toLowerCase();
        return ModuleManager.ALL.stream().filter(m -> m.name.toLowerCase().contains(q)).toList();
    }

    private double maxScroll() { return Math.max(0, filtered().size() * ROW - (listBottom - listTop)); }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx);
        ctx.fill(left, top, left + W, top + H, 0xE0101018);
        ctx.fill(left, top, left + W, top + 20, 0xFF2B6CFF);
        ctx.drawTextWithShadow(textRenderer, "CaseClient  |  1.20.1", left + 8, top + 6, 0xFFFFFFFF);

        ctx.enableScissor(left, listTop, left + W, listBottom);
        List<Module> list = filtered();
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int y = listTop + i * ROW - (int) scroll;
            if (y + ROW < listTop || y > listBottom) continue;
            boolean hover = mouseX >= left && mouseX <= left + W && mouseY >= y && mouseY < y + ROW
                    && mouseY >= listTop && mouseY < listBottom;
            ctx.fill(left + 6, y, left + W - 6, y + ROW - 2, hover ? 0xFF2A2A3A : 0xFF1A1A24);
            ctx.drawTextWithShadow(textRenderer, m.name, left + 12, y + 5, 0xFFFFFFFF);
            ctx.drawTextWithShadow(textRenderer, m.category, left + 130, y + 5, 0xFF888888);
            String st = m.enabled ? "ON" : "OFF";
            ctx.drawTextWithShadow(textRenderer, st, left + W - 12 - textRenderer.getWidth(st), y + 5,
                    m.enabled ? 0xFF55FF55 : 0xFFAAAAAA);
        }
        ctx.disableScissor();

        String info;
        if (BoostFps.measuring()) info = "Boost FPS: mierzę przez 10 s...";
        else if (BoostFps.afterResult >= 0) info = "Max FPS: " + BoostFps.beforeMax + "  →  " + BoostFps.afterResult;
        else info = "Prawy Shift – zamknij  |  2x lewy Shift – edycja HUD";
        ctx.drawTextWithShadow(textRenderer, info, left + 10, top + H - 48, 0xFFCCCCCC);

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        scroll = MathHelper.clamp(scroll - amount * ROW, 0, maxScroll());
        return true;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        if (mx >= left && mx <= left + W && my >= listTop && my < listBottom) {
            int idx = (int) ((my - listTop + scroll) / ROW);
            List<Module> list = filtered();
            if (idx >= 0 && idx < list.size()) {
                list.get(idx).toggle();
                ConfigManager.save();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override public boolean shouldPause() { return false; }
    @Override public void removed() { ConfigManager.save(); }
}
