package DSA_GUI;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;

/**
 * Controller for CommuterViewRoutes.fxml. Reads the exact same
 * RouteService.getAllRoutesFlattened() data as the Admin View Routes
 * screen — same routeStops reference, so any route the Admin adds,
 * renames, or deletes is immediately visible here too (Data
 * Synchronization requirement).
 */
public class CommuterViewRoutesController {

    @FXML private TableView<RouteService.RouteStopRow> tableRoutes;
    @FXML private TableColumn<RouteService.RouteStopRow, String> colRoute;
    @FXML private TableColumn<RouteService.RouteStopRow, Integer> colPosition;
    @FXML private TableColumn<RouteService.RouteStopRow, String> colStop;
    @FXML private TableColumn<RouteService.RouteStopRow, Double> colDistance;

    @FXML
    private void initialize() {
        colRoute.setCellValueFactory(new PropertyValueFactory<>("routeName"));
        colPosition.setCellValueFactory(new PropertyValueFactory<>("position"));
        colStop.setCellValueFactory(new PropertyValueFactory<>("stopName"));
        colDistance.setCellValueFactory(new PropertyValueFactory<>("distanceFromPrevious"));

        tableRoutes.setItems(FXCollections.observableArrayList(RouteService.getAllRoutesFlattened()));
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