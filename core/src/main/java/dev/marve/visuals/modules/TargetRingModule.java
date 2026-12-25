package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import java.util.*;

public class TargetRingModule extends RingModule {
    private final Setting.Num radius = num("Radius", 0.7, 0.3, 1.5, 0.05);
    private final Setting.Num hold = num("Duration (s)", 3, 1, 10, 0.5);
    private double x, y, z;
    private float h;
    private long hitAt;
    private boolean has;

    public TargetRingModule(Marve ctx) { super(ctx, "Target Ring", "Auf- und abfahrender Ring am zuletzt getroffenen Ziel.", Category.VISUALS, "Effects", 0xEC4899); }

    public void hit(double nx, double ny, double nz, float height) { x = nx; y = ny; z = nz; h = height; hitAt = Clock.nanos(); has = true; }
    @Override public void onDisable() { has = false; }

    @Override public void onWorld(Scene3D s, Frame f) {
        if (!has || (Clock.nanos() - hitAt) / 1e9f > hold.f()) return;
        for (PlayerView p : f.players()) {   // Spielern folgen; bei Mobs bleibt der Ring am Trefferpunkt
            double dx = p.x() - x, dy = p.y() - y, dz = p.z() - z;
            if (!p.self() && dx * dx + dy * dy + dz * dz < 2.25) { x = p.x(); y = p.y(); z = p.z(); break; }
        }
        float wave = 0.5f + 0.5f * (float) Math.sin(Colors.time() * 4);
        float rx = (float) (x - f.camX()), ry = (float) (y - f.camY()) + h * wave, rz = (float) (z - f.camZ());
        for (int i = 0; i < 4; i++) ring(rx, ry - i * 0.05f * (float) Math.cos(Colors.time() * 4), rz, radius.f(), 0.12f, 0.9f - i * 0.22f);
        mesh.flush(s, true);
    }
}
