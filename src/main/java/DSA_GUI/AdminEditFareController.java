package DSA_GUI;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.IOException;

/**
 * Controller for AdminEditFare.fxml.
 *
 * IMPORTANT NOTE ON SCOPE: the original BusRouteSystem.java has no
 * per-route fare and no "edit fare" feature at all — BASE_FARE,
 * BASE_DISTANCE_KM, and RATE_PER_KM were `private static final`
 * constants applied uniformly by calculateFare(). This screen is new
 * functionality required to support the "Edit Fare" button already
 * present in the provided AdminDashboard.fxml mockup. The formula in
 * calculateFare() itself is completely unchanged — only these three
 * numbers become editable, through RouteService.setFareRule().
 */
public class AdminEditFareController {

    @FXML private TextField txtBaseFare;
    @FXML private TextField txtBaseDistance;
    @FXML private TextField txtRatePerKm;
    @FXML private Label lblStatus;

    @FXML
    private void initialize() {
        txtBaseFare.setText(String.valueOf(RouteService.getBaseFare()));
        txtBaseDistance.setText(String.valueOf(RouteService.getBaseDistanceKm()));
        txtRatePerKm.setText(String.valueOf(RouteService.getRatePerKm()));
    }

    @FXML
    private void handleSave(ActionEvent event) {
        try {
            double baseFare = Double.parseDouble(txtBaseFare.getText().trim());
            double baseDistance = Double.parseDouble(txtBaseDistance.getText().trim());
            double ratePerKm = Double.parseDouble(txtRatePerKm.getText().trim());

            RouteService.setFareRule(baseFare, baseDistance, ratePerKm);

            lblStatus.setStyle("-fx-text-fill: #1b7a1b;");
            lblStatus.setText("Fare rule updated.");
        } catch (NumberFormatException e) {
            lblStatus.setStyle("-fx-text-fill: #b00020;");
            lblStatus.setText("Please enter valid numbers for all three fields.");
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