package pl.caseclient.module;

import java.util.function.Supplier;

public class Module {
    public final String name;
    public final String category;
    public final boolean hud;
    public boolean enabled;
    public int x, y;
    private final Supplier<String> text;

    public Module(String name, String category, Supplier<String> text) {
        this.name = name;
        this.category = category;
        this.text = text;
        this.hud = text != null;
    }

    public void toggle() { enabled = !enabled; }

    public String getText() {
        if (text == null) return "";
        try {
            String s = text.get();
            return s == null ? "" : s;
        } catch (Throwable t) {
            return name + ": -";
        }
    }
}
