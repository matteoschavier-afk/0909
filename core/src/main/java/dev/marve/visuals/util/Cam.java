package dev.marve.visuals.util;

/** Kameraachsen nach Minecraft-Konvention (yaw 0 = Süden/+Z, pitch positiv = nach unten). */
public final class Cam {
    private Cam() {}
    public static float[] right(float yaw) {
        double y = Math.toRadians(yaw);
        return new float[]{(float) -Math.cos(y), 0f, (float) -Math.sin(y)};
    }
    public static float[] up(float yaw, float pitch) {
        double y = Math.toRadians(yaw), p = Math.toRadians(pitch);
        return new float[]{(float) (-Math.sin(y) * Math.sin(p)), (float) Math.cos(p), (float) (Math.cos(y) * Math.sin(p))};
    }
}
