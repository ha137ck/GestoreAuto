package it.ha137ck.gestoreauto;

import it.ha137ck.gestoreauto.util.DatabaseManager;
import it.ha137ck.gestoreauto.util.Finestre;
import javafx.application.Application;
import javafx.application.HostServices;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HeaderBar;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.sql.SQLException;

public class HelloApplication extends Application {
    // Serve ai controller per aprire gli URL nel browser
    public static HostServices servizi;

    @Override
    public void start(Stage stage) throws IOException {
        servizi = getHostServices();
        try {
            DatabaseManager.inizializzaDatabase();
        } catch (SQLException e) {
            // senza schema ogni schermata fallirebbe: meglio dirlo subito e chiudere
            Finestre.errore("Impossibile preparare il database: " + e.getMessage());
            Platform.exit();
            return;
        }
        // "guscio": barra del titolo in alto e menu a sinistra fissi, il centro cambia con Finestre.naviga
        BorderPane guscio = new BorderPane(Finestre.carica("dashboard.fxml").load());
        guscio.setTop(Finestre.carica("barra-titolo.fxml").load());
        guscio.setLeft(Finestre.carica("barra-laterale.fxml").load());
        guscio.getStyleClass().add("guscio");

        // EXTENDED: finestra vera di Windows (bordi, ombra, angoli, ridimensionamento e aggancio ai bordi nativi)
        // con il contenuto anche nella zona della barra del titolo
        stage.initStyle(StageStyle.EXTENDED);
        HeaderBar.setPrefButtonHeight(stage, 0); // niente pulsanti di sistema: usiamo i nostri (barra-titolo.fxml)
        stage.setTitle("Gestore Auto Personale"); // nome nella barra delle applicazioni
        stage.getIcons().add(Finestre.icona());
        stage.setMinWidth(1000);
        stage.setMinHeight(640);
        stage.setWidth(1920);
        stage.setHeight(1080);
        Scene scena = Finestre.tema(new Scene(guscio));
        scena.setFill(Color.web("#161B22")); // colore della barra: dice a Windows che il tema è scuro
        stage.setScene(scena);
        stage.show();
    }
}
