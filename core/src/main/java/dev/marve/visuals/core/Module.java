package dev.marve.visuals.core;

import dev.marve.visuals.api.*;
import dev.marve.visuals.util.Anim;
import java.util.*;

public abstract class Module {
    public final Marve ctx;
    public final String name, description, sub;
    public final Category category;
    public final List<Setting<?>> settings = new ArrayList<>();
    private boolean enabled;
    public boolean locked, expanded, broken, guiInit;
    public final Anim.Smooth guiOn = new Anim.Smooth(), guiExpand = new Anim.Smooth();

    protected Module(Marve ctx, String name, String description, Category category, String sub) {
        this.ctx = ctx; this.name = name; this.description = description; this.category = category; this.sub = sub;
    }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean e) {
        if (locked) { enabled = true; return; }
        if (e == enabled) return;
        enabled = e;
        try { if (e) onEnable(); else onDisable(); } catch (Throwable t) { ctx.platform.log(name + ": " + t); }
    }
    public void toggle() { setEnabled(!enabled); }
    protected void defaultOn() { enabled = true; }
    protected void lock() { locked = true; enabled = true; }

    protected <S extends Setting<?>> S add(S s) { settings.add(s); return s; }
    protected Setting.Bool bool(String n, boolean d) { return add(new Setting.Bool(n, d)); }
    protected Setting.Num num(String n, double d, double min, double max, double step) { return add(new Setting.Num(n, d, min, max, step)); }
    protected Setting.Mode mode(String n, String d, String... o) { return add(new Setting.Mode(n, d, List.of(o))); }
    protected Setting.Color color(String n, int rgb) { return add(new Setting.Color(n, rgb)); }
    protected Setting.Action action(String n, Runnable r) { return add(new Setting.Action(n, r)); }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick(TickCtx t) {}
    public void onHud(Canvas c) {}
    public void onWorld(Scene3D s, Frame f) {}
}
