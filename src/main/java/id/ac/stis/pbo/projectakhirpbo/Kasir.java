package id.ac.stis.pbo.projectakhirpbo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.Alert;

import java.io.IOException;

public class Kasir {

    public static void openKasirWindow(Stage currentStage) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Kasir.class.getResource("Kasir.fxml"));
            Scene kasirScene = new Scene(fxmlLoader.load(),1280, 734);

            currentStage.setTitle("Kasir");
            currentStage.setMaximized(true);
            currentStage.setScene(kasirScene);
            currentStage.setMaximized(true);
            currentStage.show();
        } catch (IOException e) {
            showAlert("Error", "File Kasir.fxml tidak ditemukan atau tidak dapat dibuka!");
            e.printStackTrace();
        }
    }

    public static void openNewKasirWindow() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Kasir.class.getResource("Kasir.fxml"));
            Scene kasirScene = new Scene(fxmlLoader.load(), 1280, 734);

            Stage kasirStage = new Stage();
            kasirStage.setTitle("Kasir - Point of Sale");
            kasirStage.setScene(kasirScene);
            kasirStage.setFullScreen(true);
            kasirStage.show();

        } catch (IOException e) {
            showAlert("Error", "File Kasir.fxml tidak ditemukan atau tidak dapat dibuka!");
            e.printStackTrace();
        }
    }

    private static void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}