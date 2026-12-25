package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import java.util.*;

public class ConstellationModule extends FxModule {
    public ConstellationModule(Marve ctx) { super(ctx, "Constellation", 0xC4B5FD); }

    @Override protected void draw(Frame f, float t) {
        float[][] p = new float[60][3];
        for (int i = 0; i < p.length; i++) {
            p[i][0] = wrap(hash(i, 1) * 64 + Math.sin(t * 0.2 + i), f.camX(), 64);
            p[i][1] = 14 + hash(i, 2) * 14;
            p[i][2] = wrap(hash(i, 3) * 64 + Math.cos(t * 0.2 + i), f.camZ(), 64);
            glow(p[i][0], p[i][1], p[i][2], 0.22f * size.f(), tint(i * 0.02f, 1));
        }
        for (int i = 0; i < p.length; i++)
            for (int j = i + 1; j < p.length; j++) {
                float dx = p[i][0] - p[j][0], dy = p[i][1] - p[j][1], dz = p[i][2] - p[j][2], d = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (d < 13) line(p[i][0], p[i][1], p[i][2], p[j][0], p[j][1], p[j][2], 0.05f, tint(i * 0.02f, 0.6f * (1 - d / 13)), tint(j * 0.02f, 0.6f * (1 - d / 13)));
            }
    }
}
