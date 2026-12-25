package dev.marve.visuals.core;

import dev.marve.visuals.api.*;
import dev.marve.visuals.modules.*;
import java.util.*;

public final class ModuleManager {
    public final List<Module> all = new ArrayList<>();
    private final Map<Class<?>, Module> byClass = new HashMap<>();
    private final Marve ctx;

    public ModuleManager(Marve ctx) {
        this.ctx = ctx;
        reg(new SkyModule(ctx)); reg(new LyricsModule(ctx));
        reg(new HitEffectsModule(ctx)); reg(new ChinaHatModule(ctx)); reg(new TrailsModule(ctx)); reg(new ShieldModule(ctx)); reg(new ConstellationModule(ctx)); reg(new AuroraModule(ctx)); reg(new PetalsModule(ctx)); reg(new LanternsModule(ctx)); reg(new StardustModule(ctx)); reg(new GridModule(ctx)); reg(new EnergyModule(ctx)); reg(new BlockOverlayModule(ctx)); reg(new KillEffectsModule(ctx)); reg(new FootstepsModule(ctx)); reg(new JumpCircleModule(ctx)); reg(new HaloModule(ctx)); reg(new TargetRingModule(ctx)); reg(new AmbienceModule(ctx));
        reg(new FpsModule(ctx)); reg(new CpsModule(ctx)); reg(new KeystrokesModule(ctx)); reg(new CrosshairModule(ctx));
        reg(new ThemeModule(ctx)); reg(new PresetsModule(ctx));
    }
    private void reg(Module m) { all.add(m); byClass.put(m.getClass(), m); }
    public <T extends Module> T get(Class<T> c) { return c.cast(byClass.get(c)); }
    public List<Module> in(Category c) { List<Module> l = new ArrayList<>(); for (Module m : all) if (m.category == c) l.add(m); return l; }

    private void fail(Module m, Throwable t) {
        ctx.platform.log("Modul '" + m.name + "' abgestürzt und deaktiviert: " + t);
        m.broken = true; m.setEnabled(false);
    }
    private boolean live(Module m) { return m.isEnabled() && !m.broken; }

    public void tick(TickCtx t) { for (Module m : all) if (live(m)) try { m.onTick(t); } catch (Throwable e) { fail(m, e); } }
    public void hud(Canvas c) { for (Module m : all) if (live(m)) try { m.onHud(c); } catch (Throwable e) { fail(m, e); } }
    public void world(Scene3D s, Frame f) { for (Module m : all) if (live(m)) try { m.onWorld(s, f); } catch (Throwable e) { fail(m, e); } }
}
