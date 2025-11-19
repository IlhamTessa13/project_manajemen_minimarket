package id.ac.stis.pbo.projectakhirpbo;

import java.io.IOException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.sql.*;

public class DataBarangController {
    @FXML
    private TextField searchField;
    @FXML
    private TableView<Barang> tableView;
    @FXML
    private TableColumn<Barang, String> kodeCol;
    @FXML
    private TableColumn<Barang, String> namaCol;
    @FXML
    private TableColumn<Barang, Integer> stokCol;
    @FXML
    private TableColumn<Barang, Double> hargaAsliCol;
    @FXML
    private TableColumn<Barang, Double> hargaJualCol;
    @FXML
    private TableColumn<Barang, Void> aksiCol;
    private ObservableList<Barang> barangList = FXCollections.observableArrayList();
    String url = "jdbc:mysql://localhost:3306/projectpbo";
    String dbUsername = "root";
    String dbPassword = "";

    public DataBarangController() {
    }

    @FXML
    public void initialize() {
        this.kodeCol.setCellValueFactory((data) -> ((Barang)data.getValue()).kodeProperty());
        this.namaCol.setCellValueFactory((data) -> ((Barang)data.getValue()).namaProperty());
        this.stokCol.setCellValueFactory((data) -> ((Barang)data.getValue()).stokProperty().asObject());
        this.hargaAsliCol.setCellValueFactory((data) -> ((Barang)data.getValue()).hargaAsliProperty().asObject());
        this.hargaJualCol.setCellValueFactory((data) -> ((Barang)data.getValue()).hargaJualProperty().asObject());
        loadDataFromDatabase();
        this.aksiCol.setCellFactory((col) -> new TableCell<Barang, Void>() {
            private final Button btnEdit = new Button("Edit");
            private final Button btnHapus = new Button("Hapus");

            {
                // --- Tombol Edit ---
                // 1. Atur warna tombol
                btnEdit.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold;");

                // 2. Atur kursor saat hover
                btnEdit.setOnMouseEntered(e -> btnEdit.setCursor(Cursor.HAND));
                btnEdit.setOnMouseExited(e -> btnEdit.setCursor(Cursor.DEFAULT));

                // --- Tombol Hapus ---
                // 1. Atur warna tombol
                btnHapus.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-weight: bold;");

                // 2. Atur kursor saat hover
                btnHapus.setOnMouseEntered(e -> btnHapus.setCursor(Cursor.HAND));
                btnHapus.setOnMouseExited(e -> btnHapus.setCursor(Cursor.DEFAULT));

                this.btnEdit.setOnAction((e) -> {
                    Barang barang = (Barang)this.getTableView().getItems().get(this.getIndex());

                    try {
                        FXMLLoader loader = new FXMLLoader(this.getClass().getResource("BarangForm.fxml"));
                        VBox formPane = (VBox)loader.load();
                        BarangFormController controller = (BarangFormController)loader.getController();
                        controller.setParentController(DataBarangController.this);
                        controller.setFormBarang(barang);
                        Stage stage = new Stage();
                        stage.setTitle("Edit Barang");
                        stage.setScene(new Scene(formPane));
                        stage.show();
                    } catch (IOException ex) {
                        ex.printStackTrace();
                    }

                });
                this.btnHapus.setOnAction((e) -> {
                    Barang barang = (Barang)this.getTableView().getItems().get(this.getIndex());
                    String query = "DELETE FROM barang WHERE kode_barang = ?";

                    try (Connection conn = DriverManager.getConnection(url, dbUsername, dbPassword);
                         PreparedStatement stmt = conn.prepareStatement(query)) {

                        stmt.setString(1, barang.getKode());
                        int affectedRows = stmt.executeUpdate();

                        if (affectedRows > 0) {
                            barangList.remove(barang);
                        }

                    } catch (SQLException e2) {
                        e2.printStackTrace();
                    }
                });
            }

            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    this.setGraphic((Node)null);
                } else {
                    this.setGraphic(new HBox((double)10.0F, new Node[]{this.btnEdit, this.btnHapus}));
                }

            }
        });
        this.searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            ObservableList<Barang> filtered = FXCollections.observableArrayList();

            for(Barang b : this.barangList) {
                if (b.getKode().toLowerCase().contains(newVal.toLowerCase())) {
                    filtered.add(b);
                }
            }

            this.tableView.setItems(filtered);
        });
    }

    public void loadDataFromDatabase() {
        barangList.clear();
        String sql = "SELECT kode_barang, nama_barang, stok, harga_asli, harga_jual FROM barang";

        try (Connection conn = DriverManager.getConnection(url, dbUsername, dbPassword);
             java.sql.Statement stmt = conn.createStatement();
             java.sql.ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Barang barang = new Barang(
                        rs.getString("kode_barang"),
                        rs.getString("nama_barang"),
                        rs.getInt("stok"),
                        rs.getDouble("harga_asli"),
                        rs.getDouble("harga_jual")
                );
                barangList.add(barang);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        tableView.setItems(barangList);
    }

    public void tambahBarangKeTabel(Barang barang) {
        this.tableView.getItems().add(barang);
    }

    public void refreshTable() {
        this.tableView.refresh();
    }

    @FXML
    private void tambahBarang() {
        try {
            FXMLLoader loader = new FXMLLoader(this.getClass().getResource("BarangForm.fxml"));
            VBox formPane = (VBox)loader.load();
            BarangFormController controller = (BarangFormController)loader.getController();
            controller.setParentController(this);
            Stage stage = new Stage();
            stage.setTitle("Form Input Barang");
            stage.setScene(new Scene(formPane));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }
}
