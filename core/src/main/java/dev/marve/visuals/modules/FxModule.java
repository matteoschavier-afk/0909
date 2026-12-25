package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import java.util.*;

/** Base class for glowing effects; all draw coordinates are camera-relative. */
abstract class FxModule extends Module {
    protected final Setting.Color color;
    protected final Setting.Bool rainbow;
    protected final Setting.Num size;
    protected final Mesh mesh = new Mesh();
    private float[] r, u;

    FxModule(Marve ctx, String name, int rgb) {
        super(ctx, name, name, Category.VISUALS, "Effects");
        color = color("Color", rgb);
        rainbow = bool("Rainbow", false);
        size = num("Size", 1, 0.3, 3, 0.1);
        color.vis = () -> !rainbow.get();
    }

    protected abstract void draw(Frame f, float time);
    @Override public void onWorld(Scene3D s, Frame f) {
        r = Cam.right(f.yaw()); u = Cam.up(f.yaw(), f.pitch());
        draw(f, Colors.time());
        mesh.flush(s, true);
    }
    protected int tint(float offset, float alpha) { return Colors.a(rainbow.get() ? Colors.rainbow(offset, 1) : color.get(), alpha); }
    protected static float hash(int i, int k) { double v = Math.sin(i * 127.1 + k * 311.7) * 43758.5453; return (float) (v - Math.floor(v)); }
    /** World-stable tiling: maps a world coordinate into [-range/2, range/2) around the camera. */
    protected static float wrap(double v, double cam, double range) { double d = v - cam; return (float) (d - range * Math.floor(d / range + 0.5)); }
    protected static PlayerView self(Frame f) { for (PlayerView p : f.players()) if (p.self()) return p; return null; }

    /** Soft dot facing the camera. */
    protected void glow(float x, float y, float z, float s, int argb) {
        int edge = argb & 0xFFFFFF;
        for (int j = 0; j < 8; j++) {
            float a = (float) (j * Math.PI / 4), b = (float) ((j + 1) * Math.PI / 4);
            float ax = (float) Math.cos(a) * s, ay = (float) Math.sin(a) * s, bx = (float) Math.cos(b) * s, by = (float) Math.sin(b) * s;
            mesh.tri(x, y, z, argb, x + r[0] * ax + u[0] * ay, y + r[1] * ax + u[1] * ay, z + r[2] * ax + u[2] * ay, edge,
                     x + r[0] * bx + u[0] * by, y + r[1] * bx + u[1] * by, z + r[2] * bx + u[2] * by, edge);
        }
    }
    protected void line(float ax, float ay, float az, float bx, float by, float bz, float width, int ca, int cb) {
        float dx = bx - ax, dy = by - ay, dz = bz - az;
        float sx = dy * az - dz * ay, sy = dz * ax - dx * az, sz = dx * ay - dy * ax;
        float len = (float) Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (len < 1e-5f) return;
        float k = width / len / 2; sx *= k; sy *= k; sz *= k;
        mesh.quad(ax + sx, ay + sy, az + sz, ca, ax - sx, ay - sy, az - sz, ca, bx - sx, by - sy, bz - sz, cb, bx + sx, by + sy, bz + sz, cb);
    }
}
