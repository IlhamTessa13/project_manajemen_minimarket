package id.ac.stis.pbo.projectakhirpbo;

import java.io.IOException;
import java.net.URL;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class GudangController {

    @FXML private StackPane contentPane;
    @FXML private Button dashboardBtn;
    @FXML private Button dataBarangBtn;

    public GudangController() {
    }

    @FXML
    private void showDataBarang() {
        try {
            // Update active state
            setActiveButton(dataBarangBtn);

            URL fxmlUrl = this.getClass().getResource("DataBarang.fxml");
            if (fxmlUrl == null) {
                System.out.println("❌ DataBarang.fxml tidak ditemukan!");
                return;
            }
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            this.contentPane.getChildren().clear();
            this.contentPane.getChildren().add((Node)loader.load());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void showDashboard() {
        try {
            // Update active state
            setActiveButton(dashboardBtn);

            URL fxmlUrl = this.getClass().getResource("Dashboard.fxml");
            if (fxmlUrl == null) {
                System.out.println("❌ Dashboard.fxml tidak ditemukan!");
                return;
            }
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            this.contentPane.getChildren().clear();
            this.contentPane.getChildren().add((Node)loader.load());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogout() {
        try {
            Stage currentStage = (Stage) contentPane.getScene().getWindow();
            currentStage.close();
            FormLogin formLogin = new FormLogin();
            formLogin.start(new Stage());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private void setActiveButton(Button activeButton) {
        // Remove active class dari semua button
        dashboardBtn.getStyleClass().removeAll("active");
        dataBarangBtn.getStyleClass().removeAll("active");

        // Add active class ke button yang dipilih
        if (!activeButton.getStyleClass().contains("active")) {
            activeButton.getStyleClass().add("active");
        }
    }


    @FXML
    private void initialize() {
        // Set Dashboard sebagai active secara default
        setActiveButton(dashboardBtn);
        showDashboard();
    }
}