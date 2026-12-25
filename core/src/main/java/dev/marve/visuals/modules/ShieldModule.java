package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import java.util.*;

public class ShieldModule extends FxModule {
    public ShieldModule(Marve ctx) { super(ctx, "Shield", 0x38BDF8); }

    @Override protected void draw(Frame f, float t) {
        PlayerView p = self(f);
        if (p == null || !f.thirdPerson()) return;
        float x = (float) (p.x() - f.camX()), y = (float) (p.y() - f.camY()) + p.height() / 2, z = (float) (p.z() - f.camZ());
        float rad = 1.15f * size.f();
        for (int ring = 1; ring < 8; ring++) {
            double lat = ring * Math.PI / 8 - Math.PI / 2;
            float ry = (float) Math.sin(lat) * rad, rr = (float) Math.cos(lat) * rad;
            float pulse = 0.2f + 0.5f * (float) Math.pow(0.5 + 0.5 * Math.sin(t * 3 - ring * 0.8), 3);
            for (int i = 0; i < 24; i++) {
                double a = i * Math.PI / 12 + t * 0.5, b = a + Math.PI / 12;
                line(x + rr * (float) Math.cos(a), y + ry, z + rr * (float) Math.sin(a), x + rr * (float) Math.cos(b), y + ry, z + rr * (float) Math.sin(b),
                     0.025f, tint(ring * 0.1f, pulse), tint(ring * 0.1f, pulse));
            }
        }
    }
}
