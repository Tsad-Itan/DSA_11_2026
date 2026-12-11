package DSA_GUI;

import java.io.*;

public class UserService {

    private static final String FILE_NAME = "users.txt";

    /**
     * Same loop as the original register()'s duplicate-username check.
     * Returns true if the username already exists in users.txt.
     */
    public boolean isUsernameTaken(String username) throws IOException {

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] account = line.split(",");

                if (account[0].equals(username)) {
                    return true;
                }
            }

        } catch (FileNotFoundException e) {
            // File does not exist yet — same as the original: not an error.
            return false;
        }

        return false;
    }

    /**
     * Appends a new "username,password,role" line to users.txt.
     */
    public void saveAccount(String username, String password, String role) throws IOException {

        try (FileWriter writer = new FileWriter(FILE_NAME, true)) {
            writer.write(username + "," + password + "," + role + "\n");
        }
    }

    /**
     * role ("admin" or "commuter") on success, or null if no match
     * was found (invalid credentials) or the file doesn't exist yet.
     */
    public String authenticate(String username, String password) throws IOException {

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] account = line.split(",");

                String savedUsername = account[0];
                String savedPassword = account[1];
                String savedRole = account[2];

                if (savedUsername.equals(username) && savedPassword.equals(password)) {
                    return savedRole;
                }
            }

        } catch (FileNotFoundException e) {
            // "No registered accounts found." — same as the original.
            return null;
        }

        return null; // "Invalid username or password." — same as the original.
    }

    /**
     * New, read-only addition (not present in the original console
     * program): counts accounts by role using the exact same sequential
     * scan pattern as isUsernameTaken()/authenticate(). Used to populate
     * the "Registered Admins" / "Registered Commuters" counters shown
     * on AdminDashboard.fxml and CommuterDashboard.fxml.
     */
    public int countByRole(String role) throws IOException {
        int count = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] account = line.split(",");
                if (account.length >= 3 && account[2].equalsIgnoreCase(role)) {
                    count++;
                }
            }
        } catch (FileNotFoundException e) {
            return 0;
        }

        return count;
    }
}

