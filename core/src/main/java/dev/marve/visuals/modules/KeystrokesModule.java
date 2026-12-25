package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;

public class KeystrokesModule extends HudModule {
    private final Setting.Bool mouse = bool("Mouse Buttons", true);
    private final Setting.Bool space = bool("Spacebar", true);
    private final Anim.Smooth[] a = new Anim.Smooth[7];

    public KeystrokesModule(Marve ctx) {
        super(ctx, "Keystrokes", "Zeigt WASD, Maus und Leertaste an.", 0.01, 0.12);
        defaultOn();
        for (int i = 0; i < a.length; i++) a[i] = new Anim.Smooth();
    }
    @Override public int width() { return 70; }
    @Override public int height() { return 48 + (mouse.get() ? 26 : 0) + (space.get() ? 16 : 0); }
    @Override protected void draw(Canvas c, int x, int y) {
        Input in = ctx.platform.input();
        CpsModule cps = ctx.modules.get(CpsModule.class);
        key(c, 0, in.forward(), "W", x + 24, y, 22, 22, null);
        key(c, 1, in.left(), "A", x, y + 24, 22, 22, null);
        key(c, 2, in.back(), "S", x + 24, y + 24, 22, 22, null);
        key(c, 3, in.right(), "D", x + 48, y + 24, 22, 22, null);
        int cy = y + 48;
        if (mouse.get()) {
            key(c, 4, in.attack(), "LMB", x, cy, 34, 24, cps.left() + " CPS");
            key(c, 5, in.use(), "RMB", x + 36, cy, 34, 24, cps.right() + " CPS");
            cy += 26;
        }
        if (space.get()) key(c, 6, in.jump(), "SPACE", x, cy, 70, 14, null);
    }
    private void key(Canvas c, int i, boolean down, String label, int x, int y, int w, int h, String sub) {
        float t = a[i].to(down ? 1f : 0f, 22f);
        int bg = Colors.lerp(0x0B0B10, ctx.theme.accent(), t);
        if (background.get()) Gfx.roundRect(c, x, y, w, h, Math.min(ctx.theme.radius(), 4), Colors.a(bg, 0.55f + 0.35f * t));
        int tc = 0xFF000000 | Colors.lerp(0xC9C5DA, 0xFFFFFF, t);
        if (sub == null) Gfx.text(c, label, x + (w - c.textWidth(label)) / 2, y + (h - 8) / 2, tc);
        else {
            Gfx.text(c, label, x + (w - c.textWidth(label)) / 2, y + 4, tc);
            Gfx.text(c, sub, x + (w - c.textWidth(sub)) / 2, y + 13, Colors.a(0xB8B4CC, 0.9f));
        }
    }
}
