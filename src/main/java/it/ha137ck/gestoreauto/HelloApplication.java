package it.ha137ck.gestoreauto;

import it.ha137ck.gestoreauto.util.DatabaseManager;
import it.ha137ck.gestoreauto.util.Finestre;
import javafx.application.Application;
import javafx.application.HostServices;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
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
        FXMLLoader contenuto = new FXMLLoader(HelloApplication.class.getResource("/it/ha137ck/gestoreauto/fxml/main-view.fxml"));
        FXMLLoader barra = new FXMLLoader(HelloApplication.class.getResource("/it/ha137ck/gestoreauto/fxml/barra-titolo.fxml"));
        // "guscio": barra del titolo fissa in alto, il contenuto cambia con Finestre.naviga
        BorderPane guscio = new BorderPane(contenuto.load());
        guscio.setTop(barra.load());
        guscio.getStyleClass().add("guscio");

        // EXTENDED: finestra vera di Windows (bordi, ombra, angoli, ridimensionamento e aggancio ai bordi nativi)
        // con il contenuto anche nella zona della barra del titolo
        stage.initStyle(StageStyle.EXTENDED);
        HeaderBar.setPrefButtonHeight(stage, 0); // niente pulsanti di sistema: usiamo i nostri (barra-titolo.fxml)
        stage.setTitle("Gestore Auto Personale"); // nome nella barra delle applicazioni
        stage.getIcons().add(Finestre.icona());
        stage.setMinWidth(800);
        stage.setMinHeight(600);
        Scene scena = Finestre.tema(new Scene(guscio));
        scena.setFill(Color.web("#161B22")); // colore della barra: dice a Windows che il tema è scuro
        stage.setScene(scena);
        stage.show();
    }
}
