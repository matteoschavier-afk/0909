package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import java.util.*;

public class AuroraModule extends FxModule {
    public AuroraModule(Marve ctx) { super(ctx, "Aurora", 0x34D399); }

    @Override protected void draw(Frame f, float t) {
        for (int band = 0; band < 3; band++) {
            float px = 0, pz = 0, py = 0, ph = 0;
            for (int i = 0; i <= 48; i++) {
                double a = i / 48.0 * Math.PI * 1.4 + band * 2.1;
                double rad = 55 + band * 8 + Math.sin(a * 5 + t * 0.4) * 5;
                float x = (float) (Math.cos(a) * rad), z = (float) (Math.sin(a) * rad);
                float y = 24 + band * 5 + (float) Math.sin(a * 3 + t * 0.6 + band) * 4, h = (12 + 6 * (float) Math.sin(a * 9 - t)) * size.f();
                if (i > 0) {
                    float fade = 0.4f * (float) Math.sin(Math.PI * i / 48.0);
                    mesh.quad(px, py, pz, tint(band * 0.2f + i * 0.01f, fade), x, y, z, tint(band * 0.2f + i * 0.01f, fade),
                              x, y + h, z, tint(band * 0.2f + 0.3f, 0), px, py + ph, pz, tint(band * 0.2f + 0.3f, 0));
                }
                px = x; py = y; pz = z; ph = h;
            }
        }
    }
}
