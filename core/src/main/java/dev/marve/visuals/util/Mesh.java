package dev.marve.visuals.util;

import dev.marve.visuals.api.Scene3D;
import java.util.Arrays;

/** Wiederverwendbarer Dreieckspuffer (keine Allokationen pro Frame im Normalfall). */
public final class Mesh {
    private float[] xyz = new float[3 * 768];
    private int[] col = new int[768];
    private int n;

    private void v(float x, float y, float z, int c) {
        if (n == col.length) { col = Arrays.copyOf(col, n * 2); xyz = Arrays.copyOf(xyz, n * 6); }
        xyz[n * 3] = x; xyz[n * 3 + 1] = y; xyz[n * 3 + 2] = z; col[n++] = c;
    }
    public void tri(float ax, float ay, float az, int ac, float bx, float by, float bz, int bc, float cx, float cy, float cz, int cc) {
        v(ax, ay, az, ac); v(bx, by, bz, bc); v(cx, cy, cz, cc);
    }
    public void quad(float ax, float ay, float az, int ac, float bx, float by, float bz, int bc,
                     float cx, float cy, float cz, int cc, float dx, float dy, float dz, int dc) {
        tri(ax, ay, az, ac, bx, by, bz, bc, cx, cy, cz, cc);
        tri(ax, ay, az, ac, cx, cy, cz, cc, dx, dy, dz, dc);
    }
    public void flush(Scene3D s, boolean additive) {
        if (n > 0) s.triangles(xyz, col, n, additive);
        n = 0;
    }
}
