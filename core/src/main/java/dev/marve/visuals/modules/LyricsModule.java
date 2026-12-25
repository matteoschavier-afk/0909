package dev.marve.visuals.modules;

import dev.marve.visuals.api.*;
import dev.marve.visuals.core.*;
import dev.marve.visuals.core.Module;
import dev.marve.visuals.util.*;
import dev.marve.visuals.lyrics.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;

public class LyricsModule extends Module {
    private final Setting.Mode font = mode("Font", "Default", "Default", "Uniform", "Galactic", "Illager");
    private final Setting.Mode anim = mode("Animation", "Rise", "Rise", "Pop", "Wave", "Spiral", "Fade");
    private final Setting.Mode anchorMode = mode("Anchor", "Follow", "Follow", "Fixed");
    private final Setting.Color textColor = color("Text Color", 0xE8E6F0);
    private final Setting.Color activeColor = color("Active Color", 0xA78BFA);
    private final Setting.Bool rainbow = bool("Rainbow", false);
    private final Setting.Bool shadow = bool("Shadow", true);
    private final Setting.Bool throughBlocks = bool("Through Blocks", true);
    private final Setting.Bool preview = bool("Next Line", true);
    private final Setting.Num size = num("Size", 1.0, 0.4, 3.0, 0.05);
    private final Setting.Num distance = num("Distance", 45, 20, 120, 1);
    private final Setting.Num elevation = num("Height", 28, -10, 80, 1);
    private final Setting.Num yaw = num("Yaw", 0, 0, 359, 1);
    private final Setting.Num syncOffset = num("Sync Offset (ms)", 0, -3000, 3000, 25);

    private record Word(String text, float w, int chars) {}
    private record View(List<Word> words, float total, int chars, float gap) {}
    private record Anchor(float x, float y, float z, float yaw, float pitch, float maxW, float vis) {}

    private final Spotify spotify;
    private volatile List<Lrc.Line> lines = List.of();
    private volatile boolean loading;
    private String loadedId = "";
    private final Map<Integer, View> views = new HashMap<>();
    private int viewFont = -1;
    private float anchor;
    private boolean anchorInit;
    private long lastNs = Clock.nanos();
    private final Anim.Smooth vis = new Anim.Smooth();

    public LyricsModule(Marve ctx) {
        super(ctx, "Lyrics", "Synchrone 3D-Lyrics am Himmel (Spotify).", Category.WORLD, "Lyrics");
        spotify = new Spotify(ctx.platform);
        action("Spotify Login", () -> spotify.login());
        action("Status im Chat", () -> ctx.platform.chat("Spotify: " + spotify.status()));
        yaw.vis = () -> anchorMode.is("Fixed");
        activeColor.vis = () -> !rainbow.get();
        textColor.vis = () -> !rainbow.get();
    }
    public Spotify spotify() { return spotify; }
    @Override public void onEnable() { spotify.start(); }
    @Override public void onDisable() { spotify.stop(); lines = List.of(); loadedId = ""; views.clear(); }
    public void inject(Spotify.Track t, List<Lrc.Line> l) { loadedId = t.id(); lines = l; views.clear(); }

    @Override public void onTick(TickCtx t) {
        Spotify.Track tr = spotify.track();
        if (tr != null && !tr.id().equals(loadedId) && !loading) {
            loadedId = tr.id(); loading = true; views.clear(); lines = List.of();
            CompletableFuture.supplyAsync(() -> LrcLib.fetch(tr.title(), tr.artist(), tr.durationMs()))
                .whenComplete((l, e) -> { lines = l == null ? List.of() : l; loading = false; });
        }
    }
    private int fontId() { return Math.max(0, font.options.indexOf(font.get())); }
    private static float wrap(float a) { return a - 360f * (float) Math.floor((a + 180f) / 360f); }

    @Override public void onWorld(Scene3D s, Frame f) {
        List<Lrc.Line> ls = lines;
        float v = vis.to(spotify.isPlaying() && !ls.isEmpty() ? 1f : 0f, 6f);
        if (v < 0.02f) return;
        long pos = spotify.positionMs() + (long) syncOffset.get().doubleValue();
        int idx = Lrc.indexAt(ls, pos);
        long now = Clock.nanos();
        float dt = Math.min((now - lastNs) / 1e9f, 0.1f); lastNs = now;
        boolean fixed = anchorMode.is("Fixed");
        if (fixed || !anchorInit) { anchor = fixed ? yaw.f() : f.yaw(); anchorInit = true; }
        else anchor += wrap(f.yaw() - anchor) * (1f - (float) Math.exp(-2.5f * dt));
        int fid = fontId();
        if (fid != viewFont) { views.clear(); viewFont = fid; }

        double yr = Math.toRadians(anchor), el = Math.toRadians(elevation.get()), d = distance.get();
        Anchor a = new Anchor((float) (-Math.sin(yr) * Math.cos(el) * d), (float) (Math.sin(el) * d), (float) (Math.cos(yr) * Math.cos(el) * d),
            anchor, (float) -elevation.get().doubleValue(), (float) (d * 0.8), v);
        float base = (float) (0.0042 * d) * size.f();
        float lineH = base * 9f * 1.8f;
        if (idx >= 0) drawLine(s, a, ls, idx, pos, 0, 0f, base);
        if (idx >= 1 && pos - ls.get(idx).ms() < 900) drawLine(s, a, ls, idx - 1, pos, 2, 0f, base);
        if (preview.get() && idx + 1 < ls.size()) drawLine(s, a, ls, idx + 1, pos, 1, lineH, base * 0.62f);
    }
    private View build(String txt) {
        List<Word> out = new ArrayList<>();
        float total = 0; int chars = 0, fid = fontId();
        for (String w : txt.trim().split("\\s+")) {
            float wid = ctx.platform.textWidth(w, fid);
            out.add(new Word(w, wid, w.length() + 1));
            total += wid; chars += w.length() + 1;
        }
        float gap = ctx.platform.textWidth(" ", fid);
        return new View(out, total + gap * Math.max(0, out.size() - 1), chars, gap);
    }
    private void drawLine(Scene3D s, Anchor a, List<Lrc.Line> ls, int li, long pos, int role, float dyBlocks, float scale) {
        String txt = ls.get(li).text();
        if (txt.isBlank()) return;
        View v = views.computeIfAbsent(li, k -> build(txt));
        if (v.words.isEmpty()) return;
        long ls0 = ls.get(li).ms(), le = li + 1 < ls.size() ? ls.get(li + 1).ms() : ls0 + 4000;
        long dur = Math.max(300, Math.min(le - ls0, 9000));
        float sc0 = Math.min(scale, a.maxW / Math.max(1f, v.total));
        float t = Colors.time();
        String an = anim.get();
        float cum = 0, x0 = -v.total / 2f, previewIn = li > 0 ? Anim.clamp01((pos - ls.get(li - 1).ms()) / 350f) : 1f;
        int chars = 0, fid = fontId();
        for (int i = 0; i < v.words.size(); i++) {
            Word w = v.words.get(i);
            long ws = ls0 + dur * chars / Math.max(1, v.chars);
            long we = ls0 + dur * (chars + w.chars) / Math.max(1, v.chars);
            chars += w.chars;
            float cx = x0 + cum + w.w / 2f;
            cum += w.w + v.gap;

            float in, out = 0f, ra = 1f;
            if (role == 1) { in = previewIn; ra = 0.38f; }
            else if (role == 2) { in = 1f; out = Anim.clamp01((pos - le - i * 30L) / 380f); }
            else in = Anim.clamp01((pos - (ls0 - 260 + i * 45L)) / 400f);
            float e = Anim.outCubic(in), al = e * (1f - out) * ra * a.vis;
            if (al < 0.03f) continue;

            float py = 0f, pz = 0f, sc = 1f, ry = 0f;
            switch (an) {
                case "Rise" -> py = (1f - e) * 14f - out * 16f;
                case "Pop" -> sc = (0.15f + 0.85f * Anim.outBack(in)) * (1f + out * 0.5f);
                case "Wave" -> py = (float) Math.sin(t * 3.0 + i * 0.7) * 2.6f + (1f - e) * 7f - out * 8f;
                case "Spiral" -> { ry = (1f - e) * 270f - out * 200f; pz = (1f - e) * -14f; }
                default -> pz = (1f - e) * -14f + out * 14f;
            }
            if (role == 0 && pos >= ws && pos < we) sc *= 1f + 0.16f * (float) Math.sin(Math.PI * (pos - ws) / (double) Math.max(1, we - ws));

            int base = rainbow.get() ? Colors.hsb(t * 0.12f + i * 0.07f, 0.55f, 1f) : textColor.get();
            int act = rainbow.get() ? Colors.hsb(t * 0.12f + i * 0.07f + 0.5f, 0.8f, 1f) : activeColor.get();
            float sung = role == 0 ? Anim.clamp01((pos - ws) / 140f) : role == 2 ? 1f : 0f;
            int col = Colors.a(Colors.lerp(base, act, sung), al);
            s.text(new TextCmd(w.text, fid, a.x, a.y, a.z, a.yaw, a.pitch, sc0, cx, py + dyBlocks / sc0, pz, ry, sc, col, shadow.get(), throughBlocks.get()));
        }
    }
}
