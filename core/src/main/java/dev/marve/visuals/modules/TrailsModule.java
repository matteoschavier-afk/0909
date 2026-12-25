package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class TrailsModule extends Module {
    private final Setting.Mode mode = mode("Mode", "Rainbow", "Rainbow", "RGB", "Neon", "Particle");
    private final Setting.Color color = color("Color", 0x8B5CF6);
    private final Setting.Bool rainbowParticles = bool("Rainbow Particles", true);
    private final Setting.Num length = num("Length", 40, 8, 120, 1);
    private final Setting.Num width = num("Width", 0.16, 0.04, 0.6, 0.01);
    private final Setting.Num speed = num("Speed", 1.0, 0.1, 5.0, 0.1);
    private final Setting.Num particleSize = num("Particle Size", 1.0, 0.3, 3.0, 0.1);
    private final Setting.Num yOffset = num("Y Offset", 0.1, 0.0, 2.0, 0.05);
    private final ArrayList<double[]> pts = new ArrayList<>();
    private final Mesh mesh = new Mesh();

    public TrailsModule(Marve ctx) {
        super(ctx, "Trails", "Leuchtende Spur hinter dem Spieler.", Category.VISUALS, "Cosmetics");
        color.vis = () -> mode.is("Neon") || (mode.is("Particle") && !rainbowParticles.get());
        rainbowParticles.vis = () -> mode.is("Particle");
        width.vis = () -> !mode.is("Particle");
        length.vis = () -> !mode.is("Particle");
        particleSize.vis = () -> mode.is("Particle");
    }
    @Override public void onDisable() { pts.clear(); }
    private static double d2(double[] a, double[] b) { double x = a[0] - b[0], y = a[1] - b[1], z = a[2] - b[2]; return x * x + y * y + z * z; }

    @Override public void onTick(TickCtx t) {
        PlayerView p = t.self();
        if (p == null) { pts.clear(); return; }
        double[] c = {p.x(), p.y() + yOffset.get(), p.z()};
        if (!pts.isEmpty() && d2(pts.get(0), c) > 64) pts.clear();
        boolean moved = pts.isEmpty() || d2(pts.get(0), c) > 1e-4;
        if (moved) pts.add(0, c); else if (!pts.isEmpty()) pts.remove(pts.size() - 1);
        while (pts.size() > length.i()) pts.remove(pts.size() - 1);
        if (mode.is("Particle") && moved) {
            ThreadLocalRandom r = ThreadLocalRandom.current();
            for (int i = 0; i < 2; i++)
                ctx.fx.add(c[0] + (r.nextDouble() - .5) * .3, c[1], c[2] + (r.nextDouble() - .5) * .3, (r.nextDouble() - .5) * .02, 0.01, (r.nextDouble() - .5) * .02,
                    rainbowParticles.get() ? Colors.rainbow(r.nextFloat() * 0.3f, speed.f()) : color.get(), 0.12f * particleSize.f(), 20, 0f, 0.95f, false);
        }
    }
    private int colorAt(int i) {
        return switch (mode.get()) {
            case "Rainbow" -> Colors.hsb(Colors.time() * speed.f() * 0.1f + i * 0.02f, 0.8f, 1f);
            case "RGB" -> Colors.hsb(Colors.time() * speed.f() * 0.1f, 0.8f, 1f);
            default -> color.get();
        };
    }
    @Override public void onWorld(Scene3D s, Frame f) {
        if (mode.is("Particle") || pts.size() < 2) return;
        PlayerView self = null;
        for (PlayerView p : f.players()) if (p.self()) self = p;
        if (self == null) return;
        List<double[]> path = new ArrayList<>(pts.size());
        path.add(new double[]{self.x(), self.y() + yOffset.get(), self.z()});
        for (int i = 1; i < pts.size(); i++) path.add(pts.get(i));
        if (mode.is("Neon")) { ribbon(s, f, path, width.f() * 2.6f, 0.22f, true); ribbon(s, f, path, width.f() * 0.7f, 0.95f, true); }
        else ribbon(s, f, path, width.f(), 0.9f, false);
    }
    private void ribbon(Scene3D s, Frame f, List<double[]> path, float w, float aMul, boolean additive) {
        int n = path.size();
        float[] lx = new float[n], ly = new float[n], lz = new float[n], rx = new float[n], ry = new float[n], rz = new float[n];
        int[] col = new int[n];
        double[] prev = {0, 1, 0};
        for (int i = 0; i < n; i++) {
            double[] p = path.get(i), a = path.get(Math.max(0, i - 1)), b = path.get(Math.min(n - 1, i + 1));
            double px = p[0] - f.camX(), py = p[1] - f.camY(), pz = p[2] - f.camZ();
            double tx = a[0] - b[0], ty = a[1] - b[1], tz = a[2] - b[2];
            double sx = ty * pz - tz * py, sy = tz * px - tx * pz, sz = tx * py - ty * px;
            double len = Math.sqrt(sx * sx + sy * sy + sz * sz);
            if (len < 1e-6) { sx = prev[0]; sy = prev[1]; sz = prev[2]; } else { sx /= len; sy /= len; sz /= len; }
            prev = new double[]{sx, sy, sz};
            float k = i / (float) (n - 1);
            double hw = w * 0.5 * (1.0 - 0.75 * k);
            lx[i] = (float) (px + sx * hw); ly[i] = (float) (py + sy * hw); lz[i] = (float) (pz + sz * hw);
            rx[i] = (float) (px - sx * hw); ry[i] = (float) (py - sy * hw); rz[i] = (float) (pz - sz * hw);
            col[i] = Colors.a(colorAt(i), aMul * (float) Math.pow(1f - k, 1.3));
        }
        for (int i = 0; i < n - 1; i++)
            mesh.quad(lx[i], ly[i], lz[i], col[i], rx[i], ry[i], rz[i], col[i], rx[i + 1], ry[i + 1], rz[i + 1], col[i + 1], lx[i + 1], ly[i + 1], lz[i + 1], col[i + 1]);
        mesh.flush(s, additive);
    }
}
