package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import java.util.*;

/** Basis für Effekte aus leuchtenden Bändern. */
abstract class RingModule extends Module {
    protected final Setting.Color color;
    protected final Setting.Bool rainbow;
    protected final Mesh mesh = new Mesh();

    RingModule(Marve ctx, String name, String desc, Category cat, String sub, int rgb) {
        super(ctx, name, desc, cat, sub);
        color = color("Color", rgb);
        rainbow = bool("Rainbow", false);
        color.vis = () -> !rainbow.get();
    }

    /** Flacher Ring um (x,y,z), kameraRELATIV; innen transparent. */
    protected void ring(float x, float y, float z, float radius, float width, float alpha) {
        for (int i = 0; i < 40; i++) {
            float a = i / 40f, b = (i + 1) / 40f;
            float ca = (float) Math.cos(a * Math.PI * 2), sa = (float) Math.sin(a * Math.PI * 2);
            float cb = (float) Math.cos(b * Math.PI * 2), sb = (float) Math.sin(b * Math.PI * 2);
            float in = Math.max(0, radius - width);
            mesh.quad(x + ca * in, y, z + sa * in, Colors.a(tint(a), 0), x + ca * radius, y, z + sa * radius, Colors.a(tint(a), alpha),
                      x + cb * radius, y, z + sb * radius, Colors.a(tint(b), alpha), x + cb * in, y, z + sb * in, Colors.a(tint(b), 0));
        }
    }
    protected int tint(float offset) { return rainbow.get() ? Colors.rainbow(offset, 1) : color.get(); }
}
