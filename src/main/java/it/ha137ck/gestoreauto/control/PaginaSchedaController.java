package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.VeicoloDAO;
import it.ha137ck.gestoreauto.dao.impl.VeicoloDAOImpl;
import it.ha137ck.gestoreauto.entity.Veicolo;
import it.ha137ck.gestoreauto.util.Finestre;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.util.StringConverter;

import java.io.IOException;
import java.sql.SQLException;

// Una scheda del dettaglio (scheda-<nome>.fxml) con la tendina per scegliere il veicolo
public class PaginaSchedaController {

    @FXML private Label titolo;
    @FXML private ComboBox<Veicolo> sceltaVeicolo;
    @FXML private StackPane contenitore;

    private final VeicoloDAO veicoloDAO = new VeicoloDAOImpl();

    // ultimo veicolo visto (dettaglio o tendina): le sezioni del menu laterale si aprono su quello
    private static String targaRicordata;

    public static void ricorda(String targa) {
        targaRicordata = targa;
    }

    @FXML
    public void initialize() {
        sceltaVeicolo.setConverter(new StringConverter<>() {
            @Override public String toString(Veicolo v) { return v == null ? "" : v.getTarga() + " – " + v.getMarcaModello(); }
            @Override public Veicolo fromString(String s) { return null; }
        });
    }

    // nome: "interventi", "manutenzioni", "problemi" o "ricambi"
    public void setScheda(String nome, String testoTitolo) {
        titolo.setText(testoTitolo);
        FXMLLoader loader = Finestre.carica("scheda-" + nome + ".fxml");
        try {
            contenitore.getChildren().setAll(loader.<Parent>load());
        } catch (IOException e) {
            Finestre.errore("Impossibile aprire la scheda: " + e.getMessage());
            return;
        }
        SchedaBase<?> scheda = loader.getController();
        sceltaVeicolo.valueProperty().addListener((o, prima, v) -> {
            if (v == null) return;
            ricorda(v.getTarga());
            scheda.carica(v.getTarga());
        });
        try {
            sceltaVeicolo.getItems().setAll(veicoloDAO.getTuttiVeicoli());
        } catch (SQLException e) {
            Finestre.errore("Errore di lettura dal database: " + e.getMessage());
        }
        // senza veicolo "Aggiungi" salverebbe una riga con targa nulla
        contenitore.setDisable(sceltaVeicolo.getItems().isEmpty());
        sceltaVeicolo.getItems().stream().filter(v -> v.getTarga().equals(targaRicordata)).findFirst()
                .ifPresentOrElse(sceltaVeicolo::setValue, () -> sceltaVeicolo.getSelectionModel().selectFirst());
    }
}
