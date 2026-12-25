package dev.marve.visuals.api;

/** 2D-Zeichenfläche in GUI-Pixeln. */
public interface Canvas {
    int width(); int height();
    int textWidth(String s);
    void text(String s, int x, int y, int argb);
    void fill(int x1, int y1, int x2, int y2, int argb);
    default void bold(String s, int x, int y, int argb) { text(s, x, y, argb); }
    default void small(String s, int x, int y, int argb) { text(s, x, y, argb); }
    default int smallWidth(String s) { return textWidth(s); }
    default void clip(int x1, int y1, int x2, int y2) {}
    default void unclip() {}
}
