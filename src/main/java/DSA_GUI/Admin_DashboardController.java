package DSA_GUI;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.io.IOException;

public class Admin_DashboardController {

    @FXML private Label lblWelcome;
    @FXML private Label lblRouteCount;
    @FXML private Label lblAdminCount;
    @FXML private Label lblCommuterCount;
    @FXML private Label lblStopCount;
    @FXML private Label lblFareRule;
    @FXML private Label lblFareDetail;
    @FXML private ListView<String> lstRoutes;

    private final UserService userService = new UserService();

    @FXML
    private void initialize() {
        lblWelcome.setText(Session.displayName("Admin"));
        refreshCounts();
        lblFareRule.setText(String.format("PHP %.2f", RouteService.getBaseFare()));
        lblFareDetail.setText(String.format("for the first %.2f km, then PHP %.2f per extra km",
                RouteService.getBaseDistanceKm(), RouteService.getRatePerKm()));
        lstRoutes.getItems().setAll(RouteStats.describeRoutes());
    }

    private void refreshCounts() {
        lblRouteCount.setText(String.valueOf(RouteService.getRouteCount()));
        lblStopCount.setText(String.valueOf(RouteService.getTotalStopCount()));
        try {
            lblAdminCount.setText(String.valueOf(userService.countByRole("admin")));
            lblCommuterCount.setText(String.valueOf(userService.countByRole("commuter")));
        } catch (IOException e) {
            lblAdminCount.setText("-");
            lblCommuterCount.setText("-");
        }
    }

    @FXML private void handleAddRoute(ActionEvent e) { navigate(e, "AdminAddRoute.fxml", "Add Route"); }
    @FXML private void handleRenameRoute(ActionEvent e) { navigate(e, "AdminRenameRoute.fxml", "Rename Route"); }
    @FXML private void handleDeleteRoute(ActionEvent e) { navigate(e, "AdminDeleteRoute.fxml", "Delete Route"); }
    @FXML private void handleManageStops(ActionEvent e) { navigate(e, "AdminManageStops.fxml", "Manage Stops"); }
    @FXML private void handleInsertStop(ActionEvent e) { navigate(e, "AdminInsertStop.fxml", "Insert Stop"); }
    @FXML private void handleViewRoutes(ActionEvent e) { navigate(e, "AdminViewRoutes.fxml", "View Routes"); }
    @FXML private void handleKeywordSearch(ActionEvent e) { navigate(e, "KeywordSearchModule.fxml", "Keyword Search"); }
    @FXML private void handleEditFare(ActionEvent e) { navigate(e, "AdminEditFare.fxml", "Edit Fare"); }
    @FXML private void handleReports(ActionEvent e) { navigate(e, "AdminReports.fxml", "Reports"); }
    @FXML private void handleAppearance(ActionEvent e) { navigate(e, "AdminAppearance.fxml", "Appearance"); }

    @FXML
    private void handleLogout(ActionEvent event) {
        Session.clear();
        navigate(event, "LoginModule.fxml", "Login");
    }

    private void navigate(ActionEvent event, String fxmlPath, String title) {
        try {
            SceneNavigator.goTo(event, fxmlPath, title);
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "Could not open " + title + ".").showAndWait();
        }
    }
}
