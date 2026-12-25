package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;

public class ChinaHatModule extends Module {
    private final Setting.Mode design = mode("Design", "Cone", "Cone", "Dome", "Layered");
    private final Setting.Mode colorMode = mode("Color Mode", "Gradient", "Static", "Rainbow", "Gradient");
    private final Setting.Color colorA = color("Color A", 0x8B5CF6);
    private final Setting.Color colorB = color("Color B", 0xEC4899);
    private final Setting.Num radius = num("Radius", 0.65, 0.3, 1.2, 0.01);
    private final Setting.Num height = num("Height", 0.38, 0.1, 0.9, 0.01);
    private final Setting.Num yOffset = num("Y Offset", 0.0, -0.3, 0.4, 0.01);
    private final Setting.Num opacity = num("Opacity", 0.6, 0.1, 1.0, 0.05);
    private final Setting.Num speed = num("Speed", 1.0, 0.1, 5.0, 0.1);
    private final Setting.Num segments = num("Segments", 40, 12, 96, 4);
    private final Setting.Bool outline = bool("Outline", true);
    private final Setting.Bool others = bool("Other Players", false);
    private final Setting.Bool firstPerson = bool("First Person", false);
    private final Mesh mesh = new Mesh();

    public ChinaHatModule(Marve ctx) {
        super(ctx, "China Hat", "Animierter Hut über dem Kopf.", Category.VISUALS, "Cosmetics");
        colorA.vis = () -> !colorMode.is("Rainbow");
        colorB.vis = () -> colorMode.is("Gradient");
    }
    private float[][] profile() {
        switch (design.get()) {
            case "Dome": {
                float[][] p = new float[7][];
                for (int i = 0; i < 7; i++) {
                    double a0 = i / 7.0 * Math.PI / 2, a1 = (i + 1) / 7.0 * Math.PI / 2;
                    p[i] = new float[]{(float) Math.cos(a0), (float) Math.sin(a0), (float) Math.cos(a1), (float) Math.sin(a1)};
                }
                return p;
            }
            case "Layered": return new float[][]{{1f, 0f, 0.55f, 0.35f}, {0.8f, 0.35f, 0.35f, 0.7f}, {0.6f, 0.7f, 0f, 1f}};
            default: return new float[][]{{1f, 0f, 0f, 1f}};
        }
    }
    private int colorAt(float a, float h) {
        float t = Colors.time() * speed.f() * 0.1f;
        return switch (colorMode.get()) {
            case "Static" -> colorA.get();
            case "Rainbow" -> Colors.hsb(a + t + h * 0.15f, 0.8f, 1f);
            default -> Colors.lerp(colorA.get(), colorB.get(), 0.5f + 0.5f * (float) Math.sin((a + t) * Math.PI * 2 + h));
        };
    }
    @Override public void onWorld(Scene3D s, Frame f) {
        int seg = segments.i();
        float[] cs = new float[seg + 1], sn = new float[seg + 1];
        for (int j = 0; j <= seg; j++) { double a = j / (double) seg * Math.PI * 2; cs[j] = (float) Math.cos(a); sn[j] = (float) Math.sin(a); }
        float[][] prof = profile();
        float r = radius.f(), hh = height.f(), al = opacity.f();
        for (PlayerView p : f.players()) {
            if (p.hidden()) continue;
            if (p.self() ? (!f.thirdPerson() && !firstPerson.get()) : !others.get()) continue;
            float bx = (float) (p.x() - f.camX()), by = (float) (p.y() - f.camY()) + p.height() + yOffset.f(), bz = (float) (p.z() - f.camZ());
            for (float[] sg : prof) {
                for (int j = 0; j < seg; j++) {
                    float a0 = j / (float) seg, a1 = (j + 1) / (float) seg;
                    mesh.quad(
                        bx + r * sg[0] * cs[j], by + hh * sg[1], bz + r * sg[0] * sn[j], Colors.a(colorAt(a0, sg[1]), al * (1f - 0.35f * sg[1])),
                        bx + r * sg[2] * cs[j], by + hh * sg[3], bz + r * sg[2] * sn[j], Colors.a(colorAt(a0, sg[3]), al * (1f - 0.35f * sg[3])),
                        bx + r * sg[2] * cs[j + 1], by + hh * sg[3], bz + r * sg[2] * sn[j + 1], Colors.a(colorAt(a1, sg[3]), al * (1f - 0.35f * sg[3])),
                        bx + r * sg[0] * cs[j + 1], by + hh * sg[1], bz + r * sg[0] * sn[j + 1], Colors.a(colorAt(a1, sg[1]), al * (1f - 0.35f * sg[1])));
                }
            }
            if (outline.get()) {
                for (int j = 0; j < seg; j++) {
                    float a0 = j / (float) seg, a1 = (j + 1) / (float) seg;
                    int c0 = Colors.a(colorAt(a0, 0), 0.95f), c1 = Colors.a(colorAt(a1, 0), 0.95f);
                    mesh.quad(bx + r * cs[j], by - 0.012f, bz + r * sn[j], c0, bx + r * cs[j], by + 0.012f, bz + r * sn[j], c0,
                              bx + r * cs[j + 1], by + 0.012f, bz + r * sn[j + 1], c1, bx + r * cs[j + 1], by - 0.012f, bz + r * sn[j + 1], c1);
                    mesh.quad(bx + r * cs[j], by, bz + r * sn[j], c0, bx + r * 1.05f * cs[j], by, bz + r * 1.05f * sn[j], c0,
                              bx + r * 1.05f * cs[j + 1], by, bz + r * 1.05f * sn[j + 1], c1, bx + r * cs[j + 1], by, bz + r * sn[j + 1], c1);
                }
            }
        }
        mesh.flush(s, false);
    }
}
