package dev.marve.visuals.api;

public interface Scene3D {
    /** Dreiecke: xyz hat 3 Werte pro Vertex (relativ zur Kamera), argb einen. Ohne Backface-Culling zeichnen. */
    void triangles(float[] xyz, int[] argb, int vertices, boolean additive);
    void text(TextCmd cmd);
}
