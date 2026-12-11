package DSA_GUI;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

import java.io.IOException;
import java.util.Optional;

/**
 * Controller for AdminDeleteRoute.fxml. The original deleteRoute(Scanner)
 * asked "Are you sure? (Y/N)" on the console — that becomes a JavaFX
 * CONFIRMATION Alert here. The removal itself, RouteService.deleteRoute(),
 * is the original's routeStops.remove() + saveRoutesToFile(), unchanged.
 */
public class AdminDeleteRouteController {

    @FXML private ComboBox<String> cmbRoute;
    @FXML private Label lblStatus;

    @FXML
    private void initialize() {
        cmbRoute.getItems().setAll(RouteService.getRouteNames());
    }

    @FXML
    private void handleDelete(ActionEvent event) {
        String routeName = cmbRoute.getValue();
        if (routeName == null) {
            lblStatus.setStyle("-fx-text-fill: #b00020;");
            lblStatus.setText("Please select a route first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete '" + routeName + "' and all of its stops?", ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.YES) {
            try {
                RouteService.deleteRoute(routeName);
                lblStatus.setStyle("-fx-text-fill: #1b7a1b;");
                lblStatus.setText("Route deleted.");
                cmbRoute.getItems().setAll(RouteService.getRouteNames());
                cmbRoute.setValue(null);
            } catch (RouteService.ServiceException e) {
                lblStatus.setStyle("-fx-text-fill: #b00020;");
                lblStatus.setText(e.getMessage());
            }
        } else {
            lblStatus.setStyle("-fx-text-fill: #444444;");
            lblStatus.setText("Deletion cancelled.");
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