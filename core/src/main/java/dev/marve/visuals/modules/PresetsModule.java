package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import java.util.List;

public class PresetsModule extends Module {
    private final Setting.Mode sel = mode("Preset", "(keins)", "(keins)");

    public PresetsModule(Marve ctx) {
        super(ctx, "Presets", "Eigene Konfigurationen speichern und laden.", Category.CLIENT, "Config");
        lock();
        action("Load selected", () -> { if (ctx.config.loadPreset(sel.get())) ctx.platform.chat("Preset geladen: " + sel.get()); });
        action("Save as new", () -> {
            List<String> l = ctx.config.listPresets();
            int n = l.size() + 1; String name = "preset-" + n;
            while (l.contains(name)) name = "preset-" + (++n);
            ctx.config.savePreset(name); refresh(); sel.set(name);
        });
        action("Overwrite selected", () -> { if (!sel.is("(keins)")) ctx.config.savePreset(sel.get()); });
    }
    public void refresh() {
        List<String> l = ctx.config.listPresets();
        sel.setOptions(l.isEmpty() ? List.of("(keins)") : l);
    }
}
