package dev.marve.visuals.util;

public final class Anim {
    private Anim() {}
    public static float clamp01(float v) { return v < 0 ? 0 : v > 1 ? 1 : v; }
    public static float outCubic(float t) { float u = 1 - clamp01(t); return 1 - u * u * u; }
    public static float outBack(float t) { float u = clamp01(t) - 1; return 1 + 2.70158f * u * u * u + 1.70158f * u * u; }

    /** Framerate-unabhängige Annäherung an einen Zielwert. */
    public static final class Smooth {
        private float v;
        private long last;
        public float to(float target, float speed) {
            long now = Clock.nanos();
            float dt = last == 0 ? 0 : Math.min((now - last) / 1e9f, 0.1f);
            last = now;
            v += (target - v) * (1 - (float) Math.exp(-speed * dt));
            if (Math.abs(target - v) < 0.001f) v = target;
            return v;
        }
        public float get() { return v; }
        public void snap(float x) { v = x; last = Clock.nanos(); }
    }
}
