package dev.marve.visuals.util;

import java.util.*;

/** Kleiner JSON-Parser/Writer ohne Abhängigkeiten. Zahlen werden zu Double. */
public final class Json {
    private final String s;
    private int i, depth;
    private Json(String s) { this.s = s; }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> obj(Object o) { return o instanceof Map<?, ?> m ? (Map<String, Object>) m : null; }
    public static String str(Object o, String d) { return o instanceof String x ? x : d; }
    public static double num(Object o, double d) { return o instanceof Number n ? n.doubleValue() : d; }

    public static Object parse(String text) {
        Json p = new Json(text);
        Object v = p.value();
        p.ws();
        if (p.i != text.length()) throw p.err();
        return v;
    }
    private IllegalArgumentException err() { return new IllegalArgumentException("JSON-Fehler bei Position " + i); }
    private void ws() { while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++; }
    private char peek() { ws(); if (i >= s.length()) throw err(); return s.charAt(i); }
    private boolean eat(char c) { if (peek() != c) return false; i++; return true; }
    private void need(char c) { if (!eat(c)) throw err(); }

    private Object value() {
        if (++depth > 64) throw err();
        Object out;
        char c = peek();
        if (c == '{') {
            i++;
            Map<String, Object> m = new LinkedHashMap<>();
            if (!eat('}')) { do { String k = string(); need(':'); m.put(k, value()); } while (eat(',')); need('}'); }
            out = m;
        } else if (c == '[') {
            i++;
            List<Object> l = new ArrayList<>();
            if (!eat(']')) { do l.add(value()); while (eat(',')); need(']'); }
            out = l;
        } else if (c == '"') out = string();
        else if (s.startsWith("true", i)) { i += 4; out = true; }
        else if (s.startsWith("false", i)) { i += 5; out = false; }
        else if (s.startsWith("null", i)) { i += 4; out = null; }
        else {
            int a = i;
            while (i < s.length() && "+-.eE0123456789".indexOf(s.charAt(i)) >= 0) i++;
            if (a == i) throw err();
            out = Double.parseDouble(s.substring(a, i));
        }
        depth--;
        return out;
    }
    private String string() {
        need('"');
        StringBuilder b = new StringBuilder();
        while (true) {
            if (i >= s.length()) throw err();
            char c = s.charAt(i++);
            if (c == '"') return b.toString();
            if (c != '\\') { b.append(c); continue; }
            if (i >= s.length()) throw err();
            char e = s.charAt(i++);
            switch (e) {
                case 'n' -> b.append('\n');
                case 't' -> b.append('\t');
                case 'r' -> b.append('\r');
                case 'b' -> b.append('\b');
                case 'f' -> b.append('\f');
                case 'u' -> { if (i + 4 > s.length()) throw err(); b.append((char) Integer.parseInt(s.substring(i, i + 4), 16)); i += 4; }
                default -> b.append(e);
            }
        }
    }

    public static String write(Object o) { StringBuilder b = new StringBuilder(); write(o, b); return b.toString(); }
    private static void write(Object o, StringBuilder b) {
        if (o instanceof Map<?, ?> m) {
            b.append('{');
            String sep = "";
            for (Map.Entry<?, ?> e : m.entrySet()) { b.append(sep); write(String.valueOf(e.getKey()), b); b.append(':'); write(e.getValue(), b); sep = ","; }
            b.append('}');
        } else if (o instanceof List<?> l) {
            b.append('[');
            String sep = "";
            for (Object e : l) { b.append(sep); write(e, b); sep = ","; }
            b.append(']');
        } else if (o instanceof String x) {
            b.append('"');
            for (char c : x.toCharArray()) {
                if (c == '"' || c == '\\') b.append('\\').append(c);
                else if (c < 32) b.append(String.format("\\u%04x", (int) c));
                else b.append(c);
            }
            b.append('"');
        } else b.append(o);
    }
}
