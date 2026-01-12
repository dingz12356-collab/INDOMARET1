import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Minuman {
    private IntegerProperty id;
    private StringProperty nama;
    private IntegerProperty stock;
    private IntegerProperty harga;

    public Minuman(String nama, int stock, int harga) {
        this.nama = new SimpleStringProperty(nama);
        this.stock = new SimpleIntegerProperty(stock);
        this.harga = new SimpleIntegerProperty(harga);
    }

    public String getNama() { return nama.get(); }
    public StringProperty namaProperty() { return nama; }

    public int getStock() { return stock.get(); }
    public IntegerProperty stockProperty() { return stock; }

    public int getHarga() { return harga.get(); }
    public IntegerProperty hargaProperty() { return harga; }
}
