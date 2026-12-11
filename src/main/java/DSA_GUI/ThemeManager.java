package DSA_GUI;

import javafx.scene.Scene;

import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Applies theme.css and the admin-selected primary colour to every scene. */
public final class ThemeManager {

    public static final double DEFAULT_WIDTH = 1100;
    public static final double DEFAULT_HEIGHT = 700;
    public static final double MIN_WIDTH = 980;
    public static final double MIN_HEIGHT = 640;

    public enum Palette {
        APPLE_GREEN("Apple Green", "#6FAF1F"),
        MARINE_BLUE("Marine Blue", "#0B5FA5"),
        PASTEL_RED("Pastel Red", "#FF6961");

        private final String label;
        private final String hex;

        Palette(String label, String hex) {
            this.label = label;
            this.hex = hex;
        }

        public String getLabel() { return label; }
        public String getHex() { return hex; }
    }

    private static final Path THEME_FILE =
            Paths.get(System.getProperty("user.home"), ".busroutesystem", "theme.txt");

    private static Palette current = Palette.APPLE_GREEN;

    private ThemeManager() { }

    /** Reads the saved palette; falls back to Apple Green. Call once at startup. */
    public static void load() {
        try {
            if (Files.exists(THEME_FILE)) {
                current = Palette.valueOf(Files.readString(THEME_FILE, StandardCharsets.UTF_8).trim());
            }
        } catch (IOException | IllegalArgumentException e) {
            current = Palette.APPLE_GREEN;
        }
    }

    public static Palette getPalette() { return current; }

    public static void setPalette(Palette palette) {
        current = palette;
        try {
            Files.createDirectories(THEME_FILE.getParent());
            Files.writeString(THEME_FILE, palette.name(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Warning: could not save theme (" + e.getMessage() + ").");
        }
    }

    /** Attaches the stylesheet and sets the primary colour on the scene root. */
    public static void apply(Scene scene) {
        URL css = ThemeManager.class.getResource("theme.css");
        if (css != null) {
            scene.getStylesheets().setAll(css.toExternalForm());
        }
        if (scene.getRoot() != null) {
            scene.getRoot().setStyle("-fx-primary: " + current.getHex() + ";");
        }
    }
}
