package pl.caseclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import pl.caseclient.gui.HudEditorScreen;
import pl.caseclient.setting.BoolSetting;

import java.util.ArrayList;
import java.util.List;

public class ArmorModule extends Module {
    private final BoolSetting showHand;
    private final BoolSetting durColor;

    public ArmorModule() {
        super("Armor Status", "HUD", "Armor durability with item icons", () -> "");
        showHand = addBool("Show Held Item", true);
        durColor = addBool("Color By Durability", true);
    }

    private List<ItemStack> items() {
        MinecraftClient mc = MinecraftClient.getInstance();
        List<ItemStack> list = new ArrayList<>();
        if (mc.player != null) {
            for (int i = 3; i >= 0; i--) {
                ItemStack s = mc.player.getInventory().armor.get(i);
                if (!s.isEmpty()) list.add(s);
            }
            if (showHand.value) {
                ItemStack h = mc.player.getMainHandStack();
                if (!h.isEmpty()) list.add(h);
            }
        }
        if (list.isEmpty() && mc.currentScreen instanceof HudEditorScreen) {
            ItemStack[] sample = {
                    new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.DIAMOND_CHESTPLATE),
                    new ItemStack(Items.DIAMOND_LEGGINGS), new ItemStack(Items.DIAMOND_BOOTS),
                    new ItemStack(Items.DIAMOND_SWORD)};
            for (ItemStack s : sample) { s.setDamage(s.getMaxDamage() / 4); list.add(s); }
        }
        return list;
    }

    private String num(ItemStack s) {
        if (s.isDamageable()) return String.valueOf(s.getMaxDamage() - s.getDamage());
        return s.getCount() > 1 ? String.valueOf(s.getCount()) : "";
    }

    private int contentW(TextRenderer tr, List<ItemStack> list) {
        int w = 0;
        for (ItemStack s : list) w = Math.max(w, tr.getWidth(num(s)));
        return 20 + w;
    }

    @Override
    public int width(TextRenderer tr) {
        List<ItemStack> l = items();
        return l.isEmpty() ? 0 : (int) Math.ceil(contentW(tr, l) * s());
    }

    @Override
    public int height(TextRenderer tr) {
        return (int) Math.ceil(items().size() * 18 * s());
    }

    @Override
    public void render(DrawContext ctx, TextRenderer tr) {
        List<ItemStack> list = items();
        if (list.isEmpty()) return;
        int cw = contentW(tr, list);
        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(x, y, 0);
        m.scale(s(), s(), 1f);
        if (background.value) ctx.fill(-2, -2, cw + 2, list.size() * 18, 0x80000000);
        for (int i = 0; i < list.size(); i++) {
            ItemStack st = list.get(i);
            ctx.drawItem(st, 0, i * 18);
            String n = num(st);
            if (n.isEmpty()) continue;
            int c = textColor();
            if (durColor.value && st.isDamageable()) {
                float f = (float) (st.getMaxDamage() - st.getDamage()) / st.getMaxDamage();
                c = 0xFF000000 | MathHelper.hsvToRgb(MathHelper.clamp(f, 0f, 1f) / 3f, 1f, 1f);
            }
            ctx.drawText(tr, n, 20, i * 18 + 5, c, shadow.value);
        }
        m.pop();
    }
}
