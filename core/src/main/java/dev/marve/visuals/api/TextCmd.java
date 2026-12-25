package dev.marve.visuals.api;

/** Ein Wort im Raum. x/y/z relativ zur Kamera; dx/dy/dz lokaler Versatz vor der Skalierung. */
public record TextCmd(String text, int font, float x, float y, float z, float yaw, float pitch, float scale,
                      float dx, float dy, float dz, float rotY, float wordScale, int argb, boolean shadow, boolean seeThrough) {}
