package DSA_GUI;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Shared scene-switching helper. Every screen change goes through here so the
 * stylesheet and the primary colour are applied and the window size is kept.
 */
public class SceneNavigator {

    public static void goTo(ActionEvent event, String fxmlPath, String title) throws IOException {
        Parent root = FXMLLoader.load(SceneNavigator.class.getResource(fxmlPath));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        show(stage, root, title);
    }

    public static void show(Stage stage, Parent root, String title) {
        Scene current = stage.getScene();
        double w = current != null ? current.getWidth() : ThemeManager.DEFAULT_WIDTH;
        double h = current != null ? current.getHeight() : ThemeManager.DEFAULT_HEIGHT;
        Scene scene = new Scene(root, w, h);
        ThemeManager.apply(scene);
        stage.setScene(scene);
        stage.setTitle(title);
        stage.show();
    }
}
