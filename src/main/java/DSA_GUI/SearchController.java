package DSA_GUI;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

import java.io.IOException;
import java.util.List;

/**
 * Controller for SearchModule.fxml. This reproduces
 * BusRouteSystem.searchRoute(Scanner) exactly:
 *   1. pick a route
 *   2. pick a starting point (every stop except the last one)
 *   3. pick a drop-off point (every stop AFTER the chosen start)
 *   4. cumulative distance traversal + conditional fare computation
 *
 * The only thing that changed is the selection mechanism: three
 * ComboBoxes instead of three numbered console menus. The index math
 * is identical to the original method (see comments below).
 */
public class SearchController {

    @FXML private ComboBox<String> cmbRoute;
    @FXML private ComboBox<String> cmbStart;
    @FXML private ComboBox<String> cmbDropOff;

    @FXML private Label SearchedRoute;
    @FXML private Label SearchedBoard;
    @FXML private Label SearchedDrop;
    @FXML private Label TraveledDistance;
    @FXML private Label EstimatedFare;

    @FXML
    private void initialize() {
        cmbRoute.getItems().setAll(RouteService.getRouteNames());
    }

    @FXML
    private void handleRouteSelected(ActionEvent event) {
        cmbStart.getItems().clear();
        cmbDropOff.getItems().clear();
        clearResults();

        String routeName = cmbRoute.getValue();
        if (routeName == null) {
            return;
        }

        List<RouteService.Stop> stops = RouteService.getStops(routeName);

        // Same guard as the original: "This route only has X stop(s)...".
        if (stops == null || stops.size() < 2) {
            showWarning("This route only has " + (stops == null ? 0 : stops.size())
                    + " stop(s). At least 2 stops are needed to search a trip.");
            return;
        }

        // Same rule as the original: the LAST stop can never be a
        // starting point. subList(0, size - 1) keeps the same absolute
        // indices as the full list (0..size-2), so the ComboBox's
        // selected index can be used directly as startIndex later.
        for (int i = 0; i < stops.size() - 1; i++) {
            cmbStart.getItems().add(stops.get(i).getName());
        }
    }

    @FXML
    private void handleStartSelected(ActionEvent event) {
        cmbDropOff.getItems().clear();
        clearResults();

        String routeName = cmbRoute.getValue();
        int startIndex = cmbStart.getSelectionModel().getSelectedIndex();
        if (routeName == null || startIndex < 0) {
            return;
        }

        List<RouteService.Stop> stops = RouteService.getStops(routeName);

        // Same rule as the original: only stops AFTER the chosen
        // starting point are valid drop-offs.
        for (int i = startIndex + 1; i < stops.size(); i++) {
            cmbDropOff.getItems().add(stops.get(i).getName());
        }
    }

    @FXML
    private void handleSearch(ActionEvent event) {
        String routeName = cmbRoute.getValue();
        int startIndex = cmbStart.getSelectionModel().getSelectedIndex();
        int dropOffSelectedIndex = cmbDropOff.getSelectionModel().getSelectedIndex();

        if (routeName == null || startIndex < 0 || dropOffSelectedIndex < 0) {
            showWarning("Please select a route, a starting point, and a drop-off point.");
            return;
        }

        List<RouteService.Stop> stops = RouteService.getStops(routeName);

        // Same conversion as the original: dropIndex = startIndex + dropChoice
        // (dropChoice being 1-based). Here dropOffSelectedIndex is 0-based,
        // so dropIndex = startIndex + 1 + dropOffSelectedIndex.
        int dropIndex = startIndex + 1 + dropOffSelectedIndex;

        RouteService.Stop startingPoint = stops.get(startIndex);
        RouteService.Stop dropOffPoint = stops.get(dropIndex);

        // CUMULATIVE DISTANCE TRAVERSAL + CONDITIONAL FARE COMPUTATION —
        // identical calls to the original searchRoute() method.
        double distance = RouteService.calculateDistance(stops, startIndex, dropIndex);
        double fare = RouteService.calculateFare(distance);

        SearchedRoute.setText(routeName);
        SearchedBoard.setText(startingPoint.getName());
        SearchedDrop.setText(dropOffPoint.getName());
        TraveledDistance.setText(String.format("%.2f km", distance));
        EstimatedFare.setText(String.format("PHP %.2f", fare));
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try {
            SceneNavigator.goTo(event, "CommuterDashboard.fxml", "Commuter Dashboard");
        } catch (IOException e) {
            showWarning("Could not return to the Commuter Dashboard.");
        }
    }

    private void clearResults() {
        SearchedRoute.setText("-");
        SearchedBoard.setText("-");
        SearchedDrop.setText("-");
        TraveledDistance.setText("-");
        EstimatedFare.setText("-");
    }

    private void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING, message);
        alert.showAndWait();
    }
}