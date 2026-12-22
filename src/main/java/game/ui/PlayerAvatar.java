package game.ui;

import game.db.Db;
import game.engine.career.Rank;
import javafx.scene.image.Image;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Resolves and stores the detective's profile portrait. Values kept in profile.avatar:
 * <ul>
 *   <li>{@code ""} - follow the current career rank portrait (legacy saves and auto mode)</li>
 *   <li>one of the default asset paths in {@link #DEFAULTS} - a portrait the player picked</li>
 *   <li>{@code "custom:data:image/png;base64,..."} - the latest uploaded square crop stored inside the save</li>
 *   <li>{@code "custom:<file>.png"} - a legacy upload from an older save (read only)</li>
 * </ul>
 */
public final class PlayerAvatar {
    public static final String CUSTOM_PREFIX = "custom:";
    public static final long MAX_UPLOAD_BYTES = 15L * 1024 * 1024;
    public static final int MAX_DIMENSION = 6000;
    /** Size of the saved square portrait for custom uploads. */
    public static final int CUSTOM_SIZE = 256;
    private static final String DATA_PNG = "data:image/png;base64,";
    private static final String[] EXTENSIONS = {"png", "jpg", "jpeg", "gif", "bmp"};
    private static final Map<String, Image> CUSTOM_CACHE = new HashMap<>();
    private static volatile String latestUpload;

    /** The four default portraits the player can choose without uploading an image: {asset path, label}. */
    public static final String[][] DEFAULTS = {
            {Rank.ROOKIE.avatarAsset, "Rookie"},
            {Rank.DETECTIVE.avatarAsset, "Detective"},
            {Rank.SENIOR_DETECTIVE.avatarAsset, "Senior Detective"},
            {Rank.SERGEANT.avatarAsset, "Sergeant"},
    };

    /** A local image that was read and is ready to be cropped in the crop dialog. */
    public record Upload(BufferedImage image, Image fx) { }

    private PlayerAvatar() { }

    public static boolean isCustom(String value) {
        return value != null && value.startsWith(CUSTOM_PREFIX);
    }

    public static boolean isDefault(String value) {
        if (value == null) return false;
        for (String[] d : DEFAULTS) if (d[0].equals(value)) return true;
        return false;
    }

    /** Rank a default portrait belongs to, or null when the value is not a rank portrait. */
    public static Rank rankOfDefault(String value) {
        if (value == null) return null;
        for (Rank r : Rank.values()) if (value.equals(r.avatarAsset)) return r;
        return null;
    }

    /** The value that is actually shown: a valid custom upload, a default pick, or the current rank portrait. */
    public static String effective(String value, Rank rank) {
        Rank r = rank == null ? Rank.ROOKIE : rank;
        if (isCustom(value)) {
            if (resolveCustom(value) != null) return value;
        } else if (isDefault(value)) {
            return value;
        }
        return r.avatarAsset;
    }

    /** Image for a stored avatar value. Falls back to the rank portrait if the custom image cannot be read. */
    public static Image resolve(String value, Rank rank) {
        Rank r = rank == null ? Rank.ROOKIE : rank;
        if (isCustom(value)) {
            Image custom = resolveCustom(value);
            if (custom != null) return custom;
        } else if (isDefault(value) && Fx.exists(value)) {
            return Fx.img(value);
        }
        return Fx.exists(r.avatarAsset) ? Fx.img(r.avatarAsset) : null;
    }

    /** Short description of the current choice, shown under the first-run portrait picker. */
    public static String describe(String value, Rank rank) {
        if (isCustom(value)) {
            if (resolveCustom(value) != null) return "Uploaded photo";
        } else if (isDefault(value)) {
            for (String[] d : DEFAULTS) if (d[0].equals(value)) return "Default portrait — " + d[1];
        }
        Rank r = rank == null ? Rank.ROOKIE : rank;
        return "Rank portrait — follows your rank (" + r.displayName + ")";
    }

    /** The latest uploaded photo value available in this session, or null when no upload exists. */
    public static String latestUpload() {
        String v = latestUpload;
        return v != null && resolveCustom(v) != null ? v : null;
    }

    /** Remembers a custom photo loaded from the save so it also appears in the upload slot. */
    public static void rememberLatest(String value) {
        if (isCustom(value) && resolveCustom(value) != null) latestUpload = value;
    }

    /** Legacy folder that held old-version uploads (read only; new uploads never write here). */
    public static Path avatarDir() {
        Path data = Db.dataDir();
        return data == null ? null : data.resolve("profile");
    }

    /**
     * Reads and validates a local image chosen by the player. Throws IOException with a short,
     * player-friendly message when the file cannot be used.
     */
    public static Upload loadUpload(File source) throws IOException {
        if (source == null || !source.isFile()) throw new IOException("Please choose an image file.");
        if (source.length() > MAX_UPLOAD_BYTES) throw new IOException("Image is too large (max 15 MB).");
        if (extension(source.getName()) == null) throw new IOException("Please choose a PNG, JPG, GIF or BMP image.");
        BufferedImage read;
        try {
            read = ImageIO.read(source);
        } catch (Exception e) {
            read = null;
        }
        if (read == null || read.getWidth() <= 0 || read.getHeight() <= 0) {
            throw new IOException("That file could not be read as an image.");
        }
        int w = read.getWidth(), h = read.getHeight();
        if (w > MAX_DIMENSION || h > MAX_DIMENSION) {
            throw new IOException("Image is too large (max " + MAX_DIMENSION + " px per side).");
        }
        BufferedImage argb = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = argb.createGraphics();
        g.drawImage(read, 0, 0, null);
        g.dispose();
        int[] pixels = argb.getRGB(0, 0, w, h, null, 0, w);
        WritableImage fx = new WritableImage(w, h);
        fx.getPixelWriter().setPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), pixels, 0, w);
        return new Upload(argb, fx);
    }

    /**
     * Encodes a cropped square portrait as a PNG value kept inside the profile save. Nothing is
     * written to the profile folder.
     */
    public static String encodeCustomPng(BufferedImage image) throws IOException {
        if (image == null) throw new IOException("There is no image to use.");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            if (!ImageIO.write(image, "png", out)) throw new IOException("PNG writer is not available.");
        } catch (IOException e) {
            throw new IOException("That image could not be used.");
        }
        String value = CUSTOM_PREFIX + DATA_PNG + Base64.getEncoder().encodeToString(out.toByteArray());
        latestUpload = value;
        return value;
    }

    /** Clears a cached custom portrait; legacy profile-folder files are deleted when replaced. */
    public static void deleteCustom(String value) {
        if (!isCustom(value)) return;
        synchronized (CUSTOM_CACHE) { CUSTOM_CACHE.remove(value); }
        if (value.substring(CUSTOM_PREFIX.length()).trim().startsWith("data:")) return;
        Path f = customFile(value);
        if (f == null) return;
        try { Files.deleteIfExists(f); } catch (Exception ignored) { }
    }

    private static Image resolveCustom(String value) {
        if (!isCustom(value)) return null;
        synchronized (CUSTOM_CACHE) {
            Image cached = CUSTOM_CACHE.get(value);
            if (cached != null) return cached;
        }
        Image img = null;
        String body = value.substring(CUSTOM_PREFIX.length()).trim();
        if (body.startsWith(DATA_PNG)) {
            try {
                byte[] png = Base64.getDecoder().decode(body.substring(DATA_PNG.length()));
                try (ByteArrayInputStream in = new ByteArrayInputStream(png)) {
                    Image decoded = new Image(in);
                    if (!decoded.isError() && decoded.getWidth() > 0 && decoded.getHeight() > 0) img = decoded;
                }
            } catch (Exception ignored) { }
        } else {
            Path f = customFile(value);
            if (f != null && Files.isRegularFile(f)) img = loadFile(f);
        }
        if (img != null) synchronized (CUSTOM_CACHE) { CUSTOM_CACHE.put(value, img); }
        return img;
    }

    private static Path customFile(String value) {
        if (!isCustom(value)) return null;
        String name = value.substring(CUSTOM_PREFIX.length()).trim();
        if (name.isEmpty() || name.startsWith("data:")) return null;
        try {
            Path dir = avatarDir();
            if (dir == null) return null;
            String base = Path.of(name).getFileName().toString();
            if (base.isEmpty() || base.equals(".") || base.equals("..")) return null;
            Path p = dir.resolve(base).normalize();
            return p.startsWith(dir.normalize()) ? p : null;
        } catch (Exception e) {
            return null;
        }
    }

    private static Image loadFile(Path file) {
        try {
            Path abs = file.toAbsolutePath().normalize();
            Image img = new Image(abs.toUri().toString(), false);
            return !img.isError() && img.getWidth() > 0 && img.getHeight() > 0 ? img : null;
        } catch (Exception e) {
            return null;
        }
    }

    private static String extension(String fileName) {
        int dot = fileName == null ? -1 : fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) return null;
        String ext = fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
        for (String allowed : EXTENSIONS) if (allowed.equals(ext)) return ext;
        return null;
    }
}
