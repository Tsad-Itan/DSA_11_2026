package DSA_GUI;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;

/**
 * Controller for AdminViewRoutes.fxml. Purely a display of
 * RouteService.getAllRoutesFlattened(), which walks routeStops the same
 * way the original viewAllRoutes() did — just returning rows instead of
 * printing them.
 */
public class AdminViewRoutesController {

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
            SceneNavigator.goTo(event, "AdminDashboard.fxml", "Admin Dashboard");
        } catch (IOException ignored) {
            // Nothing else to show the user here if navigation itself fails.
        }
    }
}