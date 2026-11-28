package pl.caseclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import pl.caseclient.gui.HudEditorScreen;
import pl.caseclient.setting.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class Module {
    public final String name;
    public final String category;
    public final String description;
    public final boolean hud;
    public boolean enabled;
    public int key = -1;
    public boolean keyDown;
    public int x, y;
    public final List<Setting<?>> settings = new ArrayList<>();
    protected final Supplier<String> text;

    public ColorSetting color;
    public BoolSetting background, shadow;
    public NumberSetting scale;
    private Supplier<Integer> autoSupplier;
    private BoolSetting autoSetting;

    public Module(String name, String category, String description, Supplier<String> text) {
        this.name = name;
        this.category = category;
        this.description = description;
        this.text = text;
        this.hud = text != null;
    }

    // ---------- settings ----------
    public BoolSetting addBool(String n, boolean d) { BoolSetting s = new BoolSetting(n, d); settings.add(s); return s; }
    public NumberSetting addNum(String n, double d, double min, double max, double step) { NumberSetting s = new NumberSetting(n, d, min, max, step); settings.add(s); return s; }
    public ModeSetting addMode(String n, String d, String... modes) { ModeSetting s = new ModeSetting(n, d, modes); settings.add(s); return s; }
    public ColorSetting addColor(String n, int d) { ColorSetting s = new ColorSetting(n, d); settings.add(s); return s; }

    public void autoColor(Supplier<Integer> supplier) {
        autoSupplier = supplier;
        autoSetting = addBool("Auto Color", false);
    }

    public void addHudSettings() {
        if (!hud || color != null) return;
        color = addColor("Color", 0xFFFFFF);
        background = addBool("Background", true);
        shadow = addBool("Shadow", true);
        scale = addNum("Scale", 1.0, 0.5, 2.0, 0.1);
    }

    public boolean getBool(String n) {
        for (Setting<?> s : settings) if (s.name.equals(n) && s instanceof BoolSetting b) return b.value;
        return false;
    }

    public double getNum(String n) {
        for (Setting<?> s : settings) if (s.name.equals(n) && s instanceof NumberSetting b) return b.value;
        return 0;
    }

    public String getMode(String n) {
        for (Setting<?> s : settings) if (s.name.equals(n) && s instanceof ModeSetting b) return b.value;
        return "";
    }

    public void toggle() { enabled = !enabled; }

    public String keyName() {
        if (key < 0) return "-";
        try { return InputUtil.fromKeyCode(key, 0).getLocalizedText().getString(); }
        catch (Throwable t) { return "?"; }
    }

    // ---------- HUD ----------
    public String getText() {
        if (text == null) return "";
        try {
            String s = text.get();
            return s == null ? "" : s;
        } catch (Throwable t) {
            return name + ": -";
        }
    }

    public int textColor() {
        try {
            if (autoSetting != null && autoSetting.value && autoSupplier != null) return 0xFF000000 | autoSupplier.get();
        } catch (Throwable ignored) {}
        return 0xFF000000 | (color == null ? 0xFFFFFF : color.value);
    }

    public float s() { return scale == null ? 1f : scale.value.floatValue(); }

    protected String[] lines() {
        String t = getText();
        if (t.isEmpty() && MinecraftClient.getInstance().currentScreen instanceof HudEditorScreen) t = name;
        return t.isEmpty() ? new String[0] : t.split("\n");
    }

    protected int contentWidth(TextRenderer tr) {
        int w = 0;
        for (String l : lines()) w = Math.max(w, tr.getWidth(l));
        return w;
    }

    public int width(TextRenderer tr) { return (int) Math.ceil(contentWidth(tr) * s()); }
    public int height(TextRenderer tr) { return (int) Math.ceil(lines().length * 10 * s()); }

    public void render(DrawContext ctx, TextRenderer tr) {
        String[] ls = lines();
        if (ls.length == 0) return;
        int cw = contentWidth(tr);
        int ch = ls.length * 10;
        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(x, y, 0);
        m.scale(s(), s(), 1f);
        if (background == null || background.value) ctx.fill(-2, -2, cw + 2, ch, 0x80000000);
        int c = textColor();
        boolean sh = shadow == null || shadow.value;
        for (int i = 0; i < ls.length; i++) ctx.drawText(tr, ls[i], 0, i * 10, c, sh);
        m.pop();
    }
}
