package id.ac.stis.pbo.projectakhirpbo;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.ResourceBundle;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class ManagerController implements Initializable {

    @FXML
    private StackPane contentPane;

    @FXML
    private Label dashboardLabel;

    @FXML
    private VBox pegawaiContainer;

    @FXML
    private VBox laporanPenjualanContainer;

    @FXML
    private VBox laporanStokContainer;

    @FXML
    private TableView<PegawaiRecord> pegawaiTableView;

    @FXML
    private TableView<LaporanPenjualanRecord> laporanPenjualanTableView;

    @FXML
    private TableView<LaporanStokRecord> laporanStokTableView;

    // Pegawai Table Columns
    @FXML
    private TableColumn<PegawaiRecord, String> colId;

    @FXML
    private TableColumn<PegawaiRecord, String> colNama;

    @FXML
    private TableColumn<PegawaiRecord, String> colRole;

    @FXML
    private TableColumn<PegawaiRecord, String> colJk;

    @FXML
    private TableColumn<PegawaiRecord, Double> colGaji;

    @FXML
    private TableColumn<PegawaiRecord, String> colTelp;

    @FXML
    private TableColumn<PegawaiRecord, Void> colAksi;

    // Laporan Penjualan Table Columns
    @FXML
    private TableColumn<LaporanPenjualanRecord, String> colIdTransaksi;

    @FXML
    private TableColumn<LaporanPenjualanRecord, Date> colTanggalTransaksi;

    @FXML
    private TableColumn<LaporanPenjualanRecord, String> colStatus;

    @FXML
    private TableColumn<LaporanPenjualanRecord, Double> colTotalHarga;

    // Laporan Stok Table Columns (updated untuk struktur database)
    @FXML
    private TableColumn<LaporanStokRecord, String> colKodeBarang;

    @FXML
    private TableColumn<LaporanStokRecord, String> colNamaBarang;

    @FXML
    private TableColumn<LaporanStokRecord, Integer> colStok;

    @FXML
    private TableColumn<LaporanStokRecord, Double> colHargaAsli;

    @FXML
    private TableColumn<LaporanStokRecord, Double> colHargaJual;

    @FXML
    private TableColumn<LaporanStokRecord, String> colStatusStok;

    @FXML
    private Button btnTambahPegawai;

    @FXML
    private Button btnRefreshLaporan;

    @FXML
    private Button btnRefreshStok;

    // Summary Labels - Penjualan
    @FXML
    private Label totalTransaksiLabel;

    @FXML
    private Label totalPendapatanLabel;

    @FXML
    private Label transaksiHariIniLabel;

    // Summary Labels - Stok
    @FXML
    private Label totalBarangLabel;

    @FXML
    private Label totalStokLabel;

    @FXML
    private Label stokRendahLabel;

    // Summary Labels - Pegawai
    @FXML
    private Label totalPegawaiLabel;

    @FXML
    private Label totalManagerLabel;

    @FXML
    private Label totalGudangLabel;

    @FXML
    private Label totalKasirLabel;

    @FXML
    private Button btnRefreshPegawai;

    // Record untuk data pegawai
    public static class PegawaiRecord {
        private final String id;
        private final String nama;
        private final String role;
        private final String jenisKelamin;
        private final double gaji;
        private final String noTelp;

        public PegawaiRecord(String id, String nama, String role, String jenisKelamin, double gaji, String noTelp) {
            this.id = id;
            this.nama = nama;
            this.role = role;
            this.jenisKelamin = jenisKelamin;
            this.gaji = gaji;
            this.noTelp = noTelp;
        }

        public String getId() { return id; }
        public String getNama() { return nama; }
        public String getRole() { return role; }
        public String getJenisKelamin() { return jenisKelamin; }
        public double getGaji() { return gaji; }
        public String getNoTelp() { return noTelp; }
    }

    // Record untuk laporan penjualan (sesuai struktur database)
    public static class LaporanPenjualanRecord {
        private final String idTransaksi;
        private final Date tanggalTransaksi;
        private final String status;
        private final double totalHarga;
        private final String pegawaiId;

        public LaporanPenjualanRecord(String idTransaksi, Date tanggalTransaksi, int statusInt, double totalHarga, String pegawaiId) {
            this.idTransaksi = idTransaksi;
            this.tanggalTransaksi = tanggalTransaksi;
            this.status = statusInt == 1 ? "Selesai" : "Pending";
            this.totalHarga = totalHarga;
            this.pegawaiId = pegawaiId;
        }

        public String getIdTransaksi() { return idTransaksi; }
        public Date getTanggalTransaksi() { return tanggalTransaksi; }
        public String getStatus() { return status; }
        public double getTotalHarga() { return totalHarga; }
        public String getPegawaiId() { return pegawaiId; }
    }

    // Record untuk laporan stok (sesuai struktur database)
    public static class LaporanStokRecord {
        private final String kodeBarang;
        private final String namaBarang;
        private final int stok;
        private final double hargaAsli;
        private final double hargaJual;
        private final String statusStok;

        public LaporanStokRecord(String kodeBarang, String namaBarang, int stok, double hargaAsli, double hargaJual) {
            this.kodeBarang = kodeBarang;
            this.namaBarang = namaBarang;
            this.stok = stok;
            this.hargaAsli = hargaAsli;
            this.hargaJual = hargaJual;

            // Tentukan status stok berdasarkan jumlah
            if (stok == 0) {
                this.statusStok = "Habis";
            } else if (stok < 11) {
                this.statusStok = "Rendah";
            } else if (stok < 50) {
                this.statusStok = "Normal";
            } else {
                this.statusStok = "Tinggi";
            }
        }

        public String getKodeBarang() { return kodeBarang; }
        public String getNamaBarang() { return namaBarang; }
        public int getStok() { return stok; }
        public double getHargaAsli() { return hargaAsli; }
        public double getHargaJual() { return hargaJual; }
        public String getStatusStok() { return statusStok; }
    }

    // Tambahkan field untuk tracking active button
    private Button currentActiveButton = null;

    @FXML
    private Button btnKelolaPegawai;

    @FXML
    private Button btnLaporanPenjualan;

    @FXML
    private Button btnLaporanStok;

    @FXML
    private Button btnLogout;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("Initialize method called");
        setupPegawaiTable();
        setupLaporanPenjualanTable();
        setupLaporanStokTable();
        testDatabaseConnection();

        // Langsung tampilkan Kelola Pegawai sebagai default
        showPegawai();
    }

    private void testDatabaseConnection() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("✅ Database connection successful");

                String testSql = "SELECT COUNT(*) as total FROM pegawai";
                try (PreparedStatement pstmt = conn.prepareStatement(testSql);
                     ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        int total = rs.getInt("total");
                        System.out.println("📊 Total records in pegawai table: " + total);
                    }
                }
            } else {
                System.out.println("❌ Database connection failed");
            }
        } catch (SQLException e) {
            System.out.println("❌ Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void setupPegawaiTable() {
        System.out.println("Setting up pegawai table...");

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        colJk.setCellValueFactory(new PropertyValueFactory<>("jenisKelamin"));
        colGaji.setCellValueFactory(new PropertyValueFactory<>("gaji"));
        colTelp.setCellValueFactory(new PropertyValueFactory<>("noTelp"));

        colGaji.setCellFactory(column -> new TableCell<PegawaiRecord, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("Rp %.0f", item));
                }
            }
        });

        colAksi.setCellFactory(param -> new TableCell<>() {
            private final Button btnEdit = new Button("Edit");
            private final Button btnHapus = new Button("Hapus");
            private final HBox pane = new HBox(5, btnEdit, btnHapus);

            {
                btnEdit.setOnAction(event -> {
                    PegawaiRecord pegawai = getTableView().getItems().get(getIndex());
                    showEditPegawaiDialog(pegawai);
                });

                btnHapus.setOnAction(event -> {
                    PegawaiRecord pegawai = getTableView().getItems().get(getIndex());
                    hapusPegawai(pegawai);
                });

                btnEdit.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 10px; -fx-padding: 4px 8px;");
                btnHapus.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 10px; -fx-padding: 4px 8px;");
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(pane);
                }
            }
        });

        System.out.println("Pegawai table setup completed");
    }

    private void setupLaporanPenjualanTable() {
        System.out.println("Setting up laporan penjualan table...");

        colIdTransaksi.setCellValueFactory(new PropertyValueFactory<>("idTransaksi"));
        colTanggalTransaksi.setCellValueFactory(new PropertyValueFactory<>("tanggalTransaksi"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colTotalHarga.setCellValueFactory(new PropertyValueFactory<>("totalHarga"));

        // Format kolom total harga
        colTotalHarga.setCellFactory(column -> new TableCell<LaporanPenjualanRecord, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("Rp %.0f", item));
                }
            }
        });

        // Format kolom tanggal
        colTanggalTransaksi.setCellFactory(column -> new TableCell<LaporanPenjualanRecord, Date>() {
            @Override
            protected void updateItem(Date item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                }
            }
        });

        // Format kolom status dengan warna
        colStatus.setCellFactory(column -> new TableCell<LaporanPenjualanRecord, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    switch (item.toLowerCase()) {
                        case "selesai":
                            setStyle("-fx-background-color: #d4edda; -fx-text-fill: #155724;");
                            break;
                        case "pending":
                            setStyle("-fx-background-color: #fff3cd; -fx-text-fill: #856404;");
                            break;
                        default:
                            setStyle("");
                    }
                }
            }
        });

        System.out.println("Laporan penjualan table setup completed");
    }

    private void setupLaporanStokTable() {
        System.out.println("Setting up laporan stok table...");

        colKodeBarang.setCellValueFactory(new PropertyValueFactory<>("kodeBarang"));
        colNamaBarang.setCellValueFactory(new PropertyValueFactory<>("namaBarang"));
        colStok.setCellValueFactory(new PropertyValueFactory<>("stok"));
        colHargaAsli.setCellValueFactory(new PropertyValueFactory<>("hargaAsli"));
        colHargaJual.setCellValueFactory(new PropertyValueFactory<>("hargaJual"));
        colStatusStok.setCellValueFactory(new PropertyValueFactory<>("statusStok"));

        // Format kolom harga asli
        colHargaAsli.setCellFactory(column -> new TableCell<LaporanStokRecord, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("Rp %.0f", item));
                }
            }
        });

        // Format kolom harga jual
        colHargaJual.setCellFactory(column -> new TableCell<LaporanStokRecord, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("Rp %.0f", item));
                }
            }
        });

        // Format kolom stok dengan warna
        colStok.setCellFactory(column -> new TableCell<LaporanStokRecord, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(String.valueOf(item));
                    if (item == 0) {
                        setStyle("-fx-background-color: #f8d7da; -fx-text-fill: #721c24; -fx-font-weight: bold;");
                    } else if (item < 11) {
                        setStyle("-fx-background-color: #fff3cd; -fx-text-fill: #856404; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #155724;");
                    }
                }
            }
        });

        // Format kolom status stok dengan warna
        colStatusStok.setCellFactory(column -> new TableCell<LaporanStokRecord, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    switch (item.toLowerCase()) {
                        case "habis":
                            setStyle("-fx-background-color: #f8d7da; -fx-text-fill: #721c24; -fx-font-weight: bold;");
                            break;
                        case "rendah":
                            setStyle("-fx-background-color: #fff3cd; -fx-text-fill: #856404; -fx-font-weight: bold;");
                            break;
                        case "normal":
                            setStyle("-fx-background-color: #d1ecf1; -fx-text-fill: #0c5460;");
                            break;
                        case "tinggi":
                            setStyle("-fx-background-color: #d4edda; -fx-text-fill: #155724;");
                            break;
                        default:
                            setStyle("");
                    }
                }
            }
        });

        System.out.println("Laporan stok table setup completed");
    }

    // Method untuk set active button
    private void setActiveButton(Button button) {
        // Reset semua button
        if (currentActiveButton != null) {
            currentActiveButton.getStyleClass().remove("nav-button-active");
        }

        // Set button yang aktif
        if (button != null && button != btnLogout) {
            button.getStyleClass().add("nav-button-active");
            currentActiveButton = button;
        }
    }

    @FXML
    private void showPegawai() {
        System.out.println("=== SHOW PEGAWAI CALLED ===");
        hideAllComponents();
        pegawaiContainer.setVisible(true);
        loadPegawaiData();
        loadPegawaiSummaryData(); // Tambahkan ini
        setActiveButton(btnKelolaPegawai);
    }

    @FXML
    private void showLaporanPenjualan() {
        System.out.println("=== SHOW LAPORAN PENJUALAN CALLED ===");
        hideAllComponents();
        laporanPenjualanContainer.setVisible(true);
        loadLaporanPenjualanData();
        loadSummaryData();
        setActiveButton(btnLaporanPenjualan);
    }

    @FXML
    private void showLaporanStok() {
        System.out.println("=== SHOW LAPORAN STOK CALLED ===");
        hideAllComponents();
        laporanStokContainer.setVisible(true);
        loadLaporanStokData();
        loadStokSummaryData();
        setActiveButton(btnLaporanStok);
    }

    @FXML
    private void refreshLaporanPenjualan() {
        System.out.println("Refreshing laporan penjualan...");
        loadLaporanPenjualanData();
        loadSummaryData();
    }

    @FXML
    private void refreshLaporanStok() {
        System.out.println("Refreshing laporan stok...");
        loadLaporanStokData();
        loadStokSummaryData();
    }

    @FXML
    private void refreshPegawaiData() {
        System.out.println("Refreshing pegawai data...");
        loadPegawaiData();
        loadPegawaiSummaryData();
    }

    private void hideAllComponents() {
        pegawaiContainer.setVisible(false);
        laporanPenjualanContainer.setVisible(false);
        laporanStokContainer.setVisible(false);

        contentPane.getChildren().removeIf(node ->
                node != pegawaiContainer &&
                        node != laporanPenjualanContainer &&
                        node != laporanStokContainer
        );
    }

    private void loadPegawaiData() {
        System.out.println("=== LOADING PEGAWAI DATA ===");

        ObservableList<PegawaiRecord> listPegawai = FXCollections.observableArrayList();
        String sql = "SELECT id, nama_pegawai, role, jenis_kelamin, gaji, no_telephone FROM pegawai";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                String id = rs.getString("id");
                String nama = rs.getString("nama_pegawai");
                String role = rs.getString("role");
                boolean jkBoolean = rs.getBoolean("jenis_kelamin");
                String jenisKelamin = jkBoolean ? "Laki-laki" : "Perempuan";
                double gaji = rs.getDouble("gaji");
                String noTelp = String.valueOf(rs.getInt("no_telephone"));

                PegawaiRecord pegawai = new PegawaiRecord(id, nama, role, jenisKelamin, gaji, noTelp);
                listPegawai.add(pegawai);
            }

        } catch (SQLException e) {
            System.out.println("❌ SQL Error: " + e.getMessage());
            DatabaseConnection.showAlert("Koneksi Gagal", "Tidak dapat memuat data pegawai.\nError: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        pegawaiTableView.setItems(listPegawai);
        pegawaiTableView.refresh();
    }

    private void loadLaporanPenjualanData() {
        System.out.println("=== LOADING LAPORAN PENJUALAN DATA ===");

        ObservableList<LaporanPenjualanRecord> listLaporan = FXCollections.observableArrayList();
        String sql = "SELECT id_transaksi, tanggal_transaksi, status, total_harga, id FROM transaksi ORDER BY tanggal_transaksi DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                String idTransaksi = rs.getString("id_transaksi");
                Date tanggalTransaksi = rs.getDate("tanggal_transaksi");
                int status = rs.getInt("status");
                double totalHarga = rs.getDouble("total_harga");
                String pegawaiId = rs.getString("id");

                LaporanPenjualanRecord laporan = new LaporanPenjualanRecord(idTransaksi, tanggalTransaksi, status, totalHarga, pegawaiId);
                listLaporan.add(laporan);
            }

            System.out.println("Total transaksi loaded: " + listLaporan.size());

        } catch (SQLException e) {
            System.out.println("❌ SQL Error: " + e.getMessage());
            DatabaseConnection.showAlert("Koneksi Gagal", "Tidak dapat memuat data laporan penjualan.\nError: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        laporanPenjualanTableView.setItems(listLaporan);
        laporanPenjualanTableView.refresh();
    }

    private void loadLaporanStokData() {
        System.out.println("=== LOADING LAPORAN STOK DATA ===");

        ObservableList<LaporanStokRecord> listStok = FXCollections.observableArrayList();
        String sql = "SELECT kode_barang, nama_barang, stok, harga_asli, harga_jual FROM barang ORDER BY nama_barang";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                String kodeBarang = rs.getString("kode_barang");
                String namaBarang = rs.getString("nama_barang");
                int stok = rs.getInt("stok");
                double hargaAsli = rs.getDouble("harga_asli");
                double hargaJual = rs.getDouble("harga_jual");

                LaporanStokRecord stokRecord = new LaporanStokRecord(kodeBarang, namaBarang, stok, hargaAsli, hargaJual);
                listStok.add(stokRecord);
            }

            System.out.println("Total barang loaded: " + listStok.size());

        } catch (SQLException e) {
            System.out.println("❌ SQL Error: " + e.getMessage());
            DatabaseConnection.showAlert("Koneksi Gagal", "Tidak dapat memuat data laporan stok.\nError: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        laporanStokTableView.setItems(listStok);
        laporanStokTableView.refresh();
    }

    private void loadSummaryData() {
        System.out.println("=== LOADING SUMMARY DATA ===");

        try (Connection conn = DatabaseConnection.getConnection()) {

            // Total Transaksi
            String sqlTotal = "SELECT COUNT(*) as total FROM transaksi";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlTotal);
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    totalTransaksiLabel.setText(String.valueOf(rs.getInt("total")));
                }
            }

            // Total Pendapatan (status = 1 berarti selesai)
            String sqlPendapatan = "SELECT SUM(total_harga) as total_pendapatan FROM transaksi WHERE status = 1";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlPendapatan);
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    double totalPendapatan = rs.getDouble("total_pendapatan");
                    totalPendapatanLabel.setText(String.format("Rp %.0f", totalPendapatan));
                }
            }

            // Transaksi Hari Ini
            String sqlHariIni = "SELECT COUNT(*) as total_hari_ini FROM transaksi WHERE DATE(tanggal_transaksi) = CURDATE()";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlHariIni);
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    transaksiHariIniLabel.setText(String.valueOf(rs.getInt("total_hari_ini")));
                }
            }

        } catch (SQLException e) {
            System.out.println("❌ SQL Error loading summary: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadStokSummaryData() {
        System.out.println("=== LOADING STOK SUMMARY DATA ===");

        try (Connection conn = DatabaseConnection.getConnection()) {

            // Total Barang
            String sqlTotalBarang = "SELECT COUNT(*) as total FROM barang";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlTotalBarang);
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    totalBarangLabel.setText(String.valueOf(rs.getInt("total")));
                }
            }

            // Total Stok
            String sqlTotalStok = "SELECT SUM(stok) as total_stok FROM barang";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlTotalStok);
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    totalStokLabel.setText(String.valueOf(rs.getInt("total_stok")));
                }
            }

            // Stok Rendah
            String sqlStokRendah = "SELECT COUNT(*) as stok_rendah FROM barang WHERE stok < 11";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlStokRendah);
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    stokRendahLabel.setText(String.valueOf(rs.getInt("stok_rendah")));
                }
            }

        } catch (SQLException e) {
            System.out.println("❌ SQL Error loading stok summary: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadPegawaiSummaryData() {
        System.out.println("=== LOADING PEGAWAI SUMMARY DATA ===");

        try (Connection conn = DatabaseConnection.getConnection()) {

            // Total Pegawai
            String sqlTotal = "SELECT COUNT(*) as total FROM pegawai";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlTotal);
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    totalPegawaiLabel.setText(String.valueOf(rs.getInt("total")));
                }
            }

            // Total Manager
            String sqlManager = "SELECT COUNT(*) as total_manager FROM pegawai WHERE role = 'manager'";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlManager);
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    totalManagerLabel.setText(String.valueOf(rs.getInt("total_manager")));
                }
            }

            // Total Gudang
            String sqlGudang = "SELECT COUNT(*) as total_gudang FROM pegawai WHERE role = 'gudang'";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlGudang);
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    totalGudangLabel.setText(String.valueOf(rs.getInt("total_gudang")));
                }
            }

            // Total Kasir
            String sqlKasir = "SELECT COUNT(*) as total_kasir FROM pegawai WHERE role = 'kasir'";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlKasir);
                 ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    totalKasirLabel.setText(String.valueOf(rs.getInt("total_kasir")));
                }
            }

            System.out.println("Pegawai summary data loaded successfully");

        } catch (SQLException e) {
            System.out.println("❌ SQL Error loading pegawai summary: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Existing methods for pegawai management...
    @FXML
    private void showTambahPegawaiDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Tambah Pegawai Baru");
        dialog.setHeaderText("Masukkan data pegawai baru");

        ButtonType simpanButtonType = new ButtonType("Simpan", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(simpanButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField idField = new TextField();
        idField.setPromptText("Masukkan ID pegawai (untuk login)");

        TextField namaField = new TextField();
        namaField.setPromptText("Masukkan nama lengkap pegawai");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Masukkan password untuk login");

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Konfirmasi password");

        ComboBox<String> roleComboBox = new ComboBox<>();
        roleComboBox.getItems().addAll("manager", "kasir", "gudang");
        roleComboBox.setPromptText("Pilih role");

        ComboBox<String> jenisKelaminComboBox = new ComboBox<>();
        jenisKelaminComboBox.getItems().addAll("Laki-laki", "Perempuan");
        jenisKelaminComboBox.setPromptText("Pilih jenis kelamin");

        TextField gajiField = new TextField();
        gajiField.setPromptText("Masukkan gaji (contoh: 5000000)");

        TextField telpField = new TextField();
        telpField.setPromptText("Masukkan nomor telepon");

        grid.add(new Label("ID Pegawai:"), 0, 0);
        grid.add(idField, 1, 0);
        grid.add(new Label("Nama Pegawai:"), 0, 1);
        grid.add(namaField, 1, 1);
        grid.add(new Label("Password:"), 0, 2);
        grid.add(passwordField, 1, 2);
        grid.add(new Label("Konfirmasi Password:"), 0, 3);
        grid.add(confirmPasswordField, 1, 3);
        grid.add(new Label("Role:"), 0, 4);
        grid.add(roleComboBox, 1, 4);
        grid.add(new Label("Jenis Kelamin:"), 0, 5);
        grid.add(jenisKelaminComboBox, 1, 5);
        grid.add(new Label("Gaji:"), 0, 6);
        grid.add(gajiField, 1, 6);
        grid.add(new Label("No. Telepon:"), 0, 7);
        grid.add(telpField, 1, 7);

        Label infoLabel = new Label("ℹ️ ID Pegawai akan digunakan sebagai username untuk login");
        infoLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 10px;");
        grid.add(infoLabel, 1, 8);

        Label passwordInfoLabel = new Label("🔒 Password akan disimpan apa adanya (tidak di-hash)");
        passwordInfoLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 10px;");
        grid.add(passwordInfoLabel, 1, 9);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == simpanButtonType) {
            if (idField.getText().trim().isEmpty() ||
                    namaField.getText().trim().isEmpty() ||
                    passwordField.getText().isEmpty() ||
                    confirmPasswordField.getText().isEmpty() ||
                    roleComboBox.getValue() == null ||
                    jenisKelaminComboBox.getValue() == null ||
                    gajiField.getText().trim().isEmpty() ||
                    telpField.getText().trim().isEmpty()) {

                DatabaseConnection.showAlert("Input Error", "Semua field harus diisi!");
                return;
            }

            if (passwordField.getText().length() < 4) {
                DatabaseConnection.showAlert("Input Error", "Password minimal 4 karakter!");
                return;
            }

            if (!passwordField.getText().equals(confirmPasswordField.getText())) {
                DatabaseConnection.showAlert("Input Error", "Password dan konfirmasi password tidak sama!");
                return;
            }

            try {
                if (isIdExists(idField.getText().trim())) {
                    DatabaseConnection.showAlert("Input Error", "ID Pegawai sudah ada! Gunakan ID yang berbeda.");
                    return;
                }

                double gaji = Double.parseDouble(gajiField.getText().trim());
                if (gaji < 0) {
                    DatabaseConnection.showAlert("Input Error", "Gaji tidak boleh negatif!");
                    return;
                }

                int noTelp = Integer.parseInt(telpField.getText().trim());

                tambahPegawai(
                        idField.getText().trim(),
                        namaField.getText().trim(),
                        passwordField.getText(),
                        roleComboBox.getValue(),
                        jenisKelaminComboBox.getValue().equals("Laki-laki"),
                        gaji,
                        noTelp
                );

            } catch (NumberFormatException e) {
                DatabaseConnection.showAlert("Input Error", "Gaji dan nomor telepon harus berupa angka yang valid!");
            }
        }
    }

    private boolean isIdExists(String id) {
        String sql = "SELECT COUNT(*) FROM pegawai WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private void tambahPegawai(String id, String nama, String password, String role, boolean jenisKelamin, double gaji, int noTelp) {
        String sql = "INSERT INTO pegawai (id, nama_pegawai, password, role, jenis_kelamin, gaji, no_telephone) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);
            pstmt.setString(2, nama);
            pstmt.setString(3, password);
            pstmt.setString(4, role);
            pstmt.setBoolean(5, jenisKelamin);
            pstmt.setDouble(6, gaji);
            pstmt.setInt(7, noTelp);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                DatabaseConnection.showAlertSukses("Sukses",
                        "Pegawai baru berhasil ditambahkan!\n\n" +
                                "Username: " + id + "\n" +
                                "Password: " + password + "\n\n" +
                                "Pegawai dapat login menggunakan ID sebagai username dan password yang telah diset.");
                loadPegawaiData();
                loadPegawaiSummaryData(); // Tambahkan ini
            }

        } catch (SQLException e) {
            DatabaseConnection.showAlert("Gagal Tambah", "Gagal menambahkan pegawai.\nError: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void hapusPegawai(PegawaiRecord pegawai) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Konfirmasi Hapus");
        alert.setHeaderText("Anda yakin ingin menghapus pegawai ini?");
        alert.setContentText("Pegawai: " + pegawai.getNama() + " (ID: " + pegawai.getId() + ")\n\nData login pegawai juga akan dihapus!");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String sql = "DELETE FROM pegawai WHERE id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, pegawai.getId());
                int affectedRows = pstmt.executeUpdate();

                if (affectedRows > 0) {
                    DatabaseConnection.showAlertSukses("Sukses", "Data pegawai berhasil dihapus.");
                    loadPegawaiData();
                    loadPegawaiSummaryData(); // Tambahkan ini
                }
            } catch (SQLException e) {
                DatabaseConnection.showAlert("Gagal Hapus", "Gagal menghapus data.\nError: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void showEditPegawaiDialog(PegawaiRecord pegawai) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Data Pegawai");
        dialog.setHeaderText("Edit data pegawai: " + pegawai.getNama());

        ButtonType simpanButtonType = new ButtonType("Simpan", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(simpanButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField idField = new TextField(pegawai.getId());
        idField.setEditable(false);
        idField.setStyle("-fx-background-color: #f0f0f0;");

        TextField namaField = new TextField(pegawai.getNama());

        CheckBox changePasswordCheckBox = new CheckBox("Ubah Password");

        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("Masukkan password baru");
        newPasswordField.setDisable(true);

        PasswordField confirmNewPasswordField = new PasswordField();
        confirmNewPasswordField.setPromptText("Konfirmasi password baru");
        confirmNewPasswordField.setDisable(true);

        changePasswordCheckBox.setOnAction(e -> {
            boolean selected = changePasswordCheckBox.isSelected();
            newPasswordField.setDisable(!selected);
            confirmNewPasswordField.setDisable(!selected);
            if (!selected) {
                newPasswordField.clear();
                confirmNewPasswordField.clear();
            }
        });

        ComboBox<String> roleComboBox = new ComboBox<>();
        roleComboBox.getItems().addAll("manager", "kasir", "gudang");
        roleComboBox.setValue(pegawai.getRole());

        ComboBox<String> jenisKelaminComboBox = new ComboBox<>();
        jenisKelaminComboBox.getItems().addAll("Laki-laki", "Perempuan");
        jenisKelaminComboBox.setValue(pegawai.getJenisKelamin());

        TextField gajiField = new TextField(String.valueOf(pegawai.getGaji()));
        TextField telpField = new TextField(pegawai.getNoTelp());

        grid.add(new Label("ID Pegawai:"), 0, 0);
        grid.add(idField, 1, 0);
        grid.add(new Label("Nama Pegawai:"), 0, 1);
        grid.add(namaField, 1, 1);
        grid.add(changePasswordCheckBox, 1, 2);
        grid.add(new Label("Password Baru:"), 0, 3);
        grid.add(newPasswordField, 1, 3);
        grid.add(new Label("Konfirmasi Password:"), 0, 4);
        grid.add(confirmNewPasswordField, 1, 4);
        grid.add(new Label("Role:"), 0, 5);
        grid.add(roleComboBox, 1, 5);
        grid.add(new Label("Jenis Kelamin:"), 0, 6);
        grid.add(jenisKelaminComboBox, 1, 6);
        grid.add(new Label("Gaji:"), 0, 7);
        grid.add(gajiField, 1, 7);
        grid.add(new Label("No. Telepon:"), 0, 8);
        grid.add(telpField, 1, 8);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == simpanButtonType) {
            try {
                if (namaField.getText().trim().isEmpty() ||
                        roleComboBox.getValue() == null ||
                        jenisKelaminComboBox.getValue() == null ||
                        gajiField.getText().trim().isEmpty() ||
                        telpField.getText().trim().isEmpty()) {

                    DatabaseConnection.showAlert("Input Error", "Semua field harus diisi!");
                    return;
                }

                if (changePasswordCheckBox.isSelected()) {
                    if (newPasswordField.getText().isEmpty() || confirmNewPasswordField.getText().isEmpty()) {
                        DatabaseConnection.showAlert("Input Error", "Password baru harus diisi!");
                        return;
                    }

                    if (newPasswordField.getText().length() < 4) {
                        DatabaseConnection.showAlert("Input Error", "Password minimal 4 karakter!");
                        return;
                    }

                    if (!newPasswordField.getText().equals(confirmNewPasswordField.getText())) {
                        DatabaseConnection.showAlert("Input Error", "Password baru dan konfirmasi tidak sama!");
                        return;
                    }
                }

                double gaji = Double.parseDouble(gajiField.getText().trim());
                if (gaji < 0) {
                    DatabaseConnection.showAlert("Input Error", "Gaji tidak boleh negatif!");
                    return;
                }

                int noTelp = Integer.parseInt(telpField.getText().trim());

                String sql;
                if (changePasswordCheckBox.isSelected()) {
                    sql = "UPDATE pegawai SET nama_pegawai = ?, password = ?, role = ?, jenis_kelamin = ?, gaji = ?, no_telephone = ? WHERE id = ?";
                } else {
                    sql = "UPDATE pegawai SET nama_pegawai = ?, role = ?, jenis_kelamin = ?, gaji = ?, no_telephone = ? WHERE id = ?";
                }

                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement(sql)) {

                    pstmt.setString(1, namaField.getText().trim());

                    if (changePasswordCheckBox.isSelected()) {
                        pstmt.setString(2, newPasswordField.getText());
                        pstmt.setString(3, roleComboBox.getValue());
                        pstmt.setBoolean(4, jenisKelaminComboBox.getValue().equals("Laki-laki"));
                        pstmt.setDouble(5, gaji);
                        pstmt.setInt(6, noTelp);
                        pstmt.setString(7, pegawai.getId());
                    } else {
                        pstmt.setString(2, roleComboBox.getValue());
                        pstmt.setBoolean(3, jenisKelaminComboBox.getValue().equals("Laki-laki"));
                        pstmt.setDouble(4, gaji);
                        pstmt.setInt(5, noTelp);
                        pstmt.setString(6, pegawai.getId());
                    }

                    pstmt.executeUpdate();

                    String message = "Data pegawai berhasil diperbarui.";
                    if (changePasswordCheckBox.isSelected()) {
                        message += "\nPassword baru: " + newPasswordField.getText();
                    }

                    DatabaseConnection.showAlertSukses("Sukses", message);
                    loadPegawaiData();
                    loadPegawaiSummaryData(); // Tambahkan ini
                }
            } catch (NumberFormatException e) {
                DatabaseConnection.showAlert("Input Error", "Gaji dan nomor telepon harus berupa angka yang valid!");
            } catch (SQLException e) {
                DatabaseConnection.showAlert("Update Gagal", "Gagal memperbarui data.\nError: " + e.getMessage());
            }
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
}
