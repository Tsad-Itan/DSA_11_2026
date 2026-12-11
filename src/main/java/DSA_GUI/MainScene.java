package DSA_GUI;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainScene extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        RouteService.initialize();
        ThemeManager.load();
        Parent root = FXMLLoader.load(getClass().getResource("RegistrationModule.fxml"));
        Scene scene = new Scene(root, ThemeManager.DEFAULT_WIDTH, ThemeManager.DEFAULT_HEIGHT);
        ThemeManager.apply(scene);
        stage.setTitle("BUS ROUTE & FARE MANAGEMENT SOFTWARE");
        stage.setMinWidth(ThemeManager.MIN_WIDTH);
        stage.setMinHeight(ThemeManager.MIN_HEIGHT);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }
}
