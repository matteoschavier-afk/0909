package dev.marve.visuals.lyrics;

import java.util.*;

public final class Lrc {
    public record Line(long ms, String text) {}
    private Lrc() {}
    public static List<Line> parse(String lrc) {
        List<Line> out = new ArrayList<>();
        if (lrc == null) return out;
        for (String raw : lrc.split("\\R")) {
            String s = raw.trim();
            List<Long> times = new ArrayList<>();
            while (s.startsWith("[")) {
                int e = s.indexOf(']');
                if (e < 0) break;
                String tag = s.substring(1, e);
                int c = tag.indexOf(':');
                try {
                    if (c > 0) times.add((long) ((Integer.parseInt(tag.substring(0, c)) * 60 + Double.parseDouble(tag.substring(c + 1))) * 1000));
                } catch (NumberFormatException ignored) {}
                s = s.substring(e + 1).trim();
            }
            for (long t : times) out.add(new Line(t, s));
        }
        out.sort(Comparator.comparingLong(Line::ms));
        return out;
    }
    public static int indexAt(List<Line> ls, long pos) {
        int lo = 0, hi = ls.size() - 1, r = -1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            if (ls.get(mid).ms() <= pos) { r = mid; lo = mid + 1; } else hi = mid - 1;
        }
        return r;
    }
}
