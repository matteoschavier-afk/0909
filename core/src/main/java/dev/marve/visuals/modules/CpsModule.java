package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import java.util.ArrayDeque;

public class CpsModule extends HudModule {
    private final Setting.Bool showRmb = bool("Show RMB", true);
    private final ArrayDeque<Long> l = new ArrayDeque<>(), r = new ArrayDeque<>();

    public CpsModule(Marve ctx) { super(ctx, "CPS Counter", "Klicks pro Sekunde (links | rechts).", 0.01, 0.065); defaultOn(); }
    public void press(int button) { long t = Clock.nanos() / 1_000_000L; if (button == 0) l.add(t); else if (button == 1) r.add(t); }
    private static int count(ArrayDeque<Long> q) {
        long n = Clock.nanos() / 1_000_000L;
        while (!q.isEmpty() && n - q.peekFirst() > 1000) q.pollFirst();
        return q.size();
    }
    public int left() { return count(l); }
    public int right() { return count(r); }
    private String text() { return showRmb.get() ? left() + " | " + right() + " CPS" : left() + " CPS"; }
    @Override public int width() { return ctx.platform.textWidth(text(), 0) + 12; }
    @Override public int height() { return 16; }
    @Override protected void draw(Canvas c, int x, int y) {
        panel(c, x, y, width(), height());
        Gfx.text(c, text(), x + 7, y + 4, Colors.a(0xE8E6F0, 1f));
    }
}
