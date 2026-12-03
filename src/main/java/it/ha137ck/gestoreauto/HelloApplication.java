package it.ha137ck.gestoreauto;

import it.ha137ck.gestoreauto.util.DatabaseManager;
import it.ha137ck.gestoreauto.util.Finestre;
import javafx.application.Application;
import javafx.application.HostServices;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    // Serve ai controller per aprire gli URL nel browser
    public static HostServices servizi;

    @Override
    public void start(Stage stage) throws IOException {
        servizi = getHostServices();
        DatabaseManager.inizializzaDatabase();
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/it/ha137ck/gestoreauto/fxml/main-view.fxml"));
        Scene scene = Finestre.tema(new Scene(fxmlLoader.load()));
        stage.setTitle("Gestore Auto Personale");
        stage.setScene(scene);
        stage.show();
    }
}
