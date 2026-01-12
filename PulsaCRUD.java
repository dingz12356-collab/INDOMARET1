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

public class PulsaCRUD {

    private static TableView<Pulsa> table = new TableView<>();
    private static ObservableList<Pulsa> pulsaList = FXCollections.observableArrayList();

    public static void show() {
        Stage stage = new Stage();
        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        // Kolom tabel
        
        TableColumn<Pulsa, String> colNama = new TableColumn<>("Nama Pulsa");
        colNama.setCellValueFactory(data -> data.getValue().namaProperty());

        TableColumn<Pulsa, Integer> colNomer = new TableColumn<>("Nomor");
        colNomer.setCellValueFactory(data -> data.getValue().nomerProperty().asObject());

        TableColumn<Pulsa, Integer> colHarga = new TableColumn<>("Harga");
        colHarga.setCellValueFactory(data -> data.getValue().hargaProperty().asObject());

        table.getColumns().addAll(colNama, colNomer, colHarga);
        table.setItems(pulsaList);

        // Tombol CRUD
        Button addButton = new Button("Tambah");
        Button editButton = new Button("Edit");
        Button deleteButton = new Button("Hapus");

        HBox btnBox = new HBox(10, addButton, editButton, deleteButton);

        // Event
        addButton.setOnAction(e -> showAddForm());
        editButton.setOnAction(e -> showEditForm());
        deleteButton.setOnAction(e -> deleteData());

        root.getChildren().addAll(table, btnBox);

        stage.setScene(new Scene(root, 600, 400));
        stage.setTitle("CRUD Pulsa");
        stage.show();

        loadData();
    }

    private static void loadData() {
        pulsaList.clear();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM pulsa")) {

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Pulsa p = new Pulsa(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getInt("nomer"),
                        rs.getInt("harga")
                );
                pulsaList.add(p);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void showAddForm() {
        Stage form = new Stage();
        form.setTitle("Tambah Pulsa");

        GridPane grid = createForm();

        TextField namaField = new TextField();
        TextField nomerField = new TextField();
        TextField hargaField = new TextField();

        grid.add(new Label("Nama Pulsa:"), 0, 0);
        grid.add(namaField, 1, 0);
        grid.add(new Label("Nomor:"), 0, 1);
        grid.add(nomerField, 1, 1);
        grid.add(new Label("Harga:"), 0, 2);
        grid.add(hargaField, 1, 2);

        Button saveBtn = new Button("Simpan");
        saveBtn.setOnAction(e -> {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                         "INSERT INTO pulsa (nama, nomer, harga) VALUES (?, ?, ?)"
                 )) {

                stmt.setString(1, namaField.getText());
                stmt.setInt(2, Integer.parseInt(nomerField.getText()));
                stmt.setInt(3, Integer.parseInt(hargaField.getText()));
                stmt.executeUpdate();

                loadData();
                form.close();

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        VBox root = new VBox(10, grid, saveBtn);
        root.setPadding(new Insets(10));

        form.setScene(new Scene(root, 300, 200));
        form.show();
    }

    private static void showEditForm() {
        Pulsa selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            alert("Pilih Pulsa", "Silakan pilih pulsa yang ingin diedit");
            return;
        }

        Stage form = new Stage();
        form.setTitle("Edit Pulsa");

        GridPane grid = createForm();

        TextField namaField = new TextField(selected.getNama());
        TextField nomerField = new TextField(String.valueOf(selected.getNomer()));
        TextField hargaField = new TextField(String.valueOf(selected.getHarga()));

        grid.add(new Label("Nama Pulsa:"), 0, 0);
        grid.add(namaField, 1, 0);
        grid.add(new Label("Nomor:"), 0, 1);
        grid.add(nomerField, 1, 1);
        grid.add(new Label("Harga:"), 0, 2);
        grid.add(hargaField, 1, 2);

        Button saveBtn = new Button("Simpan");
        saveBtn.setOnAction(e -> {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                         "UPDATE pulsa SET nama=?, nomer=?, harga=? WHERE id=?"
                 )) {

                stmt.setString(1, namaField.getText());
                stmt.setInt(2, Integer.parseInt(nomerField.getText()));
                stmt.setInt(3, Integer.parseInt(hargaField.getText()));
                stmt.setInt(4, selected.getId());

                stmt.executeUpdate();
                loadData();
                form.close();

            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        VBox root = new VBox(10, grid, saveBtn);
        root.setPadding(new Insets(10));

        form.setScene(new Scene(root, 300, 200));
        form.show();
    }

    private static void deleteData() {
        Pulsa selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            alert("Pilih Pulsa", "Silakan pilih pulsa yang ingin dihapus.");
            return;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM pulsa WHERE id=?")) {

            stmt.setInt(1, selected.getId());
            stmt.executeUpdate();
            loadData();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static GridPane createForm() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        return grid;
    }

    private static void alert(String t, String m) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(t);
        a.setContentText(m);
        a.showAndWait();
    }
}
