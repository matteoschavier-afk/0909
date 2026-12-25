package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;

public class SkyModule extends Module {
    public final Setting.Mode preset = mode("Preset", "Galaxy", "RGB", "Galaxy", "Sunset", "Nebula", "Night", "Animated", "Custom");
    public final Setting.Color colorA = color("Color A", 0x8B5CF6);
    public final Setting.Color colorB = color("Color B", 0x0EA5E9);
    public final Setting.Num speed = num("Speed", 1.0, 0.1, 5.0, 0.1);
    public final Setting.Num transition = num("Transition (s)", 1.5, 0.0, 5.0, 0.1);
    public final Setting.Num brightness = num("Brightness", 1.0, 0.2, 1.5, 0.05);
    private String lastPreset;
    private int from, out;
    private long lastNs, changeNs;
    private float phase;

    public SkyModule(Marve ctx) {
        super(ctx, "Sky", "Himmelsfarbe mit Presets, eigenen Farben und weichen Übergängen.", Category.WORLD, "Sky");
        defaultOn();
        colorA.vis = () -> preset.is("Animated") || preset.is("Custom");
        colorB.vis = () -> preset.is("Animated");
    }
    private int target(String p) {
        float ph = phase;
        return switch (p) {
            case "RGB" -> Colors.hsb(ph * 0.05f, 0.85f, 1f);
            case "Galaxy" -> Colors.palette(ph * 0.03f, 0x120A33, 0x3B1A8C, 0x0B1C5E, 0x5B21B6);
            case "Sunset" -> Colors.palette(ph * 0.03f, 0xFF7A3D, 0xFF3D7F, 0x7A2DBF, 0xFFB347);
            case "Nebula" -> Colors.palette(ph * 0.04f, 0x0F766E, 0x7C3AED, 0xDB2777, 0x2563EB);
            case "Night" -> Colors.palette(ph * 0.02f, 0x050818, 0x0B1030, 0x0A0A24);
            case "Animated" -> Colors.lerp(colorA.get(), colorB.get(), 0.5f + 0.5f * (float) Math.sin(ph * 0.6f));
            default -> colorA.get();
        };
    }
    public int color() {
        long now = Clock.nanos();
        float dt = lastNs == 0 ? 0f : Math.min((now - lastNs) / 1e9f, 0.1f);
        lastNs = now; phase += dt * speed.f();
        String p = preset.get();
        int tgt = target(p);
        if (lastPreset == null) { lastPreset = p; from = out = tgt; changeNs = now - 100_000_000_000L; }
        if (!p.equals(lastPreset)) { lastPreset = p; from = out; changeNs = now; }
        float t = transition.get() <= 0 ? 1f : (now - changeNs) / 1e9f / transition.f();
        out = Colors.lerp(from, tgt, Anim.outCubic(t));
        return 0xFF000000 | Colors.scale(out, brightness.f());
    }
}
