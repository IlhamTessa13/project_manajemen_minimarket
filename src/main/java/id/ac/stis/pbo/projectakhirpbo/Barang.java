
package id.ac.stis.pbo.projectakhirpbo;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Barang {
    private final StringProperty kode;
    private final StringProperty nama;
    private final IntegerProperty stok;
    private final DoubleProperty hargaAsli;
    private final DoubleProperty hargaJual;

    public Barang(String kode, String nama, int stok, double hargaAsli, double hargaJual) {
        this.kode = new SimpleStringProperty(kode);
        this.nama = new SimpleStringProperty(nama);
        this.stok = new SimpleIntegerProperty(stok);
        this.hargaAsli = new SimpleDoubleProperty(hargaAsli);
        this.hargaJual = new SimpleDoubleProperty(hargaJual);
    }

    public StringProperty kodeProperty() {
        return this.kode;
    }

    public StringProperty namaProperty() {
        return this.nama;
    }

    public IntegerProperty stokProperty() {
        return this.stok;
    }

    public DoubleProperty hargaAsliProperty() {
        return this.hargaAsli;
    }

    public DoubleProperty hargaJualProperty() {
        return this.hargaJual;
    }

    public String getKode() {
        return (String)this.kode.get();
    }

    public String getNama() {
        return (String)this.nama.get();
    }

    public int getStok() {
        return this.stok.get();
    }

    public double getHargaAsli() {
        return this.hargaAsli.get();
    }

    public double getHargaJual() {
        return this.hargaJual.get();
    }

    public void setKode(String kode) {
        this.kode.set(kode);
    }

    public void setNama(String nama) {
        this.nama.set(nama);
    }

    public void setStok(int stok) {
        this.stok.set(stok);
    }

    public void setHargaAsli(double harga) {
        this.hargaAsli.set(harga);
    }

    public void setHargaJual(double harga) {
        this.hargaJual.set(harga);
    }
}
