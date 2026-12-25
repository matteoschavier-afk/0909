package dev.marve.visuals.util;

/** Farben als 0xRRGGBB; nur a(..) liefert ARGB. */
public final class Colors {
    private Colors() {}
    private static final long START = Clock.nanos();

    public static float time() { return (Clock.nanos() - START) / 1e9f; }
    public static int a(int rgb, float alpha) { return (Math.round(Anim.clamp01(alpha) * 255) << 24) | (rgb & 0xFFFFFF); }
    public static int lerp(int x, int y, float t) {
        t = Anim.clamp01(t);
        int out = 0;
        for (int s = 0; s <= 16; s += 8) {
            int a = x >> s & 255, b = y >> s & 255;
            out |= Math.round(a + (b - a) * t) << s;
        }
        return out;
    }
    public static int scale(int rgb, float f) {
        int out = 0;
        for (int s = 0; s <= 16; s += 8) out |= Math.max(0, Math.min(255, Math.round((rgb >> s & 255) * f))) << s;
        return out;
    }
    public static int hsb(float h, float s, float v) { return java.awt.Color.HSBtoRGB(h, Anim.clamp01(s), Anim.clamp01(v)) & 0xFFFFFF; }
    public static float[] toHsb(int rgb) { return java.awt.Color.RGBtoHSB(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, null); }
    public static int rainbow(float offset, float speed) { return hsb(time() * speed * 0.1f + offset, 0.8f, 1f); }
    /** Weicher Kreislauf durch die Farben; phase 1.0 = eine Runde. */
    public static int palette(float phase, int... c) {
        float p = (phase - (float) Math.floor(phase)) * c.length;
        int i = (int) p % c.length;
        return lerp(c[i], c[(i + 1) % c.length], p - (int) p);
    }
}
