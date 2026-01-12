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

public class RokokCRUD {

    private static TableView<Rokok> table = new TableView<>();
    private static ObservableList<Rokok> rokokList = FXCollections.observableArrayList();

    public static void show() {
        Stage stage = new Stage();
        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        // ---------- TABLE ----------
        TableColumn<Rokok, String> colNama = new TableColumn<>("Nama");
        colNama.setCellValueFactory(data -> data.getValue().namaProperty());

        TableColumn<Rokok, Number> colStock = new TableColumn<>("Stock");
        colStock.setCellValueFactory(data -> data.getValue().stockProperty());

        TableColumn<Rokok, Number> colHarga = new TableColumn<>("Harga");
        colHarga.setCellValueFactory(data -> data.getValue().hargaProperty());

        table.getColumns().addAll(colNama, colStock, colHarga);
        table.setItems(rokokList);

        // ---------- BUTTONS ----------
        Button addButton = new Button("Tambah");
        Button editButton = new Button("Edit");
        Button deleteButton = new Button("Hapus");

        HBox buttonBox = new HBox(10, addButton, editButton, deleteButton);

        addButton.setOnAction(e -> showAddForm());
        editButton.setOnAction(e -> showEditForm());
        deleteButton.setOnAction(e -> deleteData());

        root.getChildren().addAll(table, buttonBox);

        Scene scene = new Scene(root, 600, 400);
        stage.setScene(scene);
        stage.setTitle("CRUD Rokok");
        stage.show();

        loadData();
    }

    // ---------- LOAD DATA ----------
    private static void loadData() {
        rokokList.clear();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM rokok")) {

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                rokokList.add(new Rokok(
                        rs.getString("nama"),
                        rs.getInt("stock"),
                        rs.getInt("harga")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ---------- ADD FORM ----------
    private static void showAddForm() {
        Stage formStage = new Stage();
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

        Button saveButton = new Button("Simpan");
        saveButton.setOnAction(e -> {
            String nama = namaField.getText();
            int stock = Integer.parseInt(stockField.getText());
            int harga = Integer.parseInt(hargaField.getText());

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                         "INSERT INTO rokok (nama, stock, harga) VALUES (?, ?, ?)"
                 )) {

                stmt.setString(1, nama);
                stmt.setInt(2, stock);
                stmt.setInt(3, harga);
                stmt.executeUpdate();

                loadData();
                formStage.close();

            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        VBox root = new VBox(10, grid, saveButton);
        root.setPadding(new Insets(10));

        formStage.setScene(new Scene(root, 300, 200));
        formStage.setTitle("Tambah Rokok");
        formStage.show();
    }

    // ---------- EDIT FORM ----------
    private static void showEditForm() {
        Rokok selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Pilih Data", "Pilih rokok yang ingin diedit.");
            return;
        }

        Stage formStage = new Stage();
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

        Button saveButton = new Button("Update");
        saveButton.setOnAction(e -> {

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(
                         "UPDATE rokok SET nama=?, stock=?, harga=? WHERE nama=?"
                 )) {

                stmt.setString(1, namaField.getText());
                stmt.setInt(2, Integer.parseInt(stockField.getText()));
                stmt.setInt(3, Integer.parseInt(hargaField.getText()));
                stmt.setString(4, selected.getNama());

                stmt.executeUpdate();
                loadData();
                formStage.close();

            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        VBox root = new VBox(10, grid, saveButton);
        root.setPadding(new Insets(10));

        formStage.setScene(new Scene(root, 300, 200));
        formStage.setTitle("Edit Rokok");
        formStage.show();
    }

    // ---------- DELETE ----------
    private static void deleteData() {
        Rokok selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Pilih Data", "Pilih rokok yang ingin dihapus.");
            return;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "DELETE FROM rokok WHERE nama = ?"
             )) {

            stmt.setString(1, selected.getNama());
            stmt.executeUpdate();
            loadData();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ---------- UTIL ----------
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
