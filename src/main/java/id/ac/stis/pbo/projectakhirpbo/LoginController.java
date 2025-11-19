package id.ac.stis.pbo.projectakhirpbo;
import id.ac.stis.pbo.projectakhirpbo.Session;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;

import java.io.IOException;
import java.sql.*;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label welcomeText;

    @FXML
    protected void onLoginButtonClick() throws SQLException, IOException {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Error", "Username dan password tidak boleh kosong!");
            return;
        }

        try {
            if (isValidLogin(username, password)) {
                String role = getUserRole(username);
                if ("kasir".equals(role)) {
                    // ambil nama pegawai dari database
                    String namaPegawai = getUserName(username);
                    Session.login(Integer.parseInt(username), namaPegawai); // simpan ke session
                    openKasirView();
                }
                else if ("gudang".equals(role)) {
                    openGudangView();
                } else if ("manager".equals(role)) {
                    openManagerView();
                } else {
                    showAlert("Access Denied", "Anda tidak memiliki akses");
                }
            } else {
                showAlert("Login Failed", "Username atau password salah!");
            }
        } catch (SQLException e) {
            showAlert("Database Error", "Terjadi kesalahan koneksi database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean isValidLogin(String id, String password) throws SQLException {
        String url = "jdbc:mysql://localhost:3306/projectpbo";
        String dbUsername = "root";
        String dbPassword = "";

        String query = "SELECT * FROM pegawai WHERE id = ? AND password = ?";

        try (Connection conn = DriverManager.getConnection(url, dbUsername, dbPassword);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, id);
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    private String getUserRole(String id) throws SQLException {
        String url = "jdbc:mysql://localhost:3306/projectpbo";
        String dbUsername = "root";
        String dbPassword = "";

        String query = "SELECT role FROM pegawai WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(url, dbUsername, dbPassword);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("role");
                } else {
                    return null;
                }
            }
        }
    }

    private String getUserName(String id) throws SQLException {
        String url = "jdbc:mysql://localhost:3306/projectpbo";
        String dbUsername = "root";
        String dbPassword = "";

        String query = "SELECT nama_pegawai FROM pegawai WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(url, dbUsername, dbPassword);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("nama_pegawai");
                } else {
                    return "";
                }
            }
        }
    }

    private void openKasirView() {
        Stage currentStage = (Stage) usernameField.getScene().getWindow();
        Kasir.openKasirWindow(currentStage);
    }

    private void openGudangView() {
        Stage currentStage = (Stage) usernameField.getScene().getWindow();
        Gudang.openGudangWindow(currentStage);
    }

    private void openManagerView() {
        Stage currentStage = (Stage) usernameField.getScene().getWindow();
        Manager.openManagerWindow(currentStage);
    }


    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}