package DSA_GUI;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Insert a stop at the start, middle or end of a route (RouteService.insertStopBetween). */
public class AdminInsertStopController {

    @FXML private ComboBox<String> cmbRoute;
    @FXML private ComboBox<String> cmbPosition;
    @FXML private ListView<String> listStops;
    @FXML private TextField txtStopName;
    @FXML private TextField txtDistFrom;
    @FXML private TextField txtDistTo;
    @FXML private Label lblHint;
    @FXML private Label lblStatus;

    @FXML
    private void initialize() {
        cmbRoute.getItems().setAll(RouteService.getRouteNames());
        resetPositionState();
    }

    @FXML
    private void handleRouteSelected(ActionEvent event) {
        lblStatus.setText("");
        refreshStops();
        fillPositions();
    }

    @FXML
    private void handlePositionSelected(ActionEvent event) {
        int k = cmbPosition.getSelectionModel().getSelectedIndex();
        List<RouteService.Stop> stops = currentStops();
        if (k < 0 || stops == null) {
            resetPositionState();
            return;
        }
        int n = stops.size();
        boolean empty = n == 0;
        boolean atStart = !empty && k == 0;
        boolean atEnd = !empty && k == n;
        txtDistFrom.setDisable(empty || atStart);
        txtDistTo.setDisable(empty || atEnd);
        if (empty) {
            lblHint.setText("This will be the first stop of the route. No distance is needed.");
        } else if (atStart) {
            lblHint.setText("Enter the distance from the new first stop to the current first stop.");
        } else if (atEnd) {
            lblHint.setText("Enter the distance from the current last stop to the new stop.");
        } else {
            lblHint.setText(String.format(
                    "The current gap is %.2f km. Split it between the two distances below.",
                    stops.get(k).getDistanceFromPrevious()));
        }
    }

    @FXML
    private void handleInsert(ActionEvent event) {
        String routeName = cmbRoute.getValue();
        int k = cmbPosition.getSelectionModel().getSelectedIndex();
        if (routeName == null) {
            showError("Please select a route first.");
            return;
        }
        if (k < 0) {
            showError("Please choose where the new stop goes.");
            return;
        }
        Double from;
        Double to;
        try {
            from = txtDistFrom.isDisable() ? null : parseOrNull(txtDistFrom);
            to = txtDistTo.isDisable() ? null : parseOrNull(txtDistTo);
        } catch (NumberFormatException e) {
            showError("Distances must be numbers.");
            return;
        }
        try {
            String name = txtStopName.getText();
            RouteService.insertStopBetween(routeName, name, k, from, to);
            showSuccess("'" + (name == null ? "" : name.trim()) + "' inserted.");
            txtStopName.clear();
            txtDistFrom.clear();
            txtDistTo.clear();
            refreshStops();
            fillPositions();
        } catch (RouteService.ServiceException e) {
            showError(e.getMessage());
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

    private List<RouteService.Stop> currentStops() {
        String routeName = cmbRoute.getValue();
        return routeName == null ? null : RouteService.getStops(routeName);
    }

    private void refreshStops() {
        listStops.getItems().clear();
        List<RouteService.Stop> stops = currentStops();
        if (stops == null) {
            return;
        }
        for (int i = 0; i < stops.size(); i++) {
            RouteService.Stop s = stops.get(i);
            listStops.getItems().add(i == 0 ? (i + 1) + ". " + s.getName() + " (start)"
                    : String.format("%d. %s  (+%.2f km)", i + 1, s.getName(), s.getDistanceFromPrevious()));
        }
    }

    private void fillPositions() {
        List<RouteService.Stop> stops = currentStops();
        List<String> items = new ArrayList<>();
        if (stops != null) {
            int n = stops.size();
            if (n == 0) {
                items.add("Start of the route (first stop)");
            } else {
                for (int k = 0; k <= n; k++) {
                    if (k == 0) {
                        items.add("Before 1. " + stops.get(0).getName() + " (new start)");
                    } else if (k == n) {
                        items.add("After " + n + ". " + stops.get(n - 1).getName() + " (new end)");
                    } else {
                        items.add("Between " + k + ". " + stops.get(k - 1).getName()
                                + " and " + (k + 1) + ". " + stops.get(k).getName());
                    }
                }
            }
        }
        cmbPosition.getItems().setAll(items);
        cmbPosition.setValue(null);
        resetPositionState();
    }

    private void resetPositionState() {
        txtDistFrom.setDisable(true);
        txtDistTo.setDisable(true);
        lblHint.setText("Choose a route, then the position of the new stop.");
    }

    private Double parseOrNull(TextField field) {
        String t = field.getText() == null ? "" : field.getText().trim();
        return t.isEmpty() ? null : Double.valueOf(t);
    }

    private void showSuccess(String m) { lblStatus.setStyle("-fx-text-fill: #1b7a1b;"); lblStatus.setText(m); }
    private void showError(String m) { lblStatus.setStyle("-fx-text-fill: #b00020;"); lblStatus.setText(m); }
}
