package dev.marve.visuals.core;

import dev.marve.visuals.api.*;
import dev.marve.visuals.fx.Particles;
import dev.marve.visuals.lyrics.Spotify;
import dev.marve.visuals.modules.*;

public final class Marve {
    public final Platform platform;
    public final ModuleManager modules;
    public final Particles fx = new Particles();
    public final Config config;
    public final ThemeModule theme;

    public Marve(Platform p) {
        platform = p;
        modules = new ModuleManager(this);
        theme = modules.get(ThemeModule.class);
        config = new Config(this);
        config.loadCurrent();
        modules.get(PresetsModule.class).refresh();
    }
    public void tick(TickCtx t) {
        if (t.self() == null) fx.clear(); else fx.tick();
        modules.tick(t);
    }
    public void hud(Canvas c) { modules.hud(c); }
    public void world(Scene3D s, Frame f) {
        try { fx.render(s, f); } catch (Throwable e) { platform.log("Partikel: " + e); fx.clear(); }
        modules.world(s, f);
    }
    public void attack(double x, double y, double z, float height) { TargetRingModule t = modules.get(TargetRingModule.class); if (t.isEnabled()) t.hit(x, y, z, height); HitEffectsModule h = modules.get(HitEffectsModule.class); if (h.isEnabled()) h.hit(x, y, z, height); }
    public void mouseButton(int button) { modules.get(CpsModule.class).press(button); }
    public int skyColor() { SkyModule s = modules.get(SkyModule.class); return s.isEnabled() ? s.color() : 0; }
    public void shutdown() { config.saveCurrent(); modules.get(LyricsModule.class).spotify().stop(); }

    public void command(String[] a) {
        if (a.length == 0) { platform.chat("/marve preset <save|load|list> [name]  ·  /marve spotify <id|login|status> [client-id]"); return; }
        switch (a[0]) {
            case "preset" -> {
                if (a.length >= 2 && a[1].equals("list")) platform.chat("Presets: " + String.join(", ", config.listPresets()));
                else if (a.length >= 3 && a[1].equals("save")) platform.chat(config.savePreset(a[2]) ? "Preset gespeichert: " + a[2] : "Ungültiger Name.");
                else if (a.length >= 3 && a[1].equals("load")) platform.chat(config.loadPreset(a[2]) ? "Preset geladen: " + a[2] : "Preset nicht gefunden.");
                else platform.chat("/marve preset <save|load|list> [name]");
            }
            case "spotify" -> {
                Spotify sp = modules.get(LyricsModule.class).spotify();
                if (a.length >= 3 && a[1].equals("id")) { sp.setClientId(a[2]); platform.chat("Client-ID gespeichert. Jetzt: /marve spotify login"); }
                else if (a.length >= 2 && a[1].equals("login")) sp.login();
                else if (a.length >= 2 && a[1].equals("status")) platform.chat("Spotify: " + sp.status());
                else platform.chat("/marve spotify <id <client-id>|login|status>");
            }
            default -> platform.chat("Unbekannter Befehl.");
        }
    }
}
