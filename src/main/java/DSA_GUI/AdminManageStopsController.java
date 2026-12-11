package DSA_GUI;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/** Manage Stops: add at end, delete with distance bridging, and edit a stop's distance. */
public class AdminManageStopsController {

    @FXML private ComboBox<String> cmbRoute;
    @FXML private ListView<String> listStops;
    @FXML private TextField txtStopName;
    @FXML private TextField txtDistance;
    @FXML private TextField txtEditDistance;
    @FXML private Label lblStatus;

    @FXML
    private void initialize() {
        cmbRoute.getItems().setAll(RouteService.getRouteNames());
        // Pre-fill the edit box with the selected stop's current distance.
        listStops.getSelectionModel().selectedIndexProperty().addListener((obs, oldV, newV) -> {
            String routeName = cmbRoute.getValue();
            int idx = newV == null ? -1 : newV.intValue();
            List<RouteService.Stop> stops = routeName == null ? null : RouteService.getStops(routeName);
            if (stops != null && idx > 0 && idx < stops.size()) {
                txtEditDistance.setText(String.valueOf(stops.get(idx).getDistanceFromPrevious()));
            } else {
                txtEditDistance.clear();
            }
        });
    }

    @FXML
    private void handleRouteSelected(ActionEvent event) {
        refreshStopsList();
        lblStatus.setText("");
    }

    private void refreshStopsList() {
        listStops.getItems().clear();
        String routeName = cmbRoute.getValue();
        if (routeName == null) {
            return;
        }
        List<RouteService.Stop> stops = RouteService.getStops(routeName);
        if (stops == null) {
            return;
        }
        for (int i = 0; i < stops.size(); i++) {
            RouteService.Stop s = stops.get(i);
            if (i == 0) {
                listStops.getItems().add((i + 1) + ". " + s.getName() + " (start)");
            } else {
                listStops.getItems().add(
                        String.format("%d. %s  (+%.2f km)", i + 1, s.getName(), s.getDistanceFromPrevious()));
            }
        }
    }

    @FXML
    private void handleAddStop(ActionEvent event) {
        String routeName = cmbRoute.getValue();
        if (routeName == null) {
            showError("Please select a route first.");
            return;
        }
        String stopName = txtStopName.getText();
        String distanceText = txtDistance.getText() == null ? "" : txtDistance.getText().trim();
        Double distance = null;
        if (!distanceText.isEmpty()) {
            try {
                distance = Double.parseDouble(distanceText);
            } catch (NumberFormatException e) {
                showError("Distance must be a number.");
                return;
            }
        }
        try {
            RouteService.addStop(routeName, stopName, distance);
            showSuccess("'" + stopName.trim() + "' added.");
            txtStopName.clear();
            txtDistance.clear();
            refreshStopsList();
        } catch (RouteService.ServiceException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleUpdateDistance(ActionEvent event) {
        String routeName = cmbRoute.getValue();
        if (routeName == null) {
            showError("Please select a route first.");
            return;
        }
        int selectedIndex = listStops.getSelectionModel().getSelectedIndex();
        if (selectedIndex < 0) {
            showError("Please select a stop from the list first.");
            return;
        }
        String text = txtEditDistance.getText() == null ? "" : txtEditDistance.getText().trim();
        if (text.isEmpty()) {
            showError("Enter the new distance in km.");
            return;
        }
        double distance;
        try {
            distance = Double.parseDouble(text);
        } catch (NumberFormatException e) {
            showError("Distance must be a number.");
            return;
        }
        try {
            RouteService.setStopDistance(routeName, selectedIndex, distance);
            showSuccess("Distance updated.");
            txtEditDistance.clear();
            refreshStopsList();
        } catch (RouteService.ServiceException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleDeleteStop(ActionEvent event) {
        String routeName = cmbRoute.getValue();
        if (routeName == null) {
            showError("Please select a route first.");
            return;
        }
        int selectedIndex = listStops.getSelectionModel().getSelectedIndex();
        if (selectedIndex < 0) {
            showError("Please select a stop from the list first.");
            return;
        }
        List<RouteService.Stop> stops = RouteService.getStops(routeName);
        String stopName = stops.get(selectedIndex).getName();

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete '" + stopName + "' from " + routeName + "?", ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.YES) {
            try {
                RouteService.deleteStop(routeName, selectedIndex);
                showSuccess("'" + stopName + "' removed.");
                refreshStopsList();
            } catch (RouteService.ServiceException e) {
                showError(e.getMessage());
            }
        } else {
            showInfo("Deletion cancelled.");
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try {
            SceneNavigator.goTo(event, "AdminDashboard.fxml", "Admin Dashboard");
        } catch (IOException e) {
            showError("Could not return to the Admin Dashboard.");
        }
    }

    private void showSuccess(String m) { lblStatus.setStyle("-fx-text-fill: #1b7a1b;"); lblStatus.setText(m); }
    private void showError(String m) { lblStatus.setStyle("-fx-text-fill: #b00020;"); lblStatus.setText(m); }
    private void showInfo(String m) { lblStatus.setStyle("-fx-text-fill: #444444;"); lblStatus.setText(m); }
}
