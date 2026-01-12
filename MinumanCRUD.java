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

public class MinumanCRUD {

    private static TableView<Minuman> table = new TableView<>();
    private static ObservableList<Minuman> minumanList = FXCollections.observableArrayList();

    public static void show() {
        Stage stage = new Stage();
        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        // Kolom tabel

        TableColumn<Minuman, String> colNama = new TableColumn<>("Nama");
        colNama.setCellValueFactory(data -> data.getValue().namaProperty());

        TableColumn<Minuman, Integer> colStock = new TableColumn<>("Stock");
        colStock.setCellValueFactory(data -> data.getValue().stockProperty().asObject());

        TableColumn<Minuman, Integer> colHarga = new TableColumn<>("Harga");
        colHarga.setCellValueFactory(data -> data.getValue().hargaProperty().asObject());

        table.getColumns().addAll(colNama, colStock, colHarga);
        table.setItems(minumanList);

        // Tombol CRUD
        Button addButton = new Button("Tambah");
        Button editButton = new Button("Edit");
        Button deleteButton = new Button("Hapus");

        HBox buttonBox = new HBox(10, addButton, editButton, deleteButton);

        // Event CRUD
        addButton.setOnAction(e -> showAddForm());
        editButton.setOnAction(e -> showEditForm());
        deleteButton.setOnAction(e -> deleteData());

        root.getChildren().addAll(table, buttonBox);

        stage.setScene(new Scene(root, 600, 400));
        stage.setTitle("CRUD Minuman");
        stage.show();

        loadData();
    }

    private static void loadData() {
        minumanList.clear();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM minuman")) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Minuman m = new Minuman(
                        rs.getString("nama"),
                        rs.getInt("stock"),
                        rs.getInt("harga")
                );
                minumanList.add(m);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void showAddForm() {
        Stage form = new Stage();
        form.setTitle("Tambah Minuman");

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
                         "INSERT INTO minuman (nama, stock, harga) VALUES (?, ?, ?)"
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
        Minuman selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Pilih Minuman", "Pilih data yang ingin diedit.");
            return;
        }

        Stage form = new Stage();
        form.setTitle("Edit Minuman");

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
                         "UPDATE minuman SET nama=?, stock=?, harga=? WHERE id=?"
                 )) {
                stmt.setString(1, namaField.getText());
                stmt.setInt(2, Integer.parseInt(stockField.getText()));
                stmt.setInt(3, Integer.parseInt(hargaField.getText()));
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
        Minuman selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Pilih Minuman", "Pilih data yang ingin dihapus.");
            return;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM minuman WHERE id=?")) {
            stmt.setInt(1, selected.getStock());
            stmt.setInt(2, selected.getHarga());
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
