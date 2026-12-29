package game.ui;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/** Sound effects (cached once) + one looping background track. Files live in resources/audio/*.wav */
public final class Audio {
    private static final Pattern SAFE = Pattern.compile("[a-z0-9_-]+");
    private final Map<String, AudioClip> clips = new HashMap<>();
    private final Map<String, String> uris = new HashMap<>();
    private MediaPlayer music;
    private String musicName = "";
    private String lastSfxName = "";
    private long lastSfxAt;
    private double master = 0.8, musicVol = 0.5, sfxVol = 0.7;

    public void setVolumes(double m, double mu, double s) {
        master = clamp(m);
        musicVol = clamp(mu);
        sfxVol = clamp(s);
        if (music != null) music.setVolume(master * musicVol * trackGain(musicName));
    }

    /** Per-track loudness trim: the rain loop is much louder than the other music; Case 1 ambience gets a small boost. */
    private static double trackGain(String name) {
        if ("train_rain".equals(name)) return 0.4;
        if ("case1_ambient".equals(name)) return 1.2;   // ~+1.6 dB, just a touch louder
        if ("deduction_board".equals(name)) return 0.62; // full-band loop: sits level with the Case 1 ambience
        if ("kaung_confession".equals(name)) return 0.74;
        if ("case_closed".equals(name)) return 0.76;
        return 1.0;
    }

    /** Per-sound trim: the tiny UI click needs a little extra presence over background music. */
    private static double sfxGain(String name) {
        if ("click".equals(name)) return 1.6;
        if ("phone_ring".equals(name)) return 1.35;
        if ("phone_pickup".equals(name)) return 1.25;
        return 1.0;
    }

    /** Load and cache clips ahead of time so the first click on the main menu has no load delay. */
    public void preload(String... names) {
        if (names == null) return;
        for (String name : names) {
            try {
                if (name == null || !SAFE.matcher(name).matches() || clips.containsKey(name)) continue;
                String uri = uri(name);
                if (uri == null) continue;
                clips.put(name, new AudioClip(uri));
            } catch (Throwable t) {
                System.err.println("[Audio] " + t);
            }
        }
    }

    public void sfx(String name) {
        try {
            if (name == null || !SAFE.matcher(name).matches()) return;
            long now = System.nanoTime();
            // A door click in some scenes already plays "creak" before the room transition adds its own;
            // suppress an identical retrigger within a few frames so the effect never doubles.
            if (name.equals(lastSfxName) && now - lastSfxAt < 180_000_000L) return;
            lastSfxName = name;
            lastSfxAt = now;
            AudioClip clip = clips.get(name);
            if (clip == null) {
                String uri = uri(name);
                if (uri == null) return;
                clip = new AudioClip(uri);
                clips.put(name, clip);
            }
            clip.play(clamp(master * sfxVol * sfxGain(name)));
        } catch (Throwable t) {
            System.err.println("[Audio] " + t);
        }
    }

    public void playMusic(String name) {
        try {
            if (name == null || !SAFE.matcher(name).matches()) return;
            if (name.equals(musicName) && music != null) return;
            stopMusic();
            String uri = uri(name);
            if (uri == null) return;
            music = new MediaPlayer(new Media(uri));
            music.setCycleCount(MediaPlayer.INDEFINITE);
            music.setVolume(master * musicVol * trackGain(name));
            music.play();
            musicName = name;
        } catch (Throwable t) {
            System.err.println("[Audio] " + t);
        }
    }

    public void stopMusic() {
        if (music != null) {
            music.stop();
            music.dispose();
            music = null;
        }
        musicName = "";
    }

    /** Stop a specific cached sound effect (e.g. a ringing phone) without touching other audio. */
    public void stopSfx(String name) {
        try {
            if (name == null || !SAFE.matcher(name).matches()) return;
            AudioClip clip = clips.get(name);
            if (clip != null) clip.stop();
            if (name.equals(lastSfxName)) { lastSfxName = ""; lastSfxAt = 0; }
        } catch (Throwable t) {
            System.err.println("[Audio] " + t);
        }
    }

    public void shutdown() {
        stopMusic();
    }
    private static final String[] EXTS = {".wav", ".mp3", ".m4a"};

    private String uri(String name) {
        String cached = uris.get(name);
        if (cached != null) return cached;
        for (String ext : EXTS) {
            try {
                URL u = Audio.class.getResource("/audio/" + name + ext);
                if (u == null) continue;
                String result;
                if ("file".equals(u.getProtocol())) {
                    result = u.toExternalForm();
                } else {                                   // running from a jar
                    Path tmp = Files.createTempFile("bj-" + name + "-", ext);
                    tmp.toFile().deleteOnExit();
                    try (InputStream in = u.openStream()) {
                        Files.copy(in, tmp, StandardCopyOption.REPLACE_EXISTING);
                    }
                    result = tmp.toUri().toString();
                }
                uris.put(name, result);
                return result;
            } catch (Exception e) {
                System.err.println("[Audio] " + e);
            }
        }
        return null;
    }

    private static double clamp(double v) {
        return Math.max(0, Math.min(1, v));
    }
}
