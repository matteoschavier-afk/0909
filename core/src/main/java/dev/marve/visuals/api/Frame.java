package dev.marve.visuals.api;

import java.util.List;

/** Kameradaten eines Frames; Positionen der Spieler sind bereits interpoliert. */
public record Frame(double camX, double camY, double camZ, float yaw, float pitch, float partial, boolean thirdPerson, List<PlayerView> players) {}
