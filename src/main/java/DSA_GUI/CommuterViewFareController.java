package DSA_GUI;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.io.IOException;

/**
 * Controller for CommuterViewFare.fxml. Read-only display of the same
 * fare rule RouteService.calculateFare() actually uses — if the Admin
 * changes it via Edit Fare, this screen shows the new numbers the next
 * time it's opened (Data Synchronization requirement).
 */
public class CommuterViewFareController {

    @FXML private Label lblBaseFare;
    @FXML private Label lblBaseDistance;
    @FXML private Label lblRatePerKm;

    @FXML
    private void initialize() {
        lblBaseFare.setText(String.format("PHP %.2f", RouteService.getBaseFare()));
        lblBaseDistance.setText(String.format("%.2f km", RouteService.getBaseDistanceKm()));
        lblRatePerKm.setText(String.format("PHP %.2f/km", RouteService.getRatePerKm()));
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try {
            SceneNavigator.goTo(event, "CommuterDashboard.fxml", "Commuter Dashboard");
        } catch (IOException ignored) {
            // Nothing else to show the user here if navigation itself fails.
        }
    }
}