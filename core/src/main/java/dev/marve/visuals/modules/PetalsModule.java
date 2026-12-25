package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import java.util.*;

public class PetalsModule extends FxModule {
    public PetalsModule(Marve ctx) { super(ctx, "Petals", 0xF9A8D4); }

    @Override protected void draw(Frame f, float t) {
        for (int i = 0; i < 90; i++) {
            float x = wrap(hash(i, 1) * 24 + Math.sin(t * 0.8 + i) * 0.8, f.camX(), 24);
            float y = wrap(hash(i, 2) * 14 - t * (0.5 + hash(i, 4) * 0.5), f.camY(), 14);
            float z = wrap(hash(i, 3) * 24 + t * 0.3, f.camZ(), 24);
            float s = 0.09f * size.f(), a = t * 2 + i, c = (float) Math.cos(a) * s, d = (float) Math.sin(a) * s;
            int col = tint(i * 0.01f, 0.85f);
            mesh.quad(x - c, y, z - d, col, x - d * 0.6f, y + s * 0.5f, z + c * 0.6f, col, x + c, y, z + d, col, x + d * 0.6f, y - s * 0.5f, z - c * 0.6f, col);
        }
    }
}
