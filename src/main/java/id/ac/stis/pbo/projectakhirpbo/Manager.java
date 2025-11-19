package id.ac.stis.pbo.projectakhirpbo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.Alert;

import java.io.IOException;

public class Manager {

    public static void openManagerWindow(Stage currentStage) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Manager.class.getResource("Manager.fxml"));
            Scene ManagerScene = new Scene(fxmlLoader.load(),1280, 734);

            currentStage.setTitle("Manager");
            currentStage.setMaximized(true);
            currentStage.setScene(ManagerScene);
            currentStage.setMaximized(true);
            currentStage.show();
        } catch (IOException e) {
            showAlert("Error", "File Manager.fxml tidak ditemukan atau tidak dapat dibuka!");
            e.printStackTrace();
        }
    }

    public static void openNewManagerWindow() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(Manager.class.getResource("Manager.fxml"));
            Scene managerScene = new Scene(fxmlLoader.load(), 1280, 734);

            Stage managerStage = new Stage();
            managerStage.setTitle("Manager");
            managerStage.setScene(managerScene);
            managerStage.setFullScreen(true);
            managerStage.show();

        } catch (IOException e) {
            showAlert("Error", "File Manager.fxml tidak ditemukan atau tidak dapat dibuka!");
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