package id.ac.stis.pbo.projectakhirpbo;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.print.PrinterJob;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class StrukController implements Initializable {

    @FXML private Label idTransaksiLabel;
    @FXML private Label tanggalLabel;
    @FXML private Label kasirLabel;
    @FXML private Label totalLabel;
    @FXML private Label bayarLabel;
    @FXML private Label kembalianLabel;

    @FXML private TableView<KasirController.Item> tabelStruk;
    @FXML private TableColumn<KasirController.Item, String> namaBarangColumn;
    @FXML private TableColumn<KasirController.Item, Integer> jumlahColumn;
    @FXML private TableColumn<KasirController.Item, Double> hargaColumn;
    @FXML private TableColumn<KasirController.Item, Double> subtotalColumn;

    @FXML private Button cetakButton;
    @FXML private Button tutupButton;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println("StrukController initialized!");

        // Setup table columns
        namaBarangColumn.setCellValueFactory(new PropertyValueFactory<>("namaBarang"));
        jumlahColumn.setCellValueFactory(new PropertyValueFactory<>("jumlah"));
        hargaColumn.setCellValueFactory(new PropertyValueFactory<>("harga"));
        subtotalColumn.setCellValueFactory(new PropertyValueFactory<>("subtotal"));

        // Format columns
        setupTableFormatting();

        // Set tanggal saat ini
        tanggalLabel.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
        kasirLabel.setText(Session.getNamaPegawai());
    }

    private void setupTableFormatting() {
        // Format jumlah column (center alignment)
        jumlahColumn.setCellFactory(column -> new TableCell<KasirController.Item, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                    setStyle("-fx-alignment: center; -fx-font-size: 11px;");
                }
            }
        });

        // Format harga column (right alignment)
        hargaColumn.setCellFactory(column -> new TableCell<KasirController.Item, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%.0f", item));
                    setStyle("-fx-alignment: center-right; -fx-font-size: 11px;");
                }
            }
        });

        // Format subtotal column (right alignment, bold)
        subtotalColumn.setCellFactory(column -> new TableCell<KasirController.Item, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%.0f", item));
                    setStyle("-fx-alignment: center-right; -fx-font-weight: bold; -fx-font-size: 11px;");
                }
            }
        });

        // Format nama barang column
        namaBarangColumn.setCellFactory(column -> new TableCell<KasirController.Item, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-font-size: 11px;");
                }
            }
        });
    }

    public void setDataStruk(String idTransaksi, ObservableList<KasirController.Item> items,
                             double total, double bayar, double kembalian) {

        System.out.println("=== SETTING STRUK DATA ===");
        System.out.println("ID Transaksi: " + idTransaksi);
        System.out.println("Items received: " + (items != null ? items.size() : "null"));
        System.out.println("Total: " + total);

        // Set labels
        idTransaksiLabel.setText(idTransaksi);
        totalLabel.setText(String.format("%.0f", total));
        bayarLabel.setText(String.format("%.0f", bayar));
        kembalianLabel.setText(String.format("%.0f", kembalian));

        // Set table items
        if (items != null && !items.isEmpty()) {
            System.out.println("Setting table items:");
            for (KasirController.Item item : items) {
                System.out.println("- " + item.getNamaBarang() + " x" + item.getJumlah() + " = " + item.getSubtotal());
            }
            tabelStruk.setItems(items);
            System.out.println("Table items set successfully!");
        } else {
            System.out.println("ERROR: No items to display!");
        }
    }

    @FXML
    private void handleCetak() {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null && job.showPrintDialog(cetakButton.getScene().getWindow())) {
            cetakButton.setVisible(false);
            tutupButton.setVisible(false);

            boolean success = job.printPage(tabelStruk.getParent());
            if (success) {
                job.endJob();
                System.out.println("Struk berhasil dicetak!");
            }

            cetakButton.setVisible(true);
            tutupButton.setVisible(true);
        }
    }

    @FXML
    private void handleTutup() {
        Stage stage = (Stage) tutupButton.getScene().getWindow();
        stage.close();
    }
}