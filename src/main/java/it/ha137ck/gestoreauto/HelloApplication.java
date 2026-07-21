package it.ha137ck.gestoreauto;

import it.ha137ck.gestoreauto.util.DatabaseManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        DatabaseManager.inizializzaDatabase();
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/it/ha137ck/gestoreauto/fxml/main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 800, 600);
        stage.setTitle("Gestore Auto Personale");
        stage.setScene(scene);
        stage.show();
    }
}
