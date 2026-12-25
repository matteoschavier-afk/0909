package dev.marve.visuals.lyrics;

import dev.marve.visuals.util.Json;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;

public final class LrcLib {
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
    private LrcLib() {}
    public static List<Lrc.Line> fetch(String title, String artist, long durationMs) {
        try {
            Object r = get("https://lrclib.net/api/get?track_name=" + enc(title) + "&artist_name=" + enc(artist) + "&duration=" + durationMs / 1000);
            String synced = synced(Json.obj(r));
            if (synced == null) {
                Object s = get("https://lrclib.net/api/search?q=" + enc(artist + " " + title));
                if (s instanceof List<?> l) for (Object e : l) { synced = synced(Json.obj(e)); if (synced != null) break; }
            }
            return synced == null ? List.of() : Lrc.parse(synced);
        } catch (Exception e) { return List.of(); }
    }
    private static String synced(Map<String, Object> o) { return o != null && o.get("syncedLyrics") instanceof String s && !s.isBlank() ? s : null; }
    private static String enc(String s) { return URLEncoder.encode(s, StandardCharsets.UTF_8); }
    private static Object get(String url) throws Exception {
        HttpResponse<String> r = HTTP.send(HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10))
            .header("User-Agent", "MarveVisuals/0.1").GET().build(), HttpResponse.BodyHandlers.ofString());
        return r.statusCode() == 200 ? Json.parse(r.body()) : null;
    }
}
