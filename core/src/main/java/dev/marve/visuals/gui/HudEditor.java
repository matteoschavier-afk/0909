package dev.marve.visuals.gui;

import dev.marve.visuals.api.Canvas;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;

/** HUD-Elemente mit der Maus verschieben; rastet an Rändern und Mittellinien ein. */
public final class HudEditor {
    private static final int SNAP = 5, EDGE = 4;
    private final Marve ctx;
    private HudModule drag;
    private int offX, offY, sw, sh;

    public HudEditor(Marve ctx) { this.ctx = ctx; }

    public void render(Canvas c, int mx, int my) {
        sw = c.width(); sh = c.height();
        c.fill(0, 0, sw, sh, Colors.a(0x000000, 0.45f));
        if (drag != null) {
            drag.moveTo(snap(mx - offX, drag.width(), sw), snap(my - offY, drag.height(), sh), sw, sh);
            c.fill(sw / 2, 0, sw / 2 + 1, sh, Colors.a(ctx.theme.accent(), 0.35f));
            c.fill(0, sh / 2, sw, sh / 2 + 1, Colors.a(ctx.theme.accent(), 0.35f));
        }
        // Die Elemente selbst zeichnet der normale HUD-Durchlauf; hier nur die Rahmen.
        for (Module m : ctx.modules.all)
            if (m instanceof HudModule h && h.isEnabled())
                Gfx.outline(c, h.px(sw) - 1, h.py(sh) - 1, h.width() + 2, h.height() + 2, Colors.a(ctx.theme.accent(), h == drag ? 1f : 0.6f));
        Gfx.centered(c, "Drag elements, press Esc to save", sw / 2, sh - 40, 0xFFE8E6F0);
    }

    private static int snap(int pos, int size, int screen) {
        if (Math.abs(pos - EDGE) <= SNAP) return EDGE;
        if (Math.abs(screen - EDGE - size - pos) <= SNAP) return screen - EDGE - size;
        if (Math.abs(pos + size / 2 - screen / 2) <= SNAP) return screen / 2 - size / 2;
        return Math.max(0, Math.min(screen - size, pos));
    }

    public void mouseDown(int mx, int my, int button) {
        if (button != 0) return;
        for (Module m : ctx.modules.all)
            if (m instanceof HudModule h && h.isEnabled()) {
                int x = h.px(sw), y = h.py(sh);
                if (mx >= x && mx < x + h.width() && my >= y && my < y + h.height()) { drag = h; offX = mx - x; offY = my - y; }
            }
    }
    public void mouseUp() { drag = null; }
    public void close() { drag = null; ctx.config.saveCurrent(); }
}
