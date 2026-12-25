package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import java.util.*;

public class KillEffectsModule extends FxModule {
    private final List<double[]> kills = new ArrayList<>();
    public KillEffectsModule(Marve ctx) { super(ctx, "Kill Effects", 0xF472B6); }

    public void burst(double x, double y, double z) { kills.add(new double[]{x, y, z, Clock.nanos() / 1e9}); }
    @Override public void onDisable() { kills.clear(); }
    @Override protected void draw(Frame f, float t) {
        double now = Clock.nanos() / 1e9;
        kills.removeIf(k -> now - k[3] > 1.4);
        for (double[] k : kills) {
            float age = (float) ((now - k[3]) / 1.4), al = 1 - age, out = Anim.outCubic(age) * 3 * size.f();
            float x = (float) (k[0] - f.camX()), y = (float) (k[1] - f.camY()), z = (float) (k[2] - f.camZ());
            line(x, y, z, x, y + 14 * Anim.outCubic(age), z, 0.5f * al, tint(0, al), tint(0.2f, 0));
            for (int i = 0; i < 40; i++) {
                float a = hash(i, 1) * 6.283f, v = hash(i, 2) * 2 - 0.6f, len = (float) Math.sqrt(1 + v * v);
                float dx = (float) Math.cos(a) / len, dy = v / len, dz = (float) Math.sin(a) / len, tail = out * 0.7f;
                line(x + dx * tail, y + 1 + dy * tail, z + dz * tail, x + dx * out, y + 1 + dy * out, z + dz * out, 0.05f, tint(i * 0.02f, 0), tint(i * 0.02f, al));
                glow(x + dx * out, y + 1 + dy * out, z + dz * out, 0.12f * al, tint(i * 0.02f, al));
            }
        }
    }
}
