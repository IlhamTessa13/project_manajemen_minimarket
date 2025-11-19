package id.ac.stis.pbo.projectakhirpbo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;
import javafx.scene.control.Button;
import javafx.scene.input.KeyEvent;
import javafx.scene.control.TableCell;
import javafx.stage.Stage;

public class KasirController implements Initializable {

    @FXML private TextField kodeBarangField;
    @FXML private TextField namaBarangField;
    @FXML private TextField hargaField;
    @FXML private TextField jumlahField;
    @FXML private TextField bayarField;
    @FXML private Label totalLabel;
    @FXML private Label namaPegawaiLabel;
    @FXML private TableView<Item> tabelKeranjang;
    @FXML private TableColumn<Item, String> kodeBarangColumn;
    @FXML private TableColumn<Item, String> namaBarangColumn;
    @FXML private TableColumn<Item, Double> hargaColumn;
    @FXML private TableColumn<Item, Integer> jumlahColumn;
    @FXML private TableColumn<Item, Double> subtotalColumn;
    @FXML private TableColumn<Item, Void> hapusColumn;

    private ObservableList<Item> keranjang = FXCollections.observableArrayList();
    private double totalHarga = 0;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println("Controller initialized!");

        // Setup table columns
        kodeBarangColumn.setCellValueFactory(new PropertyValueFactory<>("kodeBarang"));
        namaBarangColumn.setCellValueFactory(new PropertyValueFactory<>("namaBarang"));
        hargaColumn.setCellValueFactory(new PropertyValueFactory<>("harga"));
        jumlahColumn.setCellValueFactory(new PropertyValueFactory<>("jumlah"));
        subtotalColumn.setCellValueFactory(new PropertyValueFactory<>("subtotal"));

        setupHapusColumn();
        setupTableFormatting();

        // Bind data to table
        tabelKeranjang.setItems(keranjang);

        // Nama pegawai yang sedang akses
        namaPegawaiLabel.setText("👤 Kasir: " + Session.getNamaPegawai());

        kodeBarangField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.isEmpty()) {
                isiDataBarang(newValue);
            } else {
                namaBarangField.setText("");
                hargaField.setText("");
            }
        });
    }

    private void setupTableFormatting() {
        // Format harga column
        hargaColumn.setCellFactory(column -> new TableCell<Item, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%.0f", item));
                    setStyle("-fx-alignment: center-right;");
                }
            }
        });

        // Format subtotal column
        subtotalColumn.setCellFactory(column -> new TableCell<Item, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%.0f", item));
                    setStyle("-fx-alignment: center-right; -fx-font-weight: bold;");
                }
            }
        });

        // Format kode column
        kodeBarangColumn.setCellFactory(column -> new TableCell<Item, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-alignment: center; -fx-font-weight: bold;");
                }
            }
        });

        // Format jumlah column
        jumlahColumn.setCellFactory(column -> new TableCell<Item, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                    setStyle("-fx-alignment: center; -fx-font-weight: bold;");
                }
            }
        });
    }

    @FXML
    private void handleTambahKeranjang() {
        System.out.println("Tambah button clicked!");

        try {
            String kode = kodeBarangField.getText().trim();
            String nama = namaBarangField.getText().trim();
            String hargaText = hargaField.getText().trim();
            String jumlahText = jumlahField.getText().trim();

            // Validasi input
            if (kode.isEmpty() || nama.isEmpty() || hargaText.isEmpty() || jumlahText.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Semua field harus diisi!");
                return;
            }

            double harga = Double.parseDouble(hargaText);
            int jumlah = Integer.parseInt(jumlahText);

            if (harga <= 0 || jumlah <= 0) {
                showAlert(Alert.AlertType.WARNING, "Harga dan jumlah harus lebih dari 0!");
                return;
            }

            double subtotal = harga * jumlah;

            System.out.println("Adding item: " + kode + " - " + nama);

            // Cek apakah barang sudah ada
            boolean found = false;
            for (int i = 0; i < keranjang.size(); i++) {
                Item existingItem = keranjang.get(i);
                if (existingItem.getKodeBarang().equalsIgnoreCase(kode)) {
                    totalHarga -= existingItem.getSubtotal();
                    int newJumlah = existingItem.getJumlah() + jumlah;
                    double newSubtotal = harga * newJumlah;

                    Item updatedItem = new Item(kode, nama, harga, newJumlah, newSubtotal);
                    keranjang.set(i, updatedItem);
                    totalHarga += newSubtotal;
                    found = true;
                    break;
                }
            }

            if (!found) {
                Item item = new Item(kode, nama, harga, jumlah, subtotal);
                keranjang.add(item);
                totalHarga += subtotal;
            }

            updateTotal();
            clearInputBarang();
            kodeBarangField.requestFocus();

            System.out.println("Item added. Total items: " + keranjang.size());

        } catch (NumberFormatException e) {
            System.out.println("Error adding item: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Format harga atau jumlah tidak valid!");
        }
    }

    @FXML
    private void handleBayar() {
        if (keranjang.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Keranjang kosong!");
            return;
        }

        try {
            double bayar = Double.parseDouble(bayarField.getText());
            if (bayar < totalHarga) {
                showAlert(Alert.AlertType.ERROR, "Uang tidak cukup!");
                return;
            }

            double kembalian = bayar - totalHarga;
            String idTransaksiBaru = generateIdTransaksi();

            // PENTING: Buat copy dari keranjang SEBELUM simpan transaksi
            ObservableList<Item> itemsForStruk = FXCollections.observableArrayList();
            for (Item item : keranjang) {
                itemsForStruk.add(new Item(
                        item.getKodeBarang(),
                        item.getNamaBarang(),
                        item.getHarga(),
                        item.getJumlah(),
                        item.getSubtotal()
                ));
            }

            System.out.println("Items for struk: " + itemsForStruk.size());

            // Simpan transaksi ke database
            boolean transaksiSukses = simpanTransaksi(idTransaksiBaru, bayar, kembalian);

            if (transaksiSukses) {
                // Buka halaman struk dengan copy items
                bukaHalamanStruk(idTransaksiBaru, itemsForStruk, totalHarga, bayar, kembalian);

                // Reset keranjang setelah berhasil
                handleReset();
            }

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Format bayar tidak valid!");
        }
    }

    private boolean simpanTransaksi(String idTransaksi, double bayar, double kembalian) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            System.out.println("Saving transaction with ID: " + idTransaksi);

            // 1. Simpan ke tabel transaksi
            String insertTransaksi = "INSERT INTO transaksi (id_transaksi, id, tanggal_transaksi, status, total_harga) VALUES (?, ?, CURRENT_DATE, ?, ?)";
            PreparedStatement transaksiStmt = conn.prepareStatement(insertTransaksi);
            transaksiStmt.setString(1, idTransaksi);
            transaksiStmt.setInt(2, Session.getLoggedInPegawaiId());
            transaksiStmt.setString(3, "1"); // Status completed
            transaksiStmt.setDouble(4, totalHarga);

            int transaksiResult = transaksiStmt.executeUpdate();
            System.out.println("Transaction insert result: " + transaksiResult);

            // 2. Generate ID untuk struk
            String idStruk = generateIdStruk();

            // 3. Simpan ke tabel struk dengan ID
            String insertStruk = "INSERT INTO struk (id_struk, id_transaksi, tanggal_cetak, total_harga, jumlah_bayar, kembalian) VALUES (?, ?, CURRENT_DATE, ?, ?, ?)";
            PreparedStatement strukStmt = conn.prepareStatement(insertStruk);
            strukStmt.setString(1, idStruk);
            strukStmt.setString(2, idTransaksi);
            strukStmt.setDouble(3, totalHarga);
            strukStmt.setDouble(4, bayar);
            strukStmt.setDouble(5, kembalian);

            int strukResult = strukStmt.executeUpdate();
            System.out.println("Struk insert result: " + strukResult);

            // 4. Update stok barang (opsional)
            for (Item item : keranjang) {
                try {
                    PreparedStatement updateStok = conn.prepareStatement("UPDATE barang SET stok = stok - ? WHERE kode_barang = ?");
                    updateStok.setInt(1, item.getJumlah());
                    updateStok.setString(2, item.getKodeBarang());
                    int stokResult = updateStok.executeUpdate();
                    System.out.println("Stock update result for " + item.getKodeBarang() + ": " + stokResult);
                } catch (SQLException e) {
                    System.out.println("Warning: Could not update stock for " + item.getKodeBarang() + ": " + e.getMessage());
                }
            }

            conn.commit();
            System.out.println("Transaction committed successfully!");

            showAlert(Alert.AlertType.INFORMATION,
                    String.format("Transaksi berhasil!\nID: %s\nTotal: Rp %.0f\nBayar: Rp %.0f\nKembalian: Rp %.0f",
                            idTransaksi, totalHarga, bayar, kembalian));

            return true;

        } catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Gagal menyimpan transaksi:\n" + e.getMessage());
            return false;
        } catch (Exception e) {
            System.out.println("General Error: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error tidak terduga:\n" + e.getMessage());
            return false;
        }
    }

    // UPDATED: Method ini sekarang menerima items sebagai parameter
    private void bukaHalamanStruk(String idTransaksi, ObservableList<Item> items, double total, double bayar, double kembalian) {
        try {
            System.out.println("Opening struk window...");
            System.out.println("Items to pass: " + items.size());

            for (Item item : items) {
                System.out.println("- " + item.getNamaBarang() + " x" + item.getJumlah() + " = " + item.getSubtotal());
            }

            // Load FXML untuk halaman struk
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Struk.fxml"));
            Parent strukRoot = loader.load();

            // Get controller struk dan pass data
            StrukController strukController = loader.getController();
            strukController.setDataStruk(idTransaksi, items, total, bayar, kembalian);

            // Buat stage baru untuk struk
            Stage strukStage = new Stage();
            strukStage.setTitle("Struk Pembayaran - " + idTransaksi);
            strukStage.setScene(new Scene(strukRoot));
            strukStage.setResizable(false);

            // Show struk window
            strukStage.show();

            System.out.println("Struk window opened successfully!");

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Gagal membuka halaman struk: " + e.getMessage());
        }
    }

    private String generateIdTransaksi() {
        long timestamp = System.currentTimeMillis();
        return "TRX" + String.valueOf(timestamp).substring(8);
    }

    private String generateIdStruk() {
        long timestamp = System.currentTimeMillis();
        return "STR" + String.valueOf(timestamp).substring(8);
    }

    @FXML
    private void handleReset() {
        keranjang.clear();
        totalHarga = 0;
        updateTotal();
        bayarField.clear();
        clearInputBarang();
        kodeBarangField.requestFocus();
    }

    @FXML
    private void handleLogout() {
        try {
            // Clear session data
            Session.clearSession();

            // Close current stage
            Stage currentStage = (Stage) namaPegawaiLabel.getScene().getWindow();
            currentStage.close();

            // Start new login form
            FormLogin formLogin = new FormLogin();
            formLogin.start(new Stage());

            System.out.println("Logout successful, redirected to login form");

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Gagal logout: " + e.getMessage());
        }
    }

    @FXML
    private void handleKodeBarangInput(KeyEvent event) {
        String kode = kodeBarangField.getText().toUpperCase();
        if (kode.length() < 4) return;

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT nama_barang, harga_jual FROM barang WHERE kode_barang = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, kode);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                namaBarangField.setText(rs.getString("nama_barang"));
                hargaField.setText(String.valueOf(rs.getDouble("harga_jual")));
            } else {
                namaBarangField.setText("");
                hargaField.setText("");
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Gagal ambil data barang: " + e.getMessage());
        }
    }

    private void isiDataBarang(String kode) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT nama_barang, harga_jual FROM barang WHERE kode_barang = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, kode);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                namaBarangField.setText(rs.getString("nama_barang"));
                hargaField.setText(String.valueOf(rs.getDouble("harga_jual")));
            } else {
                namaBarangField.setText("");
                hargaField.setText("");
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Gagal ambil data barang: " + e.getMessage());
        }
    }

    private void setupHapusColumn() {
        Callback<TableColumn<Item, Void>, TableCell<Item, Void>> cellFactory = param -> new TableCell<>() {
            private final Button btn = new Button("Hapus");
            {
                btn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 10px; -fx-padding: 4 8;");
                btn.setOnAction(event -> {
                    Item item = getTableView().getItems().get(getIndex());
                    keranjang.remove(item);
                    totalHarga -= item.getSubtotal();
                    updateTotal();
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else setGraphic(btn);
            }
        };
        hapusColumn.setCellFactory(cellFactory);
    }

    private void clearInputBarang() {
        kodeBarangField.clear();
        namaBarangField.clear();
        hargaField.clear();
        jumlahField.clear();
    }

    private void updateTotal() {
        totalLabel.setText(String.format("Rp %.0f", totalHarga));
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.showAndWait();
    }

    // Item class
    public static class Item {
        private final String kodeBarang;
        private final String namaBarang;
        private final Double harga;
        private final Integer jumlah;
        private final Double subtotal;

        public Item(String kodeBarang, String namaBarang, Double harga, Integer jumlah, Double subtotal) {
            this.kodeBarang = kodeBarang;
            this.namaBarang = namaBarang;
            this.harga = harga;
            this.jumlah = jumlah;
            this.subtotal = subtotal;
        }

        public String getKodeBarang() { return kodeBarang; }
        public String getNamaBarang() { return namaBarang; }
        public Double getHarga() { return harga; }
        public Integer getJumlah() { return jumlah; }
        public Double getSubtotal() { return subtotal; }
    }
}