package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import java.util.*;

public class BlockOverlayModule extends FxModule {
    private static final int[][] FACES = {{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};
    public BlockOverlayModule(Marve ctx) { super(ctx, "Block Overlay", 0x8B5CF6); }

    @Override protected void draw(Frame f, float t) {
        int[] b = ctx.platform.targetBlock();
        if (b == null) return;
        float[][] v = new float[8][];
        for (int i = 0; i < 8; i++) v[i] = new float[]{(float) (b[0] - f.camX()) + ((i & 1) == 0 ? -0.003f : 1.003f),
            (float) (b[1] - f.camY()) + ((i & 2) == 0 ? -0.003f : 1.003f), (float) (b[2] - f.camZ()) + ((i & 4) == 0 ? -0.003f : 1.003f)};
        float pulse = 0.12f + 0.08f * (float) Math.sin(t * 4);
        for (int[] q : FACES) {
            int c = tint(q[0] * 0.05f, pulse);
            mesh.quad(v[q[0]][0], v[q[0]][1], v[q[0]][2], c, v[q[1]][0], v[q[1]][1], v[q[1]][2], c, v[q[2]][0], v[q[2]][1], v[q[2]][2], c, v[q[3]][0], v[q[3]][1], v[q[3]][2], c);
        }
        for (int i = 0; i < 8; i++)
            for (int bit = 1; bit <= 4; bit <<= 1)
                if ((i & bit) == 0) { float[] a = v[i], e = v[i | bit]; line(a[0], a[1], a[2], e[0], e[1], e[2], 0.025f * size.f(), tint(i * 0.05f, 1), tint(i * 0.05f + 0.1f, 1)); }
    }
}
