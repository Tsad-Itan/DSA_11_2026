package DSA_GUI;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.io.IOException;

/** Lets the admin pick the system-wide primary colour. Applied instantly and saved. */
public class AdminAppearanceController {

    @FXML private Button btnThemeGreen;
    @FXML private Button btnThemeBlue;
    @FXML private Button btnThemeRed;
    @FXML private Label lblCurrent;
    @FXML private Label lblStatus;

    @FXML
    private void initialize() {
        markSelected();
    }

    @FXML private void handleThemeGreen(ActionEvent e) { choose(e, ThemeManager.Palette.APPLE_GREEN); }
    @FXML private void handleThemeBlue(ActionEvent e) { choose(e, ThemeManager.Palette.MARINE_BLUE); }
    @FXML private void handleThemeRed(ActionEvent e) { choose(e, ThemeManager.Palette.PASTEL_RED); }

    private void choose(ActionEvent event, ThemeManager.Palette palette) {
        ThemeManager.setPalette(palette);
        ThemeManager.apply(((Node) event.getSource()).getScene());
        markSelected();
        lblStatus.setStyle("-fx-text-fill: #1b7a1b;");
        lblStatus.setText(palette.getLabel() + " applied to the whole system.");
    }

    private void markSelected() {
        mark(btnThemeGreen, ThemeManager.Palette.APPLE_GREEN);
        mark(btnThemeBlue, ThemeManager.Palette.MARINE_BLUE);
        mark(btnThemeRed, ThemeManager.Palette.PASTEL_RED);
        lblCurrent.setText(ThemeManager.getPalette().getLabel());
    }

    private void mark(Button b, ThemeManager.Palette p) {
        b.getStyleClass().remove("swatch-selected");
        if (ThemeManager.getPalette() == p) {
            b.getStyleClass().add("swatch-selected");
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try {
            SceneNavigator.goTo(event, "AdminDashboard.fxml", "Admin Dashboard");
        } catch (IOException ignored) {
        }
    }
}
