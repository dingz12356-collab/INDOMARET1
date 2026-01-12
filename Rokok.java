import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class Rokok {

    private SimpleStringProperty nama;
    private SimpleIntegerProperty stock;
    private SimpleIntegerProperty harga;

    public Rokok(String nama, int stock, int harga) {
        this.nama = new SimpleStringProperty(nama);
        this.stock = new SimpleIntegerProperty(stock);
        this.harga = new SimpleIntegerProperty(harga);
    }

    public String getNama() {
        return nama.get();
    }

    public int getStock() {
        return stock.get();
    }

    public int getHarga() {
        return harga.get();
    }

    public void setNama(String nama) {
        this.nama.set(nama);
    }

    public void setStock(int stock) {
        this.stock.set(stock);
    }

    public void setHarga(int harga) {
        this.harga.set(harga);
    }

    public SimpleStringProperty namaProperty() {
        return nama;
    }

    public SimpleIntegerProperty stockProperty() {
        return stock;
    }

    public SimpleIntegerProperty hargaProperty() {
        return harga;
    }
}
