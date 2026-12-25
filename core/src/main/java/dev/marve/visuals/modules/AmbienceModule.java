package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import java.util.*;

import java.util.concurrent.ThreadLocalRandom;

public class AmbienceModule extends Module {
    private final Setting.Mode style = mode("Style", "Fireflies", "Fireflies", "Snow", "Stars");
    private final Setting.Color color = color("Color", 0xA78BFA);
    private final Setting.Num amount = num("Amount", 3, 1, 12, 1);
    private final Setting.Num size = num("Size", 1, 0.3, 3, 0.1);

    public AmbienceModule(Marve ctx) {
        super(ctx, "Ambience", "Schwebende Partikel rund um dich.", Category.WORLD, "Atmosphere");
        color.vis = () -> !style.is("Snow");
    }

    @Override public void onTick(TickCtx t) {
        PlayerView p = t.self();
        if (p == null) return;
        ThreadLocalRandom r = ThreadLocalRandom.current();
        boolean snow = style.is("Snow"), star = style.is("Stars");
        for (int i = 0; i < amount.i(); i++)
            ctx.fx.add(p.x() + r.nextDouble(-12, 12), p.y() + r.nextDouble(snow ? 3 : 0, 8), p.z() + r.nextDouble(-12, 12),
                r.nextDouble(-.015, .015), snow ? -0.06 : r.nextDouble(-.008, .015), r.nextDouble(-.015, .015),
                snow ? 0xFFFFFF : color.get(), (star ? 0.13f : 0.06f) * size.f(), 60, 0f, 1f, star);
    }
}
