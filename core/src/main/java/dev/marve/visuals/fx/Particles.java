package dev.marve.visuals.fx;

import dev.marve.visuals.api.*;
import dev.marve.visuals.util.*;
import java.util.ArrayList;

public final class Particles {
    private static final int MAX = 1200;
    private static final float[] COS = new float[9], SIN = new float[9];
    static { for (int j = 0; j <= 8; j++) { COS[j] = (float) Math.cos(j * Math.PI / 4); SIN[j] = (float) Math.sin(j * Math.PI / 4); } }
    private static final class P { double x, y, z, px, py, pz, vx, vy, vz; float size, grav, drag; int life, age, rgb; boolean star; }
    private final ArrayList<P> list = new ArrayList<>();
    private final Mesh mesh = new Mesh();

    public int count() { return list.size(); }
    public void clear() { list.clear(); }
    public void add(double x, double y, double z, double vx, double vy, double vz, int rgb, float size, int life, float grav, float drag, boolean star) {
        if (list.size() >= MAX) return;
        P p = new P();
        p.x = p.px = x; p.y = p.py = y; p.z = p.pz = z; p.vx = vx; p.vy = vy; p.vz = vz;
        p.rgb = rgb; p.size = size; p.life = Math.max(1, life); p.grav = grav; p.drag = drag; p.star = star;
        list.add(p);
    }
    public void tick() {
        for (int i = list.size() - 1; i >= 0; i--) {
            P p = list.get(i);
            if (++p.age > p.life) { list.set(i, list.get(list.size() - 1)); list.remove(list.size() - 1); continue; }
            p.px = p.x; p.py = p.y; p.pz = p.z;
            p.vy -= p.grav; p.vx *= p.drag; p.vy *= p.drag; p.vz *= p.drag;
            p.x += p.vx; p.y += p.vy; p.z += p.vz;
        }
    }
    public void render(Scene3D s, Frame f) {
        if (list.isEmpty()) return;
        float[] r = Cam.right(f.yaw()), u = Cam.up(f.yaw(), f.pitch());
        for (P p : list) {
            float k = 1f - p.age / (float) p.life, al = (float) Math.pow(k, 0.6);
            float x = (float) (p.px + (p.x - p.px) * f.partial() - f.camX());
            float y = (float) (p.py + (p.y - p.py) * f.partial() - f.camY());
            float z = (float) (p.pz + (p.z - p.pz) * f.partial() - f.camZ());
            float sz = p.size * (0.4f + 0.6f * k);
            int core = Colors.a(Colors.lerp(p.rgb, 0xFFFFFF, 0.45f), al);
            int edge = Colors.a(p.rgb, p.star ? al * 0.9f : 0f);
            for (int j = 0; j < 8; j++) {
                float r0 = p.star ? ((j & 1) == 0 ? 1f : 0.32f) : 1f, r1 = p.star ? (((j + 1) & 1) == 0 ? 1f : 0.32f) : 1f;
                mesh.tri(x, y, z, core,
                    x + (r[0] * COS[j] + u[0] * SIN[j]) * sz * r0, y + (r[1] * COS[j] + u[1] * SIN[j]) * sz * r0, z + (r[2] * COS[j] + u[2] * SIN[j]) * sz * r0, edge,
                    x + (r[0] * COS[j + 1] + u[0] * SIN[j + 1]) * sz * r1, y + (r[1] * COS[j + 1] + u[1] * SIN[j + 1]) * sz * r1, z + (r[2] * COS[j + 1] + u[2] * SIN[j + 1]) * sz * r1, edge);
            }
        }
        mesh.flush(s, true);
    }
}
