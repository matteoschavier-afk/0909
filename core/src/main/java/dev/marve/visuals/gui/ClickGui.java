package dev.marve.visuals.gui;

import dev.marve.visuals.api.Canvas;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import java.util.*;

/** Card menu: left click toggles, right click opens a module's settings. */
public final class ClickGui {
    public static final int KEY_ESCAPE = 256, KEY_BACKSPACE = 259;
    private static final int HEAD = 40, CARD = 30, STEP = 34;
    private static final Map<String, String> SUB = new HashMap<>();
    static {
        String[] d = ("Sky=Sky presets;Lyrics=3D Spotify lyrics;Hit Effects=Hit particles;China Hat=Animated hat;Trails=Glowing trail;"
            + "FPS Counter=Frame rate;CPS Counter=Clicks per second;Keystrokes=Key display;Crosshair=Custom crosshair;Theme=Colors & style;"
            + "Presets=Save & load;Jump Circles=Jump rings;Halo=Ring of light;Target Ring=Target marker;Ambience=Floating particles;"
            + "Shield=Energy bubble;Constellation=Linked stars;Aurora=Sky curtains;Petals=Falling petals;Lanterns=Sky lanterns;"
            + "Stardust=Twinkling stars;Grid=Ground grid;Energy=Rising streaks;Footsteps=Glowing footprints;Kill Effects=Finishers on your kills;"
            + "Block Overlay=Block highlight").split(";");
        for (String e : d) { String[] kv = e.split("=", 2); SUB.put(kv[0], kv[1]); }
    }

    private interface Click { void on(int mx, int button); }
    private record Hit(int x, int y, int w, int h, Click click, boolean draggable) {}

    private final Marve ctx;
    private final List<Hit> hits = new ArrayList<>();
    private final Anim.Smooth open = new Anim.Smooth(), page = new Anim.Smooth(), glide = new Anim.Smooth();
    private final Map<Object, Anim.Smooth> hovers = new HashMap<>();
    private Category category = Category.VISUALS;   // null = overview
    private Module detail;
    private String query = "";
    private boolean closing;
    private int scroll, maxScroll, rx, ry;
    private long rippleAt;
    private Object rippleKey;
    private Click drag;

    public ClickGui(Marve ctx) { this.ctx = ctx; }

    public void open() { closing = false; query = ""; drag = null; open.snap(0); page.snap(0); }
    public void close() { closing = true; drag = null; ctx.config.saveCurrent(); }
    public boolean isClosed() { return closing && open.get() <= 0.02f; }
    public String query() { return query; }

    private void go(Category c, Module m) { category = c; detail = m; query = ""; scroll = 0; glide.snap(0); page.snap(0); }
    private void back() { if (!query.isEmpty()) { query = ""; scroll = 0; } else if (detail != null) go(category, null); else go(null, null); }

    private static String fit(Canvas c, String s, int w) {
        if (c.textWidth(s) <= w) return s;
        while (!s.isEmpty() && c.textWidth(s + "..") > w) s = s.substring(0, s.length() - 1);
        return s + "..";
    }

    /** Rounded rectangle with softened corner pixels. */
    private static void round(Canvas c, int x, int y, int w, int h, int r, int argb) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        c.fill(x, y + r, x + w, y + h - r, argb);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5, in = r - Math.sqrt(r * r - dy * dy);
            int n = (int) Math.ceil(in);
            int soft = Colors.a(argb, (argb >>> 24) / 255f * (float) (n - in));
            for (int row : new int[]{y + i, y + h - 1 - i}) {
                c.fill(x + n, row, x + w - n, row + 1, argb);
                if (n > 0) { c.fill(x + n - 1, row, x + n, row + 1, soft); c.fill(x + w - n, row, x + w - n + 1, row + 1, soft); }
            }
        }
    }

    private float hover(Object key, boolean on) { return hovers.computeIfAbsent(key, k -> new Anim.Smooth()).to(on ? 1 : 0, 18f); }

    /** Card background with hover lift, press squeeze and click ripple. */
    private void card(Canvas c, Object key, int x, int y, int w, int h, boolean hot, float on, float o) {
        float hv = hover(key, hot), age = key.equals(rippleKey) ? (Clock.nanos() - rippleAt) / 450e6f : 1f;
        int s = age < 0.3f ? 1 : 0, accent = ctx.theme.accent();
        if (on > 0.02f || hv > 0.02f) round(c, x + s - 1, y + s - 1, w - 2 * s + 2, h - 2 * s + 2, 7, Colors.a(accent, Math.max(on * 0.4f, hv * 0.55f) * o));
        round(c, x + s, y + s, w - 2 * s, h - 2 * s, 6, Colors.a(Colors.lerp(Colors.lerp(0x222226, 0x2C2C32, hv), accent, on * 0.08f), o));
        if (age < 1f) {
            c.clip(x + 1, y + 1, x + w - 1, y + h - 1);
            int r = Math.round(Anim.outCubic(age) * w);
            round(c, rx - r, ry - r, 2 * r, 2 * r, r, Colors.a(0xFFFFFF, 0.14f * (1 - age) * o));
            c.unclip();
        }
    }

    public void render(Canvas c, int mx, int my) {
        hits.clear();
        float o = open.to(closing ? 0f : 1f, 14f);
        if (o <= 0.02f) return;
        float in = Anim.outBack(o), turn = Anim.outCubic(page.to(1f, 6f));
        int W = Math.min(310, c.width() - 16), H = Math.min(290, c.height() - 16);
        int w = Math.round(W * (0.9f + 0.1f * in)), h = Math.round(H * (0.9f + 0.1f * in));
        int x = (c.width() - w) / 2, y = (c.height() - h) / 2 + Math.round((1 - o) * 14);
        int accent = ctx.theme.accent();
        c.fill(0, 0, c.width(), c.height(), Colors.a(0x000000, 0.3f * o));
        for (int i = 4; i > 0; i--) round(c, x - i, y - i + 2, w + 2 * i, h + 2 * i, 10 + i, Colors.a(0x000000, 0.09f * o));
        round(c, x, y, w, h, 10, Colors.a(0x19191C, 0.97f * o));
        c.clip(x, y, x + w, y + h);

        boolean canBack = category != null || !query.isEmpty();
        int tx = x + 10;
        if (canBack) {
            float hv = hover("back", inside(mx, my, x + 9, y + 9, 22, 22));
            round(c, x + 9, y + 9, 22, 22, 6, Colors.a(Colors.lerp(0x29292E, accent, hv * 0.6f), o));
            c.bold("<", x + 17 - Math.round(hv * 2), y + 16, Colors.a(0xFFFFFF, o));
            add(x + 9, y + 9, 22, 22, (px, b) -> back(), false);
            tx = x + 39;
        }
        String title = !query.isEmpty() ? "Search" : detail != null ? detail.name : category != null ? category.label : "Marve";
        String subtitle = !query.isEmpty() ? "All modules" : detail != null ? SUB.getOrDefault(detail.name, "Settings")
            : category == null ? "Visual client" : category == Category.VISUALS ? "Looks & effects" : category == Category.WORLD ? "Sky & atmosphere"
            : category == Category.HUD ? "On-screen info" : "Themes & presets";
        c.bold(title, tx, y + 11, Colors.a(0xFFFFFF, o));
        c.small(subtitle, tx, y + 23, Colors.a(0x9A9AA2, o));
        int sw = Math.min(118, w / 2 - 16), sx = x + w - sw - 9;
        round(c, sx, y + 10, sw, 20, 10, Colors.a(query.isEmpty() ? 0x29292E : 0x34343C, o));
        c.text(query.isEmpty() ? "Search modules..." : fit(c, query, sw - 20) + ((Clock.nanos() / 500_000_000L & 1) == 0 ? "|" : ""),
            sx + 9, y + 16, Colors.a(query.isEmpty() ? 0x85858D : 0xFFFFFF, o));

        int top = y + HEAD, bottom = y + h - 8, left = x + 9, cw = w - 22, content;
        float sc = glide.to(scroll, 18f);
        int cy = top + Math.round((1 - turn) * 16) - Math.round(sc);
        float a = o * turn;
        boolean live = my >= top && my < bottom;
        c.clip(x, top, x + w, bottom);
        int first = hits.size();

        if (detail != null && query.isEmpty()) {
            int py = cy;
            for (Setting<?> s : detail.settings) {
                if (!s.visible()) continue;
                int sh = height(s);
                setting(c, s, left, py, cw, a);
                py += sh + 4;
            }
            if (detail.settings.isEmpty()) c.text("No settings", left + 4, cy + 4, Colors.a(0x9A9AA2, a));
            content = py - cy;
        } else if (category == null && query.isEmpty()) {
            int half = (cw - 6) / 2, i = 0;
            for (Category cat : Category.values()) {
                int bx = left + (i % 2) * (half + 6), by = cy + (i / 2) * 50;
                long active = ctx.modules.in(cat).stream().filter(Module::isEnabled).count();
                card(c, cat, bx, by, half, 44, live && inside(mx, my, bx, by, half, 44), 0, a);
                c.bold(cat.label, bx + 11, by + 12, Colors.a(0xFFFFFF, a));
                c.small(active + " of " + ctx.modules.in(cat).size() + " active", bx + 11, by + 27, Colors.a(0x9A9AA2, a));
                add(bx, by, half, 44, (px, b) -> { ripple(cat, px); go(cat, null); }, false);
                i++;
            }
            content = 100;
        } else {
            String q = query.toLowerCase(Locale.ROOT);
            List<Module> mods = new ArrayList<>();
            for (Module m : query.isEmpty() ? ctx.modules.in(category) : ctx.modules.all)
                if (q.isEmpty() || (m.name + " " + SUB.getOrDefault(m.name, "")).toLowerCase(Locale.ROOT).contains(q)) mods.add(m);
            int half = (cw - 6) / 2;
            for (int i = 0; i < mods.size(); i++) {
                Module m = mods.get(i);
                int bx = left + (i % 2) * (half + 6), by = cy + (i / 2) * STEP + Math.round((1 - turn) * (i / 2) * 4);
                float on = m.guiOn.to(m.isEnabled() ? 1f : 0f, 12f);
                if (by + CARD < top || by > bottom) continue;
                card(c, m, bx, by, half, CARD, live && inside(mx, my, bx, by, half, CARD), on, a);
                c.bold(fit(c, m.name, half - 38), bx + 9, by + 6, Colors.a(m.broken ? 0xF87171 : 0xFFFFFF, a));
                c.small(fit(c, SUB.getOrDefault(m.name, m.sub), half - 36), bx + 9, by + 18, Colors.a(0x9A9AA2, a));
                round(c, bx + half - 29, by + 9, 22, 12, 6, Colors.a(Colors.lerp(0x45454C, accent, on), a));
                float k = m.isEnabled() ? Anim.outBack(on) : 1 - Anim.outBack(1 - on);
                round(c, bx + half - 27 + Math.round(10 * k), by + 11, 8, 8, 4, Colors.a(0xFFFFFF, a));
                add(bx, by, half, CARD, (px, b) -> {
                    ripple(m, px);
                    if (b == 1) go(m.category, m); else if (b == 0 && !m.broken) m.toggle();
                }, false);
            }
            content = (mods.size() + 1) / 2 * STEP;
            if (mods.isEmpty()) c.text("Nothing found", left + 4, cy + 4, Colors.a(0x9A9AA2, a));
        }
        c.unclip();
        // Hidden rows must not be clickable
        for (int i = hits.size() - 1; i >= first; i--) {
            Hit t = hits.get(i);
            int y1 = Math.max(t.y, top), y2 = Math.min(t.y + t.h, bottom);
            if (y2 <= y1) hits.remove(i); else hits.set(i, new Hit(t.x, y1, t.w, y2 - y1, t.click, t.draggable));
        }
        maxScroll = Math.max(0, content - (bottom - top));
        scroll = Math.min(scroll, maxScroll);
        if (maxScroll > 0) {
            int track = bottom - top, bar = Math.max(16, track * track / content);
            round(c, x + w - 8, top + Math.round((track - bar) * Math.min(1f, sc / maxScroll)), 3, bar, 1, Colors.a(0x6B6B74, o));
        }
        c.unclip();
        if (category != null && detail == null && query.isEmpty() && y + h + 12 <= c.height())
            Gfx.centered(c, "Right-click a card for settings", c.width() / 2, y + h + 3, Colors.a(0xD0D0D6, o));
    }

    private void ripple(Object key, int px) { rippleKey = key; rippleAt = Clock.nanos(); rx = px; }

    private static boolean inside(int mx, int my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    private static int height(Setting<?> s) { return s instanceof Setting.Num ? 20 : s instanceof Setting.Color ? 36 : 14; }
    private void add(int x, int y, int w, int h, Click click, boolean draggable) { hits.add(new Hit(x, y, w, h, click, draggable)); }
    private static float ratio(int mx, int x, int w) { return Anim.clamp01((mx - x) / (float) w); }

    private void setting(Canvas c, Setting<?> s, int x, int y, int w, float o) {
        int text = Colors.a(0xC9C5DA, o), accent = Colors.a(ctx.theme.accent(), o);
        int bx = x + 7, bw = w - 14;
        c.fill(x, y, x + w, y + height(s), Colors.a(0x0B0B10, 0.96f * o));
        if (s instanceof Setting.Bool b) {
            Gfx.text(c, fit(c, s.name, w - 28), bx, y + 3, text);
            Gfx.roundRect(c, x + w - 19, y + 3, 12, 8, 4, b.get() ? accent : Colors.a(0x35323F, o));
            int knob = x + w - (b.get() ? 14 : 18);
            c.fill(knob, y + 4, knob + 6, y + 10, Colors.a(0xFFFFFF, o));
            add(x, y, w, 14, (px, btn) -> b.set(!b.get()), false);
        } else if (s instanceof Setting.Num n) {
            String val = n.display();
            Gfx.text(c, fit(c, s.name, bw - c.textWidth(val) - 4), bx, y + 2, text);
            Gfx.text(c, val, x + w - 7 - c.textWidth(val), y + 2, Colors.a(0xFFFFFF, o));
            c.fill(bx, y + 14, bx + bw, y + 16, Colors.a(0x35323F, o));
            c.fill(bx, y + 14, bx + (int) Math.round(bw * (n.get() - n.min) / (n.max - n.min)), y + 16, accent);
            add(x, y, w, 20, (px, btn) -> n.setRaw(n.min + (n.max - n.min) * ratio(px, bx, bw)), true);
        } else if (s instanceof Setting.Mode m) {
            String val = fit(c, m.get(), bw / 2 + 8);
            Gfx.text(c, fit(c, s.name, bw - c.textWidth(val) - 4), bx, y + 3, text);
            Gfx.text(c, val, x + w - 7 - c.textWidth(val), y + 3, accent);
            add(x, y, w, 14, (px, btn) -> m.step(btn == 1 ? -1 : 1), false);
        } else if (s instanceof Setting.Color col) {
            Gfx.text(c, fit(c, s.name, w - 28), bx, y + 2, text);
            c.fill(x + w - 19, y + 2, x + w - 7, y + 10, Colors.a(col.get(), o));
            float[] hsb = col.hsb();
            for (int row = 0; row < 3; row++) {
                int ch = row, ry = y + 13 + row * 7;
                Gfx.hBar(c, bx, ry, bw, 5, i -> {
                    float t = i / (float) bw;
                    return Colors.hsb(ch == 0 ? t : hsb[0], ch == 1 ? t : ch == 0 ? 0.85f : hsb[1], ch == 2 ? t : ch == 0 ? 1f : hsb[2]);
                }, o);
                int mark = bx + Math.round(hsb[row] * (bw - 1));
                c.fill(mark, ry - 1, mark + 1, ry + 6, Colors.a(0xFFFFFF, o));
                add(bx, ry, bw, 6, (px, btn) -> {
                    float[] now = col.hsb();
                    now[ch] = ratio(px, bx, bw - 1);
                    col.setHsb(now[0], now[1], now[2]);
                }, true);
            }
        } else if (s instanceof Setting.Action a) {
            Gfx.roundRect(c, bx, y + 1, bw, 12, 3, Colors.a(0x2A2638, o));
            Gfx.centered(c, fit(c, s.name, bw - 4), x + w / 2, y + 3, text);
            add(x, y, w, 14, (px, btn) -> { if (btn == 0) a.run.run(); }, false);
        }
    }

    public void mouseDown(int mx, int my, int button) {
        if (closing) return;
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (!inside(mx, my, h.x, h.y, h.w, h.h)) continue;
            if (h.draggable) { if (button != 0) return; drag = h.click; }
            ry = my;
            h.click.on(mx, button);
            return;
        }
    }
    public void mouseDrag(int mx) { if (drag != null) drag.on(mx, 0); }
    public void mouseUp() { drag = null; }
    public void scroll(double amount) { scroll = Math.max(0, Math.min(maxScroll, scroll - (int) Math.round(amount * 24))); }
    public void charTyped(char ch) { if (ch >= 32 && ch != 127 && query.length() < 24) { query += ch; scroll = 0; } }
    public void keyPressed(int key) {
        if (key == KEY_ESCAPE) close();
        else if (key == KEY_BACKSPACE && !query.isEmpty()) query = query.substring(0, query.length() - 1);
    }
}
