package id.ac.stis.pbo.projectakhirpbo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.Alert;

import java.io.IOException;

public class Gudang {

    public static void openGudangWindow(Stage currentStage) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Gudang.class.getResource("Gudang.fxml"));
            Scene gudangScene = new Scene(fxmlLoader.load(),1280, 734);

            currentStage.setTitle("Gudang");
            currentStage.setMaximized(true);
            currentStage.setScene(gudangScene);
            currentStage.setMaximized(true);
            currentStage.show();
        } catch (IOException e) {
            showAlert("Error", "File Gudang.fxml tidak ditemukan atau tidak dapat dibuka!");
            e.printStackTrace();
        }
    }

    public static void openNewGudangWindow() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Kasir.class.getResource("Gudang.fxml"));
            Scene gudangScene = new Scene(fxmlLoader.load(), 1280, 734);

            Stage gudangStage = new Stage();
            gudangStage.setTitle("Gudang");
            gudangStage.setScene(gudangScene);
            gudangStage.setFullScreen(true);
            gudangStage.show();

        } catch (IOException e) {
            showAlert("Error", "File Gudang.fxml tidak ditemukan atau tidak dapat dibuka!");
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