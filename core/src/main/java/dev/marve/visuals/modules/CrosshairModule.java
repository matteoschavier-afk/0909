package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import java.util.ArrayList;
import java.util.List;

public class CrosshairModule extends Module {
    private final Setting.Mode style = mode("Style", "Cross", "Cross", "Dot", "Ring", "Square");
    private final Setting.Color color = color("Color", 0xA78BFA);
    private final Setting.Bool rainbow = bool("Rainbow", false);
    private final Setting.Bool outline = bool("Outline", true);
    private final Setting.Num size = num("Size", 5, 1, 15, 1);
    private final Setting.Num gap = num("Gap", 2, 0, 10, 1);
    private final Setting.Num thickness = num("Thickness", 1, 1, 4, 1);

    public CrosshairModule(Marve ctx) {
        super(ctx, "Crosshair", "Eigenes Fadenkreuz (ersetzt das Vanilla-Fadenkreuz).", Category.HUD, "Crosshair");
        color.vis = () -> !rainbow.get();
        gap.vis = () -> style.is("Cross");
    }
    @Override public void onHud(Canvas c) {
        int cx = c.width() / 2, cy = c.height() / 2, s = size.i(), g = gap.i(), t = thickness.i(), h = t / 2;
        int col = 0xFF000000 | (rainbow.get() ? Colors.rainbow(0, 1) : color.get());
        List<int[]> r = new ArrayList<>();
        switch (style.get()) {
            case "Dot" -> r.add(new int[]{cx - t, cy - t, cx + t, cy + t});
            case "Ring" -> { for (int i = 0; i < 32; i++) { double a = i * Math.PI / 16; int px = cx + (int) Math.round(Math.cos(a) * s), py = cy + (int) Math.round(Math.sin(a) * s); r.add(new int[]{px - h, py - h, px - h + t, py - h + t}); } }
            case "Square" -> { r.add(new int[]{cx - s, cy - s, cx + s + 1, cy - s + t}); r.add(new int[]{cx - s, cy + s + 1 - t, cx + s + 1, cy + s + 1});
                               r.add(new int[]{cx - s, cy - s, cx - s + t, cy + s + 1}); r.add(new int[]{cx + s + 1 - t, cy - s, cx + s + 1, cy + s + 1}); }
            default -> { r.add(new int[]{cx - h, cy - g - s, cx - h + t, cy - g}); r.add(new int[]{cx - h, cy + g, cx - h + t, cy + g + s});
                         r.add(new int[]{cx - g - s, cy - h, cx - g, cy - h + t}); r.add(new int[]{cx + g, cy - h, cx + g + s, cy - h + t}); }
        }
        if (outline.get()) for (int[] q : r) c.fill(q[0] - 1, q[1] - 1, q[2] + 1, q[3] + 1, 0xFF000000);
        for (int[] q : r) c.fill(q[0], q[1], q[2], q[3], col);
    }
}
