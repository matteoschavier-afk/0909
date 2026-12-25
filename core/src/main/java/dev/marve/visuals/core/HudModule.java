package dev.marve.visuals.core;

import dev.marve.visuals.api.Canvas;
import dev.marve.visuals.util.Colors;
import dev.marve.visuals.util.Gfx;

public abstract class HudModule extends Module {
    public final Setting.Num posX, posY;
    public final Setting.Bool background;

    protected HudModule(Marve ctx, String name, String desc, double x, double y) {
        super(ctx, name, desc, Category.HUD, "Overlay");
        posX = add(new Setting.Num("X", x, 0, 1, 0)); posX.hidden = true;
        posY = add(new Setting.Num("Y", y, 0, 1, 0)); posY.hidden = true;
        background = bool("Background", true);
    }
    public abstract int width();
    public abstract int height();
    protected abstract void draw(Canvas c, int x, int y);

    public int px(int sw) { return Math.round((float) (posX.get() * Math.max(0, sw - width()))); }
    public int py(int sh) { return Math.round((float) (posY.get() * Math.max(0, sh - height()))); }
    public void moveTo(int x, int y, int sw, int sh) {
        posX.setRaw(x / (double) Math.max(1, sw - width()));
        posY.setRaw(y / (double) Math.max(1, sh - height()));
    }
    @Override public void onHud(Canvas c) { draw(c, px(c.width()), py(c.height())); }

    protected void panel(Canvas c, int x, int y, int w, int h) {
        if (!background.get()) return;
        Gfx.roundRect(c, x, y, w, h, ctx.theme.radius(), Colors.a(0x0B0B10, ctx.theme.panelAlpha()));
        c.fill(x, y + 2, x + 2, y + h - 2, Colors.a(ctx.theme.accent(), 1f));
    }
}
