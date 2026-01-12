import javafx.beans.property.*;

public class Pulsa {

    private IntegerProperty id;
    private StringProperty nama;
    private IntegerProperty nomer;
    private IntegerProperty harga;

    public Pulsa(int id, String nama, int nomer, int harga) {
        this.id = new SimpleIntegerProperty(id);
        this.nama = new SimpleStringProperty(nama);
        this.nomer = new SimpleIntegerProperty(nomer);
        this.harga = new SimpleIntegerProperty(harga);
    }

    // Getter normal
    public int getId() { return id.get(); }
    public String getNama() { return nama.get(); }
    public int getNomer() { return nomer.get(); }
    public int getHarga() { return harga.get(); }

    // Property getter untuk TableView
    public IntegerProperty idProperty() { return id; }
    public StringProperty namaProperty() { return nama; }
    public IntegerProperty nomerProperty() { return nomer; }
    public IntegerProperty hargaProperty() { return harga; }
}
