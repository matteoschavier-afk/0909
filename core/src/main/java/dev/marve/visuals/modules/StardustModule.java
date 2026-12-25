package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import java.util.*;

public class StardustModule extends FxModule {
    public StardustModule(Marve ctx) { super(ctx, "Stardust", 0xE9D5FF); }

    @Override protected void draw(Frame f, float t) {
        for (int i = 0; i < 180; i++) {
            float x = wrap(hash(i, 1) * 28, f.camX(), 28), y = wrap(hash(i, 2) * 16, f.camY(), 16), z = wrap(hash(i, 3) * 28, f.camZ(), 28);
            float tw = (float) Math.pow(0.5 + 0.5 * Math.sin(t * (1.5 + hash(i, 4) * 2) + i), 4);
            if (tw > 0.05f) glow(x, y, z, 0.07f * size.f() * (0.5f + tw), tint(i * 0.01f, tw));
        }
    }
}
