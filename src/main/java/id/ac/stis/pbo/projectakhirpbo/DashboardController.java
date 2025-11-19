package id.ac.stis.pbo.projectakhirpbo;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;
import java.net.URL;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {

    @FXML private Label totalItemsLabel;
    @FXML private Label totalStockLabel;
    @FXML private Label totalValueLabel;
    @FXML private Label lowStockLabel;
    @FXML private VBox recentItemsContainer;

    private static final String url = "jdbc:mysql://localhost:3306/projectpbo";
    private static final String user = "root";
    private static final String password = "";
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadDashboardData();
    }

    private void loadDashboardData() {
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            loadStatistics(conn);
            loadRecentItems(conn);
        } catch (SQLException e) {
            e.printStackTrace();

            totalItemsLabel.setText("Error");
            totalStockLabel.setText("Error");
            totalValueLabel.setText("Error");
            lowStockLabel.setText("Error");
        }
    }

    private void loadStatistics(Connection conn) throws SQLException {
        // Query untuk mendapatkan statistik
        String statsQuery = """
            SELECT 
                COUNT(*) as total_items,
                SUM(stok) as total_stock,
                SUM(harga_jual * stok) as total_value,
                COUNT(CASE WHEN stok < 11 THEN 1 END) as low_stock_items
            FROM barang
        """;

        try (PreparedStatement stmt = conn.prepareStatement(statsQuery);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                totalItemsLabel.setText(String.valueOf(rs.getInt("total_items")));
                totalStockLabel.setText(String.valueOf(rs.getInt("total_stock")));

                // Format currency untuk total value
                double totalValue = rs.getDouble("total_value");
                NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
                totalValueLabel.setText(currencyFormat.format(totalValue).replace("IDR", ""));

                lowStockLabel.setText(String.valueOf(rs.getInt("low_stock_items")));
            }
        }
    }

    private void loadRecentItems(Connection conn) throws SQLException {
        String recentItemsQuery = "SELECT nama_barang, stok, harga_jual FROM barang ORDER BY kode_barang DESC LIMIT 5";

        try (PreparedStatement stmt = conn.prepareStatement(recentItemsQuery);
             ResultSet rs = stmt.executeQuery()) {

            recentItemsContainer.getChildren().clear();

            while (rs.next()) {
                HBox itemBox = createRecentItemBox(
                        rs.getString("nama_barang"),
                        rs.getInt("stok"),
                        rs.getDouble("harga_jual")
                );
                recentItemsContainer.getChildren().add(itemBox);
            }
        }
    }

    private HBox createRecentItemBox(String namaBarang, int stok, double harga) {
        HBox itemBox = new HBox();
        itemBox.setSpacing(10);
        itemBox.setPadding(new Insets(10));
        itemBox.setStyle("-fx-background-color: white; -fx-background-radius: 5;");

        Label namaLabel = new Label(namaBarang);
        namaLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #333;");
        namaLabel.setPrefWidth(150);

        Label stokLabel = new Label("Stok: " + stok);
        stokLabel.setStyle("-fx-text-fill: #666;");
        stokLabel.setPrefWidth(80);

        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        Label hargaLabel = new Label(currencyFormat.format(harga).replace("IDR", "Rp"));
        hargaLabel.setStyle("-fx-text-fill: #666;");

        itemBox.getChildren().addAll(namaLabel, stokLabel, hargaLabel);

        return itemBox;
    }
}
