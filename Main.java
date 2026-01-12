import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout. BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {
	@Override
	public void start(Stage primaryStage) {
		MenuBar menuBar = new MenuBar();

		Menu menuData = new Menu("Data");
		MenuItem makananMenu = new MenuItem("Makanan");
		MenuItem minumanMenu = new MenuItem("Minuman");
		MenuItem rokokMenu = new MenuItem("Rokok");
		MenuItem pulsaMenu = new MenuItem("Pulsa");
		menuData.getItems().addAll(makananMenu, minumanMenu, rokokMenu, pulsaMenu);
		Menu menuLaporan = new Menu("Laporan");
		MenuItem laporanMenu = new MenuItem("Laporan");
		menuLaporan.getItems().add(laporanMenu);
		menuBar.getMenus().addAll(menuData, menuLaporan);
		VBox root = new VBox(menuBar);
		Image image = new Image(getClass().getResourceAsStream("/application/img/indomaret.jpg"));
		BackgroundImage backgroundImage = new BackgroundImage(image,
				BackgroundRepeat.NO_REPEAT,
				BackgroundRepeat.NO_REPEAT,
				BackgroundPosition.CENTER,
				new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true,
						false));
		root.setBackground(new Background(backgroundImage));

		Scene scene = new Scene (root, 800, 600);

		makananMenu.setOnAction(e -> new MakananCRUD().show());
	    minumanMenu.setOnAction(e -> new MinumanCRUD().show());
	    rokokMenu.setOnAction(e -> new RokokCRUD().show());
	    pulsaMenu.setOnAction(e -> new PulsaCRUD().show());

	    primaryStage.setTitle("Sistem Rekam Indomart");
	    primaryStage.setScene(scene);
	    primaryStage.show();
	}
	
	public static void main(String[] args) {
		launch(args);

	}
}