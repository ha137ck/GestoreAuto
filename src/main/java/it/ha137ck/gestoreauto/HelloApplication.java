package it.ha137ck.gestoreauto;

import it.ha137ck.gestoreauto.util.DatabaseManager;
import it.ha137ck.gestoreauto.util.Finestre;
import javafx.application.Application;
import javafx.application.HostServices;
import javafx.fxml.FXMLLoader;
import it.ha137ck.gestoreauto.control.BarraTitoloController;
import it.ha137ck.gestoreauto.util.RidimensionaFinestra;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;

public class HelloApplication extends Application {
    // Serve ai controller per aprire gli URL nel browser
    public static HostServices servizi;

    @Override
    public void start(Stage stage) throws IOException {
        servizi = getHostServices();
        DatabaseManager.inizializzaDatabase();
        FXMLLoader contenuto = new FXMLLoader(HelloApplication.class.getResource("/it/ha137ck/gestoreauto/fxml/main-view.fxml"));
        FXMLLoader barra = new FXMLLoader(HelloApplication.class.getResource("/it/ha137ck/gestoreauto/fxml/barra-titolo.fxml"));
        // "guscio": barra del titolo fissa in alto, il contenuto cambia con Finestre.naviga
        BorderPane guscio = new BorderPane(contenuto.load());
        guscio.setTop(barra.load());
        guscio.getStyleClass().add("guscio");
        BarraTitoloController controllerBarra = barra.getController();
        controllerBarra.collega(stage);

        stage.initStyle(StageStyle.TRANSPARENT); // trasparente: gli angoli arrotondati li disegna il CSS
        stage.setTitle("Gestore Auto Personale"); // nome nella barra delle applicazioni
        stage.getIcons().add(Finestre.icona());
        stage.setMinWidth(830); // 800 x 560 di contenuto + il margine dell'ombra
        stage.setMinHeight(590);
        // "involucro": margine trasparente con dietro il riquadro "ombra" (sfocato dal CSS), così l'ombra non pesa sul contenuto
        Region ombra = new Region();
        ombra.getStyleClass().add("ombra");
        ombra.setMouseTransparent(true);
        StackPane involucro = new StackPane(ombra, guscio);
        involucro.getStyleClass().add("involucro");
        Scene scena = Finestre.tema(new Scene(involucro));
        scena.setFill(Color.TRANSPARENT);
        stage.setScene(scena);
        RidimensionaFinestra.installa(stage, () -> controllerBarra.isNormale());
        stage.show();
    }
}
