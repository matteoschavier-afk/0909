package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import java.util.*;

public class HaloModule extends RingModule {
    private final Setting.Num radius = num("Radius", 0.35, 0.2, 0.8, 0.01);
    private final Setting.Num lift = num("Height", 0.25, 0, 0.8, 0.01);

    public HaloModule(Marve ctx) { super(ctx, "Halo", "Schwebender Lichtring über dem Kopf (Third Person).", Category.VISUALS, "Cosmetics", 0xFDE68A); }

    @Override public void onWorld(Scene3D s, Frame f) {
        if (!f.thirdPerson()) return;
        for (PlayerView p : f.players()) {
            if (!p.self() || p.hidden()) continue;
            float y = (float) (p.y() - f.camY()) + p.height() + lift.f() + (float) Math.sin(Colors.time() * 2) * 0.04f;
            float x = (float) (p.x() - f.camX()), z = (float) (p.z() - f.camZ());
            ring(x, y, z, radius.f(), 0.08f, 1f);
            ring(x, y, z, radius.f() * 1.35f, radius.f() * 0.4f, 0.35f);
        }
        mesh.flush(s, true);
    }
}
