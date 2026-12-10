package cl.duoc.fitzroya.mividacomounarbol;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Soy Fitzroya - Memorias vivas de un alerce milenario");
        stage.setScene(scene);
        stage.show();
    }
}