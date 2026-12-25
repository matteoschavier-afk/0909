package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import java.util.*;

public class EnergyModule extends FxModule {
    public EnergyModule(Marve ctx) { super(ctx, "Energy", 0x22D3EE); }

    @Override protected void draw(Frame f, float t) {
        PlayerView p = self(f);
        if (p == null || !f.thirdPerson()) return;
        for (int i = 0; i < 18; i++) {
            float k = (hash(i, 1) + t * (0.5f + hash(i, 2) * 0.5f)) % 1f, a = hash(i, 3) * 6.283f, rad = 0.45f + hash(i, 4) * 0.4f;
            float x = (float) (p.x() - f.camX()) + (float) Math.cos(a) * rad, z = (float) (p.z() - f.camZ()) + (float) Math.sin(a) * rad;
            float y = (float) (p.y() - f.camY()) + k * 2.4f;
            line(x, y, z, x, y + 0.5f * size.f(), z, 0.04f, tint(i * 0.05f, 0), tint(i * 0.05f, (float) Math.sin(Math.PI * k)));
        }
    }
}
