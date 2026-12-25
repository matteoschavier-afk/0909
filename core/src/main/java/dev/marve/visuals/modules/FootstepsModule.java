package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import java.util.*;

public class FootstepsModule extends FxModule {
    private final ArrayDeque<double[]> steps = new ArrayDeque<>();
    private double lastY;
    private boolean left;
    public FootstepsModule(Marve ctx) { super(ctx, "Footsteps", 0xA78BFA); }

    @Override public void onTick(TickCtx t) {
        PlayerView p = t.self();
        if (p == null) { steps.clear(); return; }
        boolean level = Math.abs(p.y() - lastY) < 0.001; lastY = p.y();
        double[] prev = steps.peekLast();
        double dx = prev == null ? 1 : p.x() - prev[0], dz = prev == null ? 0 : p.z() - prev[1];
        if (!level || dx * dx + dz * dz < 0.5) return;
        double len = Math.max(1e-4, Math.hypot(dx, dz)), side = (left = !left) ? 0.16 : -0.16;
        steps.add(new double[]{p.x(), p.z(), p.y(), Clock.nanos() / 1e9, -dz / len * side, dx / len * side});
    }
    @Override public void onDisable() { steps.clear(); }
    @Override protected void draw(Frame f, float t) {
        double now = Clock.nanos() / 1e9;
        steps.removeIf(s -> now - s[3] > 4);
        for (double[] s : steps) {
            float x = (float) (s[0] + s[4] - f.camX()), y = (float) (s[2] - f.camY()) + 0.02f, z = (float) (s[1] + s[5] - f.camZ());
            float r = 0.14f * size.f(), al = (float) (1 - (now - s[3]) / 4);
            for (int j = 0; j < 8; j++) {
                double a = j * Math.PI / 4, b = a + Math.PI / 4;
                mesh.tri(x, y, z, tint(0, al), x + r * (float) Math.cos(a), y, z + r * (float) Math.sin(a), tint(0, 0),
                         x + r * (float) Math.cos(b), y, z + r * (float) Math.sin(b), tint(0, 0));
            }
        }
    }
}
