import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MakananCRUD {

    private static TableView<Makanan> table = new TableView<>();
    private static ObservableList<Makanan> makananList = FXCollections.observableArrayList();

    public static void show() {
        Stage stage = new Stage();
        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        // Kolom tabel
        TableColumn<Makanan, String> colNama = new TableColumn<>("Nama");
        colNama.setCellValueFactory(data -> data.getValue().namaProperty());

        TableColumn<Makanan, Integer> colStock = new TableColumn<>("Stock");
        colStock.setCellValueFactory(data -> data.getValue().stockProperty().asObject());

        TableColumn<Makanan, Integer> colHarga = new TableColumn<>("Harga");
        colHarga.setCellValueFactory(data -> data.getValue().hargaProperty().asObject());

        table.getColumns().addAll(colNama, colStock, colHarga);
        table.setItems(makananList);

        // Tombol CRUD
        Button addButton = new Button("Tambah");
        Button editButton = new Button("Edit");
        Button deleteButton = new Button("Hapus");

        HBox buttonBox = new HBox(10, addButton, editButton, deleteButton);

        addButton.setOnAction(e -> showAddForm());
        editButton.setOnAction(e -> showEditForm());
        deleteButton.setOnAction(e -> deleteData());

        root.getChildren().addAll(table, buttonBox);

        stage.setScene(new Scene(root, 600, 400));
        stage.setTitle("CRUD Makanan (Tanpa ID)");
        stage.show();

        loadData();
    }

    private static void loadData() {
        makananList.clear();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT nama, stock, harga FROM makanan")) {

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                makananList.add(new Makanan(
                        rs.getString("nama"),
                        rs.getInt("stock"),
                        rs.getInt("harga")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void showAddForm() {
        Stage form = new Stage();
        form.setTitle("Tambah Makanan");

        GridPane grid = createFormLayout();

        TextField namaField = new TextField();
        TextField stockField = new TextField();
        TextField hargaField = new TextField();

        grid.add(new Label("Nama:"), 0, 0);
        grid.add(namaField, 1, 0);
        grid.add(new Label("Stock:"), 0, 1);
        grid.add(stockField, 1, 1);
        grid.add(new Label("Harga:"), 0, 2);
        grid.add(hargaField, 1, 2);

        Button save = new Button("Simpan");
        save.setOnAction(e -> {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                         "INSERT INTO makanan (nama, stock, harga) VALUES (?, ?, ?)"
                 )) {
                stmt.setString(1, namaField.getText());
                stmt.setInt(2, Integer.parseInt(stockField.getText()));
                stmt.setInt(3, Integer.parseInt(hargaField.getText()));
                stmt.executeUpdate();
                loadData();
                form.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        VBox root = new VBox(10, grid, save);
        root.setPadding(new Insets(10));
        form.setScene(new Scene(root, 300, 200));
        form.show();
    }

    private static void showEditForm() {
        Makanan selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Pilih Makanan", "Pilih data yang ingin diedit");
            return;
        }

        Stage form = new Stage();
        form.setTitle("Edit Makanan");

        GridPane grid = createFormLayout();

        TextField namaField = new TextField(selected.getNama());
        TextField stockField = new TextField(String.valueOf(selected.getStock()));
        TextField hargaField = new TextField(String.valueOf(selected.getHarga()));

        grid.add(new Label("Nama:"), 0, 0);
        grid.add(namaField, 1, 0);
        grid.add(new Label("Stock:"), 0, 1);
        grid.add(stockField, 1, 1);
        grid.add(new Label("Harga:"), 0, 2);
        grid.add(hargaField, 1, 2);

        Button save = new Button("Simpan");
        save.setOnAction(e -> {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                         "UPDATE makanan SET nama=?, stock=?, harga=? WHERE nama=?"
                 )) {
                stmt.setString(1, namaField.getText());
                stmt.setInt(2, Integer.parseInt(stockField.getText()));
                stmt.setInt(3, Integer.parseInt(hargaField.getText()));
                stmt.setString(4, selected.getNama());
                stmt.executeUpdate();
                loadData();
                form.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        VBox root = new VBox(10, grid, save);
        root.setPadding(new Insets(10));
        form.setScene(new Scene(root, 300, 200));
        form.show();
    }

    private static void deleteData() {
        Makanan selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Pilih Makanan", "Pilih data yang ingin dihapus");
            return;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM makanan WHERE nama=?")) {
            stmt.setString(1, selected.getNama());
            stmt.executeUpdate();
            loadData();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static GridPane createFormLayout() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        return grid;
    }

    private static void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
