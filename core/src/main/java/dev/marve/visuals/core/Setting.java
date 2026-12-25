package dev.marve.visuals.core;

import dev.marve.visuals.util.Colors;
import java.util.*;
import java.util.function.Supplier;

public abstract class Setting<T> {
    public final String name;
    protected T value;
    private final T def;
    public boolean hidden;
    public Supplier<Boolean> vis = () -> true;

    protected Setting(String name, T def) { this.name = name; this.value = def; this.def = def; }
    public T get() { return value; }
    public void set(T v) { value = v; }
    public void reset() { set(def); }
    public boolean visible() { return !hidden && vis.get(); }
    public boolean persistent() { return true; }
    public abstract Object save();
    public abstract void load(Object o);

    public static class Bool extends Setting<Boolean> {
        public Bool(String n, boolean d) { super(n, d); }
        @Override public Object save() { return value; }
        @Override public void load(Object o) { if (o instanceof Boolean b) value = b; }
    }
    public static class Num extends Setting<Double> {
        public final double min, max, step;
        public Num(String n, double d, double min, double max, double step) { super(n, d); this.min = min; this.max = max; this.step = step; }
        @Override public void set(Double v) { setRaw(v); }
        public void setRaw(double v) {
            if (step > 0) v = Math.round(v / step) * step;
            value = Math.max(min, Math.min(max, v));
        }
        public float f() { return value.floatValue(); }
        public int i() { return (int) Math.round(value); }
        public String display() { return step >= 1 ? String.valueOf(i()) : String.format(Locale.ROOT, step >= 0.1 ? "%.1f" : "%.2f", value); }
        @Override public Object save() { return value; }
        @Override public void load(Object o) { if (o instanceof Number n) setRaw(n.doubleValue()); }
    }
    public static class Mode extends Setting<String> {
        public List<String> options;
        public Mode(String n, String d, List<String> o) { super(n, d); options = new ArrayList<>(o); }
        public boolean is(String s) { return value.equals(s); }
        @Override public void set(String v) { if (options.contains(v)) value = v; }
        public void setOptions(List<String> o) { options = new ArrayList<>(o); if (!options.contains(value) && !options.isEmpty()) value = options.get(0); }
        public void step(int dir) { int i = Math.max(0, options.indexOf(value)); value = options.get(Math.floorMod(i + dir, options.size())); }
        @Override public Object save() { return value; }
        @Override public void load(Object o) { if (o instanceof String s) set(s); }
    }
    public static class Color extends Setting<Integer> {
        private final float[] hsb = new float[3];
        public Color(String n, int rgb) { super(n, rgb & 0xFFFFFF); System.arraycopy(Colors.toHsb(value), 0, hsb, 0, 3); }
        @Override public void set(Integer v) { value = v & 0xFFFFFF; System.arraycopy(Colors.toHsb(value), 0, hsb, 0, 3); }
        public float[] hsb() { return hsb.clone(); }
        public void setHsb(float h, float s, float v) { hsb[0] = h; hsb[1] = s; hsb[2] = v; value = Colors.hsb(h, s, v); }
        @Override public Object save() { return (double) value; }
        @Override public void load(Object o) { if (o instanceof Number n) set(n.intValue()); }
    }
    public static class Action extends Setting<Boolean> {
        public final Runnable run;
        public Action(String n, Runnable r) { super(n, false); run = r; }
        @Override public boolean persistent() { return false; }
        @Override public Object save() { return null; }
        @Override public void load(Object o) {}
    }
}
