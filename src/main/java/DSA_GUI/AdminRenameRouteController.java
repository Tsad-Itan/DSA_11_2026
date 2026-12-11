package DSA_GUI;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.IOException;

/**
 * Controller for AdminRenameRoute.fxml. Calls RouteService.renameRoute(),
 * which is the original editRoute(Scanner)'s remove-then-put key swap
 * unchanged.
 */
public class AdminRenameRouteController {

    @FXML private ComboBox<String> cmbRoute;
    @FXML private TextField txtNewName;
    @FXML private Label lblStatus;

    @FXML
    private void initialize() {
        cmbRoute.getItems().setAll(RouteService.getRouteNames());
    }

    @FXML
    private void handleRename(ActionEvent event) {
        String oldName = cmbRoute.getValue();
        if (oldName == null) {
            lblStatus.setStyle("-fx-text-fill: #b00020;");
            lblStatus.setText("Please select a route first.");
            return;
        }

        try {
            RouteService.renameRoute(oldName, txtNewName.getText());
            lblStatus.setStyle("-fx-text-fill: #1b7a1b;");
            lblStatus.setText("Route renamed successfully.");
            cmbRoute.getItems().setAll(RouteService.getRouteNames());
            cmbRoute.setValue(null);
            txtNewName.clear();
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