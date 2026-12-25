package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;

public class ThemeModule extends Module {
    private final Setting.Mode theme = mode("Theme", "Violet", "Violet", "Ultraviolet", "Orchid", "Ice", "Custom");
    private final Setting.Color accent = color("Accent", 0x8B5CF6);
    private final Setting.Bool rainbow = bool("Rainbow Accent", false);
    private final Setting.Num opacity = num("Panel Opacity", 0.62, 0.3, 1.0, 0.02);
    private final Setting.Num radius = num("Corner Radius", 4, 0, 8, 1);
    private String applied;

    public ThemeModule(Marve ctx) {
        super(ctx, "Theme", "Farben und Stil der Oberfläche.", Category.CLIENT, "Appearance");
        lock();
        accent.vis = () -> !rainbow.get();
    }
    public int accent() { return rainbow.get() ? Colors.hsb(Colors.time() * 0.1f, 0.6f, 1f) : accent.get(); }
    public float panelAlpha() { return opacity.f(); }
    public int radius() { return radius.i(); }

    @Override public void onTick(TickCtx t) {
        String p = theme.get();
        if (applied == null) { applied = p; return; }
        if (p.equals(applied)) return;
        applied = p;
        switch (p) {
            case "Violet" -> accent.set(0x8B5CF6);
            case "Ultraviolet" -> accent.set(0x6D28D9);
            case "Orchid" -> accent.set(0xD946EF);
            case "Ice" -> accent.set(0x38BDF8);
            default -> {}
        }
    }
}
