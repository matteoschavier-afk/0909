package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;

public class FpsModule extends HudModule {
    public FpsModule(Marve ctx) { super(ctx, "FPS Counter", "Zeigt die aktuelle Framerate.", 0.01, 0.02); defaultOn(); }
    private String num() { return String.valueOf(ctx.platform.fps()); }
    @Override public int width() { return ctx.platform.textWidth(num() + " FPS", 0) + 12; }
    @Override public int height() { return 16; }
    @Override protected void draw(Canvas c, int x, int y) {
        panel(c, x, y, width(), height());
        String n = num();
        Gfx.text(c, n, x + 7, y + 4, Colors.a(ctx.theme.accent(), 1f));
        Gfx.text(c, " FPS", x + 7 + c.textWidth(n), y + 4, Colors.a(0xC9C5DA, 1f));
    }
}
