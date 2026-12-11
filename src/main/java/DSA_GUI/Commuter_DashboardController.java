package DSA_GUI;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.io.IOException;

public class Commuter_DashboardController {

    @FXML private Label lblWelcome;
    @FXML private Label lblRouteCount;
    @FXML private Label lblCommuterCount;
    @FXML private Label lblStopCount;
    @FXML private Label lblFareRule;
    @FXML private Label lblFareDetail;
    @FXML private ListView<String> lstRoutes;

    private final UserService userService = new UserService();

    @FXML
    private void initialize() {
        lblWelcome.setText(Session.displayName("Commuter"));
        lblRouteCount.setText(String.valueOf(RouteService.getRouteCount()));
        lblStopCount.setText(String.valueOf(RouteService.getTotalStopCount()));
        try {
            lblCommuterCount.setText(String.valueOf(userService.countByRole("commuter")));
        } catch (IOException e) {
            lblCommuterCount.setText("-");
        }
        lblFareRule.setText(String.format("PHP %.2f", RouteService.getBaseFare()));
        lblFareDetail.setText(String.format("for the first %.2f km, then PHP %.2f per extra km",
                RouteService.getBaseDistanceKm(), RouteService.getRatePerKm()));
        lstRoutes.getItems().setAll(RouteStats.describeRoutes());
    }

    public void switchToSearch(ActionEvent event) throws IOException {
        SceneNavigator.goTo(event, "SearchModule.fxml", "Route and Fare Search");
    }

    @FXML private void handleViewRoutes(ActionEvent e) { navigate(e, "CommuterViewRoutes.fxml", "View Routes"); }
    @FXML private void handleViewFare(ActionEvent e) { navigate(e, "CommuterViewFare.fxml", "View Fare"); }
    @FXML private void handleKeywordSearch(ActionEvent e) { navigate(e, "KeywordSearchModule.fxml", "Keyword Search"); }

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
