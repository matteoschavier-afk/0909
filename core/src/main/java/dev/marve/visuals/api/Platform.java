package dev.marve.visuals.api;

import java.nio.file.Path;

public interface Platform {
    void log(String msg);
    void chat(String msg);
    Path configDir();
    void openUrl(String url);
    int textWidth(String s, int fontId);
    int fps();
    Input input();
    /** Block im Fadenkreuz {x,y,z} oder null. */
    default int[] targetBlock() { return null; }
}
