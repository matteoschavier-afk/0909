package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class HitEffectsModule extends Module {
    private final Setting.Mode preset = mode("Preset", "Burst", "Burst", "Ring", "Spiral", "Sparks", "Stars");
    private final Setting.Color color = color("Color", 0x8B5CF6);
    private final Setting.Bool rainbow = bool("Rainbow", false);
    private final Setting.Num size = num("Size", 1.0, 0.3, 3.0, 0.1);
    private final Setting.Num intensity = num("Intensity", 1.0, 0.3, 3.0, 0.1);
    private final Setting.Num height = num("Hit Height", 0.55, 0.0, 1.0, 0.05);

    public HitEffectsModule(Marve ctx) {
        super(ctx, "Hit Effects", "Partikel-Effekte beim Treffen eines Gegners.", Category.VISUALS, "Effects");
        defaultOn();
        color.vis = () -> !rainbow.get();
    }
    private int col(ThreadLocalRandom r) { return rainbow.get() ? Colors.hsb(r.nextFloat(), 0.8f, 1f) : color.get(); }

    public void hit(double x, double y, double z, float h) {
        double cy = y + h * height.get();
        ThreadLocalRandom r = ThreadLocalRandom.current();
        float sz = 0.16f * size.f(), it = intensity.f();
        switch (preset.get()) {
            case "Ring" -> {
                int n = (int) (40 * it);
                for (int i = 0; i < n; i++) {
                    double a = i / (double) n * Math.PI * 2;
                    ctx.fx.add(x, cy, z, Math.cos(a) * 0.28, 0, Math.sin(a) * 0.28, col(r), sz, 14, 0f, 0.86f, false);
                }
            }
            case "Spiral" -> {
                int n = (int) (36 * it);
                for (int i = 0; i < n; i++) {
                    double a = i * 0.55, k = i / (double) n;
                    ctx.fx.add(x + Math.cos(a) * 0.25, cy - 0.5 + k * 1.4, z + Math.sin(a) * 0.25, -Math.sin(a) * 0.12, 0.01, Math.cos(a) * 0.12, col(r), sz, 22, 0f, 0.93f, false);
                }
            }
            case "Sparks" -> {
                int n = (int) (16 * it);
                for (int i = 0; i < n; i++) {
                    double[] d = dir(r); double sp = 0.25 + r.nextDouble() * 0.35;
                    ctx.fx.add(x, cy, z, d[0] * sp, d[1] * sp + 0.08, d[2] * sp, col(r), sz * 0.45f, 10 + r.nextInt(9), 0.035f, 0.92f, false);
                }
            }
            case "Stars" -> {
                int n = (int) (8 * it);
                for (int i = 0; i < n; i++) {
                    double[] d = dir(r); double sp = 0.05 + r.nextDouble() * 0.11;
                    ctx.fx.add(x, cy, z, d[0] * sp, d[1] * sp + 0.04, d[2] * sp, col(r), sz * 1.4f, 22 + r.nextInt(13), -0.002f, 0.95f, true);
                }
            }
            default -> {
                int n = (int) (28 * it);
                for (int i = 0; i < n; i++) {
                    double[] d = dir(r); double sp = 0.12 + r.nextDouble() * 0.22;
                    ctx.fx.add(x, cy, z, d[0] * sp, d[1] * sp, d[2] * sp, col(r), sz * (0.6f + r.nextFloat() * 0.6f), 14 + r.nextInt(11), 0.01f, 0.9f, false);
                }
            }
        }
    }
    private static double[] dir(ThreadLocalRandom r) {
        double u = r.nextDouble() * 2 - 1, th = r.nextDouble() * Math.PI * 2, s = Math.sqrt(1 - u * u);
        return new double[]{s * Math.cos(th), u, s * Math.sin(th)};
    }
}
