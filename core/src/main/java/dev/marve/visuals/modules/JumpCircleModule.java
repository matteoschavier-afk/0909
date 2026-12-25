package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import java.util.*;

public class JumpCircleModule extends RingModule {
    private final Setting.Num size = num("Size", 1.4, 0.5, 4, 0.1);
    private final Setting.Num time = num("Duration (s)", 0.8, 0.2, 3, 0.1);
    private record Circle(double x, double y, double z, long born) {}
    private final List<Circle> circles = new ArrayList<>();
    private PlayerView last;
    private boolean rising;

    public JumpCircleModule(Marve ctx) { super(ctx, "Jump Circles", "Leuchtender Kreis beim Absprung.", Category.VISUALS, "Effects", 0x8B5CF6); }

    @Override public void onTick(TickCtx t) {
        PlayerView p = t.self();
        if (p != null && last != null) {
            double dy = p.y() - last.y();
            if (!rising && dy > 0.3 && dy < 1) circles.add(new Circle(last.x(), last.y(), last.z(), Clock.nanos()));
            rising = dy > 0.01;
        }
        last = p;
    }
    @Override public void onDisable() { circles.clear(); last = null; }
    @Override public void onWorld(Scene3D s, Frame f) {
        circles.removeIf(c -> (Clock.nanos() - c.born) / 1e9f > time.f());
        for (Circle c : circles) {
            float k = (Clock.nanos() - c.born) / 1e9f / time.f(), r = size.f() * Anim.outCubic(k);
            ring((float) (c.x - f.camX()), (float) (c.y - f.camY()) + 0.03f, (float) (c.z - f.camZ()), r, r * 0.45f, 1f - k);
        }
        mesh.flush(s, true);
    }
}
