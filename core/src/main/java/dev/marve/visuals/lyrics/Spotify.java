package dev.marve.visuals.lyrics;

import dev.marve.visuals.api.Platform;
import dev.marve.visuals.util.Clock;
import dev.marve.visuals.util.Json;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.time.Duration;
import java.util.*;

public final class Spotify {
    public record Track(String id, String title, String artist, long durationMs) {}
    public record Playback(Track track, boolean playing, long progressMs) {}

    private static final String REDIRECT = "http://127.0.0.1:8888/callback";
    private static final String SCOPE = "user-read-currently-playing user-read-playback-state";
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();

    private final Platform pf;
    private final Path file;
    private String clientId = "", refresh = "", access = "";
    private long expiresAt;
    private volatile Track track;
    private volatile boolean playing;
    private volatile long basePos, baseNs;
    private volatile String status = "Nicht verbunden";
    private volatile boolean running;
    private Thread thread;

    public Spotify(Platform pf) {
        this.pf = pf;
        file = pf.configDir().resolve("marve-visuals").resolve("spotify.json");
        try {
            if (Files.exists(file)) {
                Map<String, Object> o = Json.obj(Json.parse(Files.readString(file)));
                if (o != null) { clientId = Json.str(o.get("clientId"), ""); refresh = Json.str(o.get("refresh"), ""); }
            }
        } catch (Exception e) { pf.log("spotify.json: " + e); }
    }
    public Track track() { return track; }
    public boolean isPlaying() { return playing; }
    public String status() { return status; }
    public long positionMs() { return playing ? basePos + (Clock.nanos() - baseNs) / 1_000_000L : basePos; }
    public void inject(Track t, boolean isPlaying, long posMs) { track = t; playing = isPlaying; basePos = posMs; baseNs = Clock.nanos(); }

    public synchronized void setClientId(String id) { clientId = id.trim(); save(); }
    private synchronized void save() {
        try {
            Files.createDirectories(file.getParent());
            Map<String, Object> o = new LinkedHashMap<>(); o.put("clientId", clientId); o.put("refresh", refresh);
            Files.writeString(file, Json.write(o));
        } catch (IOException e) { pf.log("spotify.json speichern: " + e); }
    }
    public synchronized void start() {
        if (running) return;
        running = true;
        thread = new Thread(this::loop, "Marve-Spotify");
        thread.setDaemon(true); thread.start();
    }
    public void stop() { running = false; if (thread != null) thread.interrupt(); }

    private void loop() {
        while (running) {
            long sleep = 2500;
            try {
                if (refresh.isEmpty()) { status = clientId.isEmpty() ? "Client-ID fehlt (/marve spotify id <ID>)" : "Login nötig (/marve spotify login)"; sleep = 1500; }
                else { ensureToken(); sleep = poll(); }
            } catch (InterruptedException e) { return; }
            catch (Exception e) { status = "Fehler: " + e.getMessage(); sleep = 5000; }
            try { Thread.sleep(sleep); } catch (InterruptedException e) { return; }
        }
    }
    private long poll() throws Exception {
        long t0 = Clock.nanos();
        HttpResponse<String> r = HTTP.send(HttpRequest.newBuilder(URI.create("https://api.spotify.com/v1/me/player/currently-playing"))
            .timeout(Duration.ofSeconds(8)).header("Authorization", "Bearer " + access).GET().build(), HttpResponse.BodyHandlers.ofString());
        long mid = (t0 + Clock.nanos()) / 2;
        switch (r.statusCode()) {
            case 200: break;
            case 204: playing = false; status = "Nichts läuft"; return 3000;
            case 401: expiresAt = 0; return 300;
            case 429: return r.headers().firstValue("Retry-After").map(x -> Long.parseLong(x.trim()) * 1000).orElse(5000L);
            default: status = "HTTP " + r.statusCode(); return 5000;
        }
        Playback pb = parsePlayback(r.body());
        if (pb == null) { playing = false; status = "Kein Song (Werbung/Podcast)"; return 3000; }
        boolean changed = track == null || !track.id().equals(pb.track().id()) || playing != pb.playing();
        if (changed || Math.abs(positionMs() - pb.progressMs()) > 350) { basePos = pb.progressMs(); baseNs = mid; }
        track = pb.track(); playing = pb.playing(); status = playing ? "Verbunden" : "Pausiert";
        return 2000;
    }
    public static Playback parsePlayback(String body) {
        Map<String, Object> o = Json.obj(Json.parse(body));
        if (o == null || !"track".equals(o.get("currently_playing_type"))) return null;
        Map<String, Object> it = Json.obj(o.get("item"));
        if (it == null || !(it.get("id") instanceof String id)) return null;
        String artist = "";
        if (it.get("artists") instanceof List<?> l && !l.isEmpty() && Json.obj(l.get(0)) != null) artist = Json.str(Json.obj(l.get(0)).get("name"), "");
        Track t = new Track(id, Json.str(it.get("name"), ""), artist, (long) Json.num(it.get("duration_ms"), 0));
        return new Playback(t, Boolean.TRUE.equals(o.get("is_playing")), (long) Json.num(o.get("progress_ms"), 0));
    }
    private void ensureToken() throws Exception {
        if (access.isEmpty() || System.currentTimeMillis() > expiresAt - 30_000)
            token(Map.of("grant_type", "refresh_token", "refresh_token", refresh, "client_id", clientId));
    }
    private void token(Map<String, String> form) throws Exception {
        HttpResponse<String> r = HTTP.send(HttpRequest.newBuilder(URI.create("https://accounts.spotify.com/api/token")).timeout(Duration.ofSeconds(10))
            .header("Content-Type", "application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(encode(form))).build(), HttpResponse.BodyHandlers.ofString());
        Map<String, Object> o = Json.obj(Json.parse(r.body()));
        Object at = o == null ? null : o.get("access_token");
        if (r.statusCode() != 200 || !(at instanceof String)) throw new IOException("Token-Anfrage: HTTP " + r.statusCode());
        access = (String) at;
        expiresAt = System.currentTimeMillis() + (long) Json.num(o.get("expires_in"), 3600) * 1000;
        if (o.get("refresh_token") instanceof String rt && !rt.isEmpty()) { refresh = rt; save(); }
    }
    public void login() {
        if (clientId.isEmpty()) { pf.chat("Erst /marve spotify id <Client-ID> setzen."); return; }
        try {
            SecureRandom rnd = new SecureRandom();
            byte[] vb = new byte[64]; rnd.nextBytes(vb);
            byte[] sb = new byte[12]; rnd.nextBytes(sb);
            String verifier = b64(vb), state = b64(sb);
            String challenge = b64(MessageDigest.getInstance("SHA-256").digest(verifier.getBytes(StandardCharsets.US_ASCII)));
            ServerSocket ss = new ServerSocket(8888, 4, InetAddress.getByName("127.0.0.1"));
            ss.setSoTimeout(180_000);
            Thread t = new Thread(() -> awaitCallback(ss, verifier, state), "Marve-SpotifyAuth");
            t.setDaemon(true); t.start();
            Map<String, String> q = new LinkedHashMap<>();
            q.put("client_id", clientId); q.put("response_type", "code"); q.put("redirect_uri", REDIRECT);
            q.put("code_challenge_method", "S256"); q.put("code_challenge", challenge); q.put("scope", SCOPE); q.put("state", state);
            pf.chat("Browser öffnet sich für den Spotify-Login …");
            pf.openUrl("https://accounts.spotify.com/authorize?" + encode(q));
        } catch (Exception e) { pf.chat("Spotify-Login konnte nicht gestartet werden: " + e.getMessage()); }
    }
    private void awaitCallback(ServerSocket ss, String verifier, String state) {
        try (ss) {
            String code = null;
            for (int i = 0; i < 6 && code == null; i++) {
                try (Socket s = ss.accept()) {
                    String req = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8)).readLine();
                    if (req == null || !req.contains("code=") && !req.contains("error=")) continue;
                    String html = "<html><body style='background:#0b0b10;color:#e8e6f0;font-family:sans-serif;text-align:center;padding-top:20vh'><h2>Marve Visuals verbunden</h2><p>Du kannst dieses Fenster schließen.</p></body></html>";
                    byte[] body = html.getBytes(StandardCharsets.UTF_8);
                    OutputStream os = s.getOutputStream();
                    os.write(("HTTP/1.1 200 OK\r\nContent-Type: text/html; charset=utf-8\r\nContent-Length: " + body.length + "\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.UTF_8));
                    os.write(body); os.flush();
                    if (state.equals(param(req, "state"))) code = param(req, "code");
                    if (code == null) throw new IOException("Login abgebrochen");
                }
            }
            if (code == null) throw new IOException("Zeitüberschreitung");
            token(Map.of("client_id", clientId, "grant_type", "authorization_code", "code", code, "redirect_uri", REDIRECT, "code_verifier", verifier));
            save();
            status = "Verbunden";
            pf.chat("Spotify verbunden.");
        } catch (Exception e) { pf.chat("Spotify-Login fehlgeschlagen: " + e.getMessage()); }
    }
    static String param(String reqLine, String key) {
        int q = reqLine.indexOf('?'), sp = reqLine.indexOf(' ', q + 1);
        if (q < 0 || sp < 0) return null;
        for (String kv : reqLine.substring(q + 1, sp).split("&")) {
            String[] p = kv.split("=", 2);
            if (p[0].equals(key) && p.length == 2) return URLDecoder.decode(p[1], StandardCharsets.UTF_8);
        }
        return null;
    }
    private static String b64(byte[] b) { return Base64.getUrlEncoder().withoutPadding().encodeToString(b); }
    private static String encode(Map<String, String> m) {
        StringBuilder b = new StringBuilder();
        for (Map.Entry<String, String> e : m.entrySet()) {
            if (b.length() > 0) b.append('&');
            b.append(URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8)).append('=').append(URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8));
        }
        return b.toString();
    }
}
