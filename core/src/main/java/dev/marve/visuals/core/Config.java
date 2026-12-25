package dev.marve.visuals.core;

import dev.marve.visuals.util.Json;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

public final class Config {
    private final Marve m;
    private final Path dir, presets;

    public Config(Marve m) {
        this.m = m;
        dir = m.platform.configDir().resolve("marve-visuals");
        presets = dir.resolve("presets");
        try { Files.createDirectories(presets); } catch (IOException e) { m.platform.log("Config-Ordner: " + e); }
    }
    public Path dir() { return dir; }

    private Map<String, Object> snapshot() {
        Map<String, Object> mods = new LinkedHashMap<>();
        for (Module mod : m.modules.all) {
            Map<String, Object> o = new LinkedHashMap<>(), st = new LinkedHashMap<>();
            if (!mod.locked) o.put("enabled", mod.isEnabled());
            for (Setting<?> s : mod.settings) if (s.persistent()) st.put(s.name, s.save());
            o.put("settings", st);
            mods.put(mod.name, o);
        }
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("version", 1.0); root.put("modules", mods);
        return root;
    }
    private void apply(Map<String, Object> root) {
        Map<String, Object> mods = Json.obj(root.get("modules"));
        if (mods == null) return;
        for (Module mod : m.modules.all) {
            Map<String, Object> o = Json.obj(mods.get(mod.name));
            if (o == null) continue;
            Map<String, Object> st = Json.obj(o.get("settings"));
            if (st != null) for (Setting<?> s : mod.settings)
                if (s.persistent() && st.containsKey(s.name)) try { s.load(st.get(s.name)); } catch (Exception ignored) {}
            if (!mod.locked && o.get("enabled") instanceof Boolean b) mod.setEnabled(b);
        }
    }
    private void write(Path p) { try { Files.writeString(p, Json.write(snapshot())); } catch (IOException e) { m.platform.log("Speichern: " + e); } }
    private boolean read(Path p) {
        try {
            if (!Files.exists(p)) return false;
            Map<String, Object> root = Json.obj(Json.parse(Files.readString(p)));
            if (root == null) return false;
            apply(root); return true;
        } catch (Exception e) { m.platform.log("Laden fehlgeschlagen (" + p.getFileName() + "): " + e); return false; }
    }
    public static String clean(String n) { return n == null ? "" : n.replaceAll("[^A-Za-z0-9_-]", ""); }
    public void saveCurrent() { write(dir.resolve("current.json")); }
    public boolean loadCurrent() { return read(dir.resolve("current.json")); }
    public boolean savePreset(String n) { n = clean(n); if (n.isEmpty()) return false; write(presets.resolve(n + ".json")); return true; }
    public boolean loadPreset(String n) { n = clean(n); return !n.isEmpty() && read(presets.resolve(n + ".json")); }
    public List<String> listPresets() {
        try (Stream<Path> s = Files.list(presets)) {
            return s.map(p -> p.getFileName().toString()).filter(f -> f.endsWith(".json"))
                    .map(f -> f.substring(0, f.length() - 5)).sorted().toList();
        } catch (IOException e) { return List.of(); }
    }
}
