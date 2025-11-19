//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package id.ac.stis.pbo.projectakhirpbo;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;


public class BarangFormController {
    @FXML
    private TextField kodeField;
    @FXML
    private TextField namaField;
    @FXML
    private TextField stokField;
    @FXML
    private TextField hargaAsliField;
    @FXML
    private TextField hargaJualField;
    @FXML
    private Button simpanButton;
    private DataBarangController parentController;
    private Barang barangYangDiedit = null;

    public BarangFormController() {
    }

    String url = "jdbc:mysql://localhost:3306/projectpbo";
    String dbUsername = "root";
    String dbPassword = "";

    public void setParentController(DataBarangController controller) {
        this.parentController = controller;
    }

    public void setFormBarang(Barang barang) {
        this.kodeField.setText(barang.getKode());
        this.barangYangDiedit = barang;
        this.namaField.setText(barang.getNama());
        this.stokField.setText(String.valueOf(barang.getStok()));
        this.hargaAsliField.setText(String.valueOf(barang.getHargaAsli()));
        this.hargaJualField.setText(String.valueOf(barang.getHargaJual()));
        this.kodeField.setEditable(false);
    }

    @FXML
    private void initialize() {
        this.simpanButton.setOnAction((e) -> this.simpanData());
    }

    private void simpanData() {
        String kode = this.kodeField.getText();
        String nama = this.namaField.getText();
        int stok = Integer.parseInt(this.stokField.getText());
        double hargaAsli = Double.parseDouble(this.hargaAsliField.getText());
        double hargaJual = Double.parseDouble(this.hargaJualField.getText());
        if (this.barangYangDiedit == null) {
            String sql = "INSERT INTO barang(kode_barang, nama_barang, stok, harga_asli, harga_jual) VALUES(?, ?, ?, ?, ?)";
            try (Connection conn = DriverManager.getConnection(url, dbUsername, dbPassword);
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, kode);
                pstmt.setString(2, nama);
                pstmt.setInt(3, stok);
                pstmt.setDouble(4, hargaAsli);
                pstmt.setDouble(5, hargaJual);
                pstmt.executeUpdate();

            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {

            String sql = "UPDATE barang SET nama_barang = ?, stok = ?, harga_asli = ?, harga_jual = ? WHERE kode_barang = ?";
            try (Connection conn = DriverManager.getConnection(url, dbUsername, dbPassword);
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, nama);
                pstmt.setInt(2, stok);
                pstmt.setDouble(3, hargaAsli);
                pstmt.setDouble(4, hargaJual);
                pstmt.setString(5, kode);
                pstmt.executeUpdate();

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        parentController.loadDataFromDatabase();
        Stage stage = (Stage)this.simpanButton.getScene().getWindow();
        stage.close();
    }
}
