package pl.caseclient.gui;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import pl.caseclient.module.Module;
import pl.caseclient.module.ModuleManager;
import pl.caseclient.setting.*;
import pl.caseclient.util.BoostFps;
import pl.caseclient.util.ConfigManager;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleConsumer;

public class ClickGuiScreen extends Screen {
    private static final String[] CATS = {"All", "HUD", "Visual", "Effects", "Gameplay"};
    private static final String[] GLYPH = {"A", "H", "V", "E", "G"};
    private static final int[] SWATCHES = {0xFFFFFF, 0xAAAAAA, 0xFF5555, 0xFFAA00, 0xFFFF55, 0x55FF55, 0x55FFFF, 0x5555FF, 0xAA55FF, 0xFF55FF};
    private static final int SIDEBAR = 40, CARD_H = 36, GAP = 6, SET_W = 196;

    private static final class Region {
        final int x1, y1, x2, y2;
        final boolean drag, overlay;
        final DoubleConsumer fn;
        Region(int x1, int y1, int x2, int y2, boolean drag, boolean overlay, DoubleConsumer fn) {
            this.x1 = x1; this.y1 = y1; this.x2 = x2; this.y2 = y2;
            this.drag = drag; this.overlay = overlay; this.fn = fn;
        }
    }

    private final List<Region> regions = new ArrayList<>();
    private Region dragRegion;
    private int catIdx = 0;
    private String query = "";
    private boolean searchFocus = true;
    private Module selected, listening;
    private ModeSetting openDropdown;
    private int ddX, ddY, ddW;
    private double scroll, setScroll, maxScroll, setMax;
    private int left, top, W, H;

    public ClickGuiScreen() { super(Text.literal("CaseClient")); }

    // ---------------- helpers ----------------
    static void rrect(DrawContext c, int x1, int y1, int x2, int y2, int r, int col) {
        if (x2 <= x1 || y2 <= y1) return;
        r = Math.min(r, Math.min((x2 - x1) / 2, (y2 - y1) / 2));
        if (r <= 0) { c.fill(x1, y1, x2, y2, col); return; }
        c.fill(x1, y1 + r, x2, y2 - r, col);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int d = r - (int) Math.round(Math.sqrt(r * r - dy * dy));
            c.fill(x1 + d, y1 + i, x2 - d, y1 + i + 1, col);
            c.fill(x1 + d, y2 - i - 1, x2 - d, y2 - i, col);
        }
    }

    private void reg(int x1, int y1, int x2, int y2, int ct, int cb, boolean drag, boolean overlay, DoubleConsumer fn) {
        y1 = Math.max(y1, ct);
        y2 = Math.min(y2, cb);
        if (y2 <= y1 || x2 <= x1) return;
        regions.add(new Region(x1, y1, x2, y2, drag, overlay, fn));
    }

    private void reg(int x1, int y1, int x2, int y2, DoubleConsumer fn) {
        reg(x1, y1, x2, y2, 0, Integer.MAX_VALUE, false, false, fn);
    }

    private void toggle(DrawContext ctx, int x, int y, boolean on) {
        rrect(ctx, x, y, x + 24, y + 12, 6, on ? 0xFFFFFFFF : 0xFF2B3248);
        int kx = on ? x + 14 : x + 2;
        rrect(ctx, kx, y + 2, kx + 8, y + 10, 4, on ? 0xFF0C1220 : 0xFF8A93AA);
    }

    private void chip(DrawContext ctx, TextRenderer tr, int x, int y, int w, int h, String label, boolean hover) {
        rrect(ctx, x, y, x + w, y + h, 4, hover ? 0x66506090 : 0x44304060);
        ctx.drawText(tr, label, x + (w - tr.getWidth(label)) / 2, y + (h - 8) / 2, 0xFFE6EAF5, false);
    }

    private static boolean in(int mx, int my, int x1, int y1, int x2, int y2) {
        return mx >= x1 && mx < x2 && my >= y1 && my < y2;
    }

    private List<Module> filtered() {
        String q = query.toLowerCase();
        String cat = CATS[catIdx];
        List<Module> out = new ArrayList<>();
        for (Module m : ModuleManager.ALL) {
            if (!cat.equals("All") && !m.category.equals(cat)) continue;
            if (!q.isEmpty() && !m.name.toLowerCase().contains(q) && !m.description.toLowerCase().contains(q)) continue;
            out.add(m);
        }
        return out;
    }

    // ---------------- render ----------------
    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        regions.clear();
        TextRenderer tr = textRenderer;
        int maxW = Math.min(width - 20, 620);
        if (selected != null) maxW = Math.min(maxW, width - 20 - SET_W - 8);
        W = Math.max(300, maxW);
        H = Math.min(height - 20, 340);
        int total = W + (selected != null ? SET_W + 8 : 0);
        left = (width - total) / 2;
        top = (height - H) / 2;

        ctx.fill(0, 0, width, height, 0x80000010);
        rrect(ctx, left, top, left + W, top + H, 8, 0xE60A1020);

        drawSidebar(ctx, tr, mx, my);
        drawHeader(ctx, tr, mx, my);
        drawGrid(ctx, tr, mx, my);
        drawFooter(ctx, tr, mx, my);
        if (selected != null) drawSettings(ctx, tr, mx, my);
        drawDropdown(ctx, tr, mx, my);
    }

    private void drawSidebar(DrawContext ctx, TextRenderer tr, int mx, int my) {
        ctx.fill(left + SIDEBAR, top + 10, left + SIDEBAR + 1, top + H - 10, 0x22FFFFFF);
        ctx.drawText(tr, Text.literal("CC").formatted(Formatting.BOLD), left + 14, top + 15, 0xFFFFFFFF, false);
        for (int i = 0; i < CATS.length; i++) {
            int x = left + 6, y = top + 44 + i * 34;
            boolean sel = i == catIdx;
            boolean hover = in(mx, my, x, y, x + 28, y + 28);
            if (sel) rrect(ctx, x, y, x + 28, y + 28, 6, 0x44FFFFFF);
            else if (hover) rrect(ctx, x, y, x + 28, y + 28, 6, 0x22FFFFFF);
            ctx.drawText(tr, GLYPH[i], x + 14 - tr.getWidth(GLYPH[i]) / 2, y + 10, sel ? 0xFFFFFFFF : 0xFF8A93AA, false);
            final int idx = i;
            reg(x, y, x + 28, y + 28, v -> { catIdx = idx; scroll = 0; });
        }
        for (int i = 0; i < CATS.length; i++) {
            int x = left + 6, y = top + 44 + i * 34;
            if (in(mx, my, x, y, x + 28, y + 28)) {
                int tw = tr.getWidth(CATS[i]);
                rrect(ctx, left + SIDEBAR + 4, y + 6, left + SIDEBAR + 16 + tw, y + 22, 4, 0xFF141A2C);
                ctx.drawText(tr, CATS[i], left + SIDEBAR + 10, y + 10, 0xFFFFFFFF, false);
            }
        }
    }

    private void drawHeader(DrawContext ctx, TextRenderer tr, int mx, int my) {
        String title = CATS[catIdx].equals("All") ? "All Modules" : CATS[catIdx];
        int hx = left + SIDEBAR + 14;
        Text bold = Text.literal(title).formatted(Formatting.BOLD);
        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(hx, top + 13, 0);
        m.scale(1.3f, 1.3f, 1f);
        ctx.drawText(tr, bold, 0, 0, 0xFFFFFFFF, false);
        m.pop();
        int tw = (int) (tr.getWidth(bold) * 1.3f);

        int en = 0, tot = 0;
        for (Module mod : ModuleManager.ALL) {
            if (CATS[catIdx].equals("All") || mod.category.equals(CATS[catIdx])) { tot++; if (mod.enabled) en++; }
        }
        String cnt = en + "/" + tot;
        int cw = tr.getWidth(cnt) + 10;
        rrect(ctx, hx + tw + 8, top + 12, hx + tw + 8 + cw, top + 26, 4, 0x44304060);
        ctx.drawText(tr, cnt, hx + tw + 13, top + 16, 0xFFE6EAF5, false);

        int closeX = left + W - 28;
        int sx = closeX - 8 - 150;
        rrect(ctx, sx, top + 10, sx + 150, top + 30, 6, searchFocus ? 0x66304068 : 0x44202840);
        boolean blink = (System.currentTimeMillis() / 500) % 2 == 0;
        if (query.isEmpty() && !searchFocus) ctx.drawText(tr, "Search", sx + 8, top + 16, 0xFF6A738A, false);
        else ctx.drawText(tr, tr.trimToWidth(query, 96) + (searchFocus && blink ? "_" : ""), sx + 8, top + 16, 0xFFFFFFFF, false);
        rrect(ctx, sx + 150 - 30, top + 13, sx + 150 - 4, top + 27, 4, 0x44304060);
        ctx.drawText(tr, "Tab", sx + 150 - 17 - tr.getWidth("Tab") / 2, top + 16, 0xFF8A93AA, false);
        reg(sx, top + 10, sx + 150, top + 30, v -> searchFocus = true);

        boolean hc = in(mx, my, closeX, top + 10, closeX + 20, top + 30);
        rrect(ctx, closeX, top + 10, closeX + 20, top + 30, 6, hc ? 0x66506090 : 0x44202840);
        ctx.drawText(tr, "x", closeX + 10 - tr.getWidth("x") / 2, top + 16, 0xFFE6EAF5, false);
        reg(closeX, top + 10, closeX + 20, top + 30, v -> close());
    }

    private void drawGrid(DrawContext ctx, TextRenderer tr, int mx, int my) {
        int gx = left + SIDEBAR + 8, gy = top + 40, gw = W - SIDEBAR - 16, gh = H - 40 - 34;
        int colW = (gw - GAP) / 2;
        List<Module> list = filtered();
        int rows = (list.size() + 1) / 2;
        int content = rows * (CARD_H + GAP);
        maxScroll = Math.max(0, content - gh);
        scroll = MathHelper.clamp(scroll, 0, maxScroll);

        ctx.enableScissor(gx, gy, gx + gw, gy + gh);
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int cx = gx + (i % 2) * (colW + GAP);
            int cy = gy + (i / 2) * (CARD_H + GAP) - (int) scroll;
            if (cy + CARD_H < gy || cy > gy + gh) continue;

            boolean hover = in(mx, my, cx, Math.max(cy, gy), cx + colW, Math.min(cy + CARD_H, gy + gh));
            int bg = m == selected ? 0x88304068 : hover ? 0x66243050 : 0x55182036;
            rrect(ctx, cx, cy, cx + colW, cy + CARD_H, 5, bg);

            rrect(ctx, cx + 8, cy + 9, cx + 22, cy + 23, 4, 0xFF3A4668);
            ctx.fill(cx + 13, cy + 14, cx + 17, cy + 18, 0xFFE8ECFF);

            ctx.drawText(tr, Text.literal(m.name).formatted(Formatting.BOLD), cx + 28, cy + 8, 0xFFFFFFFF, false);
            int avail = colW - 28 - 90;
            ctx.drawText(tr, tr.trimToWidth(m.description, Math.max(20, avail)), cx + 28, cy + 21, 0xFF8A93AA, false);

            int tx = cx + colW - 30, ty = cy + (CARD_H - 12) / 2;
            toggle(ctx, tx, ty, m.enabled);
            int ax = tx - 12;
            ctx.drawText(tr, ">", ax, ty + 2, 0xFF8A93AA, false);
            int bx = ax - 30;
            boolean lis = listening == m;
            chip(ctx, tr, bx, ty, 24, 12, lis ? "..." : tr.trimToWidth(m.keyName(), 22), in(mx, my, bx, ty, bx + 24, ty + 12));

            reg(cx, cy, cx + colW, cy + CARD_H, gy, gy + gh, false, false, v -> selected = m);
            reg(bx, ty, bx + 24, ty + 12, gy, gy + gh, false, false, v -> listening = m);
            reg(ax - 4, cy, ax + 10, cy + CARD_H, gy, gy + gh, false, false, v -> selected = m);
            reg(tx - 2, ty - 2, tx + 26, ty + 14, gy, gy + gh, false, false, v -> { m.toggle(); ConfigManager.save(); });
        }
        ctx.disableScissor();
        if (list.isEmpty()) ctx.drawText(tr, "No modules found", gx + 4, gy + 6, 0xFF6A738A, false);
    }

    private void drawFooter(DrawContext ctx, TextRenderer tr, int mx, int my) {
        int fy = top + H - 26;
        int fx = left + SIDEBAR + 14;
        chip(ctx, tr, fx, fy, 72, 18, "Boost FPS", in(mx, my, fx, fy, fx + 72, fy + 18));
        reg(fx, fy, fx + 72, fy + 18, v -> BoostFps.run());
        chip(ctx, tr, fx + 78, fy, 72, 18, "Edit HUD", in(mx, my, fx + 78, fy, fx + 150, fy + 18));
        reg(fx + 78, fy, fx + 150, fy + 18, v -> client.setScreen(new HudEditorScreen()));

        String info;
        if (BoostFps.measuring()) info = "Measuring max FPS (10 s)...";
        else if (BoostFps.afterResult >= 0) info = "Max FPS: " + BoostFps.beforeMax + " -> " + BoostFps.afterResult;
        else info = "R-Shift: close  |  2x L-Shift: HUD editor";
        int avail = left + W - 12 - (fx + 160);
        if (avail > 30) ctx.drawText(tr, tr.trimToWidth(info, avail), fx + 160, fy + 5, 0xFF8A93AA, false);
    }

    private void drawSettings(DrawContext ctx, TextRenderer tr, int mx, int my) {
        Module m = selected;
        int sx = left + W + 8, sy = top, sw = SET_W, sh = H;
        rrect(ctx, sx, sy, sx + sw, sy + sh, 8, 0xE60A1020);

        ctx.drawText(tr, Text.literal(m.name).formatted(Formatting.BOLD), sx + 12, sy + 13, 0xFFFFFFFF, false);
        int closeX = sx + sw - 22;
        toggle(ctx, closeX - 30, sy + 11, m.enabled);
        reg(closeX - 30, sy + 9, closeX - 4, sy + 25, v -> { m.toggle(); ConfigManager.save(); });
        ctx.drawText(tr, "x", closeX + 3, sy + 13, 0xFF8A93AA, false);
        reg(closeX - 2, sy + 8, closeX + 14, sy + 26, v -> { selected = null; openDropdown = null; });

        int ky = sy + 32;
        ctx.drawText(tr, "Keybind", sx + 12, ky + 3, 0xFF8A93AA, false);
        int kx = sx + sw - 12 - 56;
        chip(ctx, tr, kx, ky, 56, 14, listening == m ? "Press key..." : tr.trimToWidth(m.keyName(), 52), in(mx, my, kx, ky, kx + 56, ky + 14));
        reg(kx, ky, kx + 56, ky + 14, v -> listening = m);

        List<OrderedText> d = tr.wrapLines(Text.literal(m.description), sw - 24);
        int dy = ky + 22;
        int dl = Math.min(3, d.size());
        for (int i = 0; i < dl; i++) ctx.drawText(tr, d.get(i), sx + 12, dy + i * 10, 0xFF8A93AA, false);
        int vt = dy + dl * 10 + 8;
        int vb = sy + sh - 10;
        ctx.fill(sx + 10, vt - 4, sx + sw - 10, vt - 3, 0x22FFFFFF);

        setScroll = MathHelper.clamp(setScroll, 0, setMax);
        ctx.enableScissor(sx, vt, sx + sw, vb);
        int y = vt - (int) setScroll;
        for (Setting<?> s : m.settings) y = drawSetting(ctx, tr, s, sx + 12, y, sw - 24, vt, vb);
        ctx.disableScissor();
        int content = y - (vt - (int) setScroll);
        setMax = Math.max(0, content - (vb - vt));
        if (m.settings.isEmpty()) ctx.drawText(tr, "No settings", sx + 12, vt + 4, 0xFF6A738A, false);
    }

    private int drawSetting(DrawContext ctx, TextRenderer tr, Setting<?> s, int x, int y, int w, int vt, int vb) {
        if (s instanceof BoolSetting b) {
            ctx.drawText(tr, b.name, x, y + 4, 0xFFE6EAF5, false);
            toggle(ctx, x + w - 24, y + 2, b.value);
            reg(x, y, x + w, y + 16, vt, vb, false, false, v -> { b.toggle(); ConfigManager.save(); });
            return y + 20;
        }
        if (s instanceof ModeSetting ms) {
            ctx.drawText(tr, ms.name, x, y, 0xFF8A93AA, false);
            int by = y + 11;
            rrect(ctx, x, by, x + w, by + 16, 4, 0xAA161C30);
            ctx.drawText(tr, ms.value, x + 6, by + 4, 0xFFFFFFFF, false);
            ctx.drawText(tr, "v", x + w - 12, by + 4, 0xFF8A93AA, false);
            if (openDropdown == ms) { ddX = x; ddY = by + 16; ddW = w; }
            reg(x, by, x + w, by + 16, vt, vb, false, false, v -> openDropdown = (openDropdown == ms) ? null : ms);
            return y + 36;
        }
        if (s instanceof NumberSetting ns) {
            String val = ns.step >= 1 ? String.valueOf((int) Math.round(ns.value)) : String.format("%.2f", ns.value);
            ctx.drawText(tr, ns.name, x, y, 0xFFE6EAF5, false);
            ctx.drawText(tr, val, x + w - tr.getWidth(val), y, 0xFF8A93AA, false);
            int ty = y + 13;
            double frac = (ns.value - ns.min) / (ns.max - ns.min);
            int fw = (int) (w * frac);
            rrect(ctx, x, ty, x + w, ty + 4, 2, 0xFF2A3350);
            rrect(ctx, x, ty, x + fw, ty + 4, 2, 0xFFFFFFFF);
            rrect(ctx, x + fw - 3, ty - 2, x + fw + 3, ty + 6, 3, 0xFFFFFFFF);
            reg(x - 3, ty - 5, x + w + 3, ty + 9, vt, vb, true, false,
                    v -> ns.set(ns.min + MathHelper.clamp((v - x) / w, 0.0, 1.0) * (ns.max - ns.min)));
            return y + 26;
        }
        if (s instanceof ColorSetting cs) {
            ctx.drawText(tr, cs.name, x, y, 0xFFE6EAF5, false);
            rrect(ctx, x + w - 18, y - 1, x + w, y + 9, 3, 0xFF000000 | cs.value);
            int hy = y + 13;
            for (int i = 0; i < w; i++)
                ctx.fill(x + i, hy, x + i + 1, hy + 8, 0xFF000000 | MathHelper.hsvToRgb(i / (float) w, 1f, 1f));
            reg(x, hy - 2, x + w, hy + 10, vt, vb, true, false,
                    v -> cs.value = MathHelper.hsvToRgb((float) MathHelper.clamp((v - x) / w, 0.0, 1.0), 1f, 1f));
            int sy2 = y + 27;
            for (int i = 0; i < SWATCHES.length; i++) {
                int cx2 = x + i * 17;
                final int c = SWATCHES[i];
                rrect(ctx, cx2, sy2, cx2 + 14, sy2 + 12, 3, 0xFF000000 | c);
                reg(cx2, sy2, cx2 + 14, sy2 + 12, vt, vb, false, false, v -> cs.value = c);
            }
            return y + 46;
        }
        return y;
    }

    private void drawDropdown(DrawContext ctx, TextRenderer tr, int mx, int my) {
        if (openDropdown == null) return;
        ModeSetting ms = openDropdown;
        int ih = 14;
        int bh = ms.modes.length * ih + 4;
        int y0 = ddY + 2;
        if (y0 + bh > height - 4) y0 = Math.max(4, height - 4 - bh);
        rrect(ctx, ddX, y0, ddX + ddW, y0 + bh, 4, 0xFF111728);
        for (int i = 0; i < ms.modes.length; i++) {
            final String mo = ms.modes[i];
            int iy = y0 + 2 + i * ih;
            boolean cur = mo.equals(ms.value);
            boolean hover = in(mx, my, ddX, iy, ddX + ddW, iy + ih);
            if (cur || hover) rrect(ctx, ddX + 2, iy, ddX + ddW - 2, iy + ih, 3, cur ? 0x55FFFFFF : 0x33FFFFFF);
            ctx.drawText(tr, mo, ddX + 8, iy + 3, cur ? 0xFFFFFFFF : 0xFFB8C0D8, false);
            reg(ddX, iy, ddX + ddW, iy + ih, 0, Integer.MAX_VALUE, false, true,
                    v -> { ms.value = mo; openDropdown = null; ConfigManager.save(); });
        }
    }

    // ---------------- input ----------------
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        listening = null;
        for (int i = regions.size() - 1; i >= 0; i--) {
            Region r = regions.get(i);
            if (mx >= r.x1 && mx < r.x2 && my >= r.y1 && my < r.y2) {
                if (openDropdown != null && !r.overlay) { openDropdown = null; return true; }
                r.fn.accept(mx);
                if (r.drag) dragRegion = r;
                if (!r.overlay) ConfigManager.save();
                return true;
            }
        }
        if (openDropdown != null) { openDropdown = null; return true; }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragRegion != null) { dragRegion.fn.accept(mx); return true; }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (dragRegion != null) ConfigManager.save();
        dragRegion = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        int sx = left + W + 8;
        if (selected != null && mx >= sx && mx <= sx + SET_W) setScroll = MathHelper.clamp(setScroll - amount * 14, 0, setMax);
        else scroll = MathHelper.clamp(scroll - amount * 20, 0, maxScroll);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (listening != null) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE) listening.key = -1;
            else if (keyCode != GLFW.GLFW_KEY_ESCAPE) listening.key = keyCode;
            listening = null;
            ConfigManager.save();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE && openDropdown != null) { openDropdown = null; return true; }
        if (keyCode == GLFW.GLFW_KEY_TAB) { searchFocus = !searchFocus; return true; }
        if (searchFocus && keyCode == GLFW.GLFW_KEY_BACKSPACE) {
            if (!query.isEmpty()) query = query.substring(0, query.length() - 1);
            scroll = 0;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (searchFocus && listening == null && chr >= 32 && chr != 127) {
            query += chr;
            scroll = 0;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override public boolean shouldPause() { return false; }
    @Override public void removed() { ConfigManager.save(); }
}
