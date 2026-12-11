package DSA_GUI;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class RegistrationController {

    @FXML private TextField txtRegUsername;
    @FXML private PasswordField txtRegPassword;
    @FXML private ComboBox<String> cmbRole;
    @FXML private Button btnRegister;
    @FXML private Label lblRegStatus;

    private final UserService userService = new UserService();

    public void switchToLogIn(ActionEvent event) throws IOException {
        SceneNavigator.goTo(event, "LoginModule.fxml", "Login");
    }

    @FXML
    private void initialize() {
        cmbRole.getItems().addAll("Admin", "Commuter");
    }

    @FXML
    private void handleRegister(ActionEvent event) {
        String username = txtRegUsername.getText();
        String password = txtRegPassword.getText();
        String roleSelected = cmbRole.getValue();

        if (username.isEmpty() || password.isEmpty() || roleSelected == null) {
            showError("Please fill in all fields.");
            return;
        }

        String role = roleSelected.equalsIgnoreCase("Admin") ? "admin" : "commuter";

        try {
            if (userService.isUsernameTaken(username)) {
                showError("Username already exists.");
                return;
            }
            userService.saveAccount(username, password, role);
            lblRegStatus.setStyle("-fx-text-fill: #1b7a1b;");
            lblRegStatus.setText("Registration successful! Account type: " + role);
        } catch (IOException e) {
            showError("Error saving account.");
        }
    }

    private void showError(String message) {
        lblRegStatus.setStyle("-fx-text-fill: #b00020;");
        lblRegStatus.setText(message);
    }
}
