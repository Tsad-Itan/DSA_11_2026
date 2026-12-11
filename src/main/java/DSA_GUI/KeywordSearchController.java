package DSA_GUI;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.util.List;

/** Shared by admins and commuters; Back returns to the dashboard of the logged-in role. */
public class KeywordSearchController {

    @FXML private TextField txtKeyword;
    @FXML private Label lblCount;
    @FXML private TableView<RouteService.KeywordMatch> tableResults;
    @FXML private TableColumn<RouteService.KeywordMatch, String> colType;
    @FXML private TableColumn<RouteService.KeywordMatch, String> colLabel;

    @FXML
    private void initialize() {
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colLabel.setCellValueFactory(new PropertyValueFactory<>("label"));
        tableResults.setPlaceholder(new Label("Type a route or stop name, then press Search."));
    }

    @FXML
    private void handleSearch(ActionEvent event) {
        try {
            List<RouteService.KeywordMatch> found = RouteService.searchByKeyword(txtKeyword.getText());
            tableResults.setItems(FXCollections.observableArrayList(found));
            lblCount.setStyle("-fx-text-fill: #6B7280;");
            lblCount.setText(found.size() + (found.size() == 1 ? " result" : " results")
                    + " for \"" + txtKeyword.getText().trim() + "\"");
        } catch (RouteService.ServiceException e) {
            lblCount.setStyle("-fx-text-fill: #b00020;");
            lblCount.setText(e.getMessage());
        }
    }

    @FXML
    private void handleClear(ActionEvent event) {
        txtKeyword.clear();
        tableResults.getItems().clear();
        lblCount.setText("");
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try {
            if (Session.isAdmin()) {
                SceneNavigator.goTo(event, "AdminDashboard.fxml", "Admin Dashboard");
            } else {
                SceneNavigator.goTo(event, "CommuterDashboard.fxml", "Commuter Dashboard");
            }
        } catch (IOException e) {
            lblCount.setText("Could not return to the dashboard.");
        }
    }
}
