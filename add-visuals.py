# Registriert die neuen Module und repariert die bestehenden Dateien. Mehrfaches Ausführen ist unkritisch.
import pathlib, subprocess
B = pathlib.Path("core/src/main/java/dev/marve/visuals")
def patch(f, anchor, add):
    p = B / f; s = p.read_text(encoding="utf-8")
    if add in s: return
    assert anchor in s, f"Stelle nicht gefunden in {f}: {anchor}"
    p.write_text(s.replace(anchor, anchor + add, 1), encoding="utf-8")
patch("core/ModuleManager.java", "reg(new TrailsModule(ctx));",
      " reg(new JumpCircleModule(ctx)); reg(new HaloModule(ctx)); reg(new TargetRingModule(ctx)); reg(new AmbienceModule(ctx));")
patch("core/Marve.java", "public void attack(double x, double y, double z, float height) { ",
      "TargetRingModule t = modules.get(TargetRingModule.class); if (t.isEnabled()) t.hit(x, y, z, height); ")
patch("core/ModuleManager.java", "reg(new TrailsModule(ctx));",
      " reg(new ShieldModule(ctx)); reg(new ConstellationModule(ctx)); reg(new AuroraModule(ctx)); reg(new PetalsModule(ctx)); reg(new LanternsModule(ctx)); reg(new StardustModule(ctx)); reg(new GridModule(ctx)); reg(new EnergyModule(ctx)); reg(new BlockOverlayModule(ctx)); reg(new KillEffectsModule(ctx)); reg(new FootstepsModule(ctx));")
for f in (B / "modules").glob("*.java"):
    s = f.read_text(encoding="utf-8")
    imp = "import dev.marve.visuals.core.Module;"
    if "extends Module" in s and imp not in s:
        s = s.replace("import dev.marve.visuals.core.*;", "import dev.marve.visuals.core.*;\n" + imp, 1)
    if f.name == "PresetsModule.java" and s.count("{") > s.count("}"): s += "\n}\n"
    f.write_text(s, encoding="utf-8")
print("Fertig.")
