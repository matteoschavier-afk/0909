package dev.marve.visuals.core;

public enum Category {
    VISUALS("Visuals"), WORLD("World"), HUD("HUD"), CLIENT("Client");
    public final String label;
    Category(String l) { label = l; }
}
