package DSA_GUI;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class LoginController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Button btnLogin;
    @FXML private Label lblStatus;

    private final UserService userService = new UserService();

    public void switchToRegistration(ActionEvent event) throws IOException {
        SceneNavigator.goTo(event, "RegistrationModule.fxml", "BUS ROUTE NAV SYSTEM");
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = txtUsername.getText();
        String password = txtPassword.getText();

        if (username.isEmpty() || password.isEmpty()) {
            lblStatus.setText("Please enter both username and password.");
            return;
        }

        String role;
        try {
            role = userService.authenticate(username, password);
        } catch (IOException e) {
            lblStatus.setText("Error reading account file.");
            return;
        } catch (ArrayIndexOutOfBoundsException e) {
            lblStatus.setText("The account file contains a damaged line.");
            return;
        }

        if (role == null) {
            lblStatus.setText("Invalid username or password.");
            return;
        }

        try {
            if (role.equals("admin")) {
                Session.start(username, role);
                SceneNavigator.goTo(event, "AdminDashboard.fxml", "Admin Dashboard");
            } else if (role.equals("commuter")) {
                Session.start(username, role);
                SceneNavigator.goTo(event, "CommuterDashboard.fxml", "Commuter Dashboard");
            }
        } catch (IOException e) {
            lblStatus.setText("Error loading the dashboard.");
        }
    }
}
