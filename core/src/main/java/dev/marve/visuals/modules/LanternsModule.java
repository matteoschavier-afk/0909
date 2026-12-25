package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import java.util.*;

public class LanternsModule extends FxModule {
    public LanternsModule(Marve ctx) { super(ctx, "Lanterns", 0xFB923C); }

    @Override protected void draw(Frame f, float t) {
        for (int i = 0; i < 28; i++) {
            float x = wrap(hash(i, 1) * 80 + Math.sin(t * 0.3 + i), f.camX(), 80);
            float z = wrap(hash(i, 3) * 80, f.camZ(), 80);
            float rise = (hash(i, 2) + t * 0.012f) % 1f, y = 4 + rise * 34, s = size.f();
            float fade = (float) Math.sin(Math.PI * rise), flicker = 0.85f + 0.15f * (float) Math.sin(t * 9 + i);
            glow(x, y, z, 1.6f * s, tint(i * 0.03f, 0.3f * fade * flicker));
            glow(x, y, z, 0.45f * s, Colors.a(0xFFE9B0, fade * flicker));
        }
    }
}
