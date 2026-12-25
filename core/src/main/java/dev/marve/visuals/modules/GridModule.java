package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import java.util.*;

public class GridModule extends FxModule {
    public GridModule(Marve ctx) { super(ctx, "Grid", 0x8B5CF6); }

    @Override protected void draw(Frame f, float t) {
        PlayerView p = self(f);
        if (p == null) return;
        float y = (float) (Math.floor(p.y() + 0.01) - f.camY()) + 0.02f, cx = (float) (p.x() - f.camX()), cz = (float) (p.z() - f.camZ());
        int reach = 8;
        for (int i = -reach; i <= reach; i++) {
            float gx = (float) (Math.floor(p.x()) + i - f.camX()), gz = (float) (Math.floor(p.z()) + i - f.camZ());
            float al = (1 - Math.abs(i) / (reach + 1f)) * (0.55f + 0.25f * (float) Math.sin(t * 2 - Math.abs(i) * 0.6f));
            int mid = tint(i * 0.03f, al), end = tint(i * 0.03f, 0);
            float w = 0.025f * size.f();
            line(gx, y, cz - reach, gx, y, cz, w, end, mid); line(gx, y, cz, gx, y, cz + reach, w, mid, end);
            line(cx - reach, y, gz, cx, y, gz, w, end, mid); line(cx, y, gz, cx + reach, y, gz, w, mid, end);
        }
    }
}
