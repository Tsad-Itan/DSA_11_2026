package DSA_GUI;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.IOException;

/**
 * Controller for AdminAddRoute.fxml. Calls RouteService.addRoute(),
 * which is the original addRoute(Scanner)'s duplicate-check + put()
 * logic unchanged.
 */
public class AdminAddRouteController {

    @FXML private TextField txtRouteName;
    @FXML private Label lblStatus;

    @FXML
    private void handleAdd(ActionEvent event) {
        try {
            RouteService.addRoute(txtRouteName.getText());
            lblStatus.setStyle("-fx-text-fill: #1b7a1b;");
            lblStatus.setText("Route added successfully.");
            txtRouteName.clear();
        } catch (RouteService.ServiceException e) {
            lblStatus.setStyle("-fx-text-fill: #b00020;");
            lblStatus.setText(e.getMessage());
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try {
            SceneNavigator.goTo(event, "AdminDashboard.fxml", "Admin Dashboard");
        } catch (IOException e) {
            lblStatus.setText("Could not return to the Admin Dashboard.");
        }
    }
}