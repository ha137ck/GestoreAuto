package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.VeicoloDAO;
import it.ha137ck.gestoreauto.dao.impl.VeicoloDAOImpl;
import it.ha137ck.gestoreauto.entity.Veicolo;
import it.ha137ck.gestoreauto.util.Finestre;
import it.ha137ck.gestoreauto.util.FotoVeicoli;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;

public class DettaglioVeicoloController {

    @FXML private StackPane riquadroFoto;
    @FXML private ImageView vistaFoto;
    @FXML private Label testoFoto;
    @FXML private Label etichettaVeicolo;
    @FXML private Label valoreTarga;
    @FXML private Label valoreMarcaModello;
    @FXML private Label valoreAnno;
    @FXML private Label valoreAlimentazione;
    @FXML private Label valoreKm;
    @FXML private Label valoreVIN;
    @FXML private Label valorePneumatici;
    // JavaFX inietta il controller di ogni <fx:include> nel campo "<fx:id>Controller"
    @FXML private SchedaInterventiController schedaInterventiController;
    @FXML private SchedaManutenzioniController schedaManutenzioniController;
    @FXML private SchedaProblemiController schedaProblemiController;
    @FXML private SchedaRicambiController schedaRicambiController;

    private final VeicoloDAO veicoloDAO = new VeicoloDAOImpl();
    private Veicolo veicolo;

    @FXML
    public void initialize() {
        // il dettaglio fa parte della sezione Veicoli: il menu laterale lo mostra anche se ci si arriva da Dashboard o Scadenze
        etichettaVeicolo.sceneProperty().addListener((o, prima, scena) -> {
            if (scena != null && scena.lookup("#voceVeicoli") instanceof ToggleButton voce) voce.setSelected(true);
        });
    }

    public void setVeicolo(Veicolo v) {
        mostra(v);
        schedaInterventiController.setDopoSalvataggio(this::rileggiVeicolo);
        schedaInterventiController.carica(v.getTarga());
        schedaManutenzioniController.carica(v.getTarga());
        schedaProblemiController.carica(v.getTarga());
        schedaRicambiController.carica(v.getTarga());
    }

    @FXML
    void scegliFoto() {
        FileChooser scelta = new FileChooser();
        scelta.setTitle("Scegli la foto del veicolo");
        scelta.getExtensionFilters().add(new FileChooser.ExtensionFilter("Immagini", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"));
        File file = scelta.showOpenDialog(riquadroFoto.getScene().getWindow());
        if (file == null) return;
        try {
            FotoVeicoli.salva(veicolo.getTarga(), file.toPath());
        } catch (IOException e) {
            Finestre.errore("Impossibile salvare la foto: " + e.getMessage());
            return;
        }
        mostraFoto();
    }

    private void mostraFoto() {
        Image foto = FotoVeicoli.carica(veicolo.getTarga(), 472); // 2 × 236, lato del riquadro: nitida anche su schermi HiDPI
        vistaFoto.setImage(foto);
        testoFoto.setVisible(foto == null);
    }

    private void mostra(Veicolo v) {
        veicolo = v;
        mostraFoto();
        etichettaVeicolo.setText(v.getTarga() + " – " + v.getMarcaModello());
        valoreTarga.setText(v.getTarga());
        valoreMarcaModello.setText(v.getMarcaModello());
        valoreAnno.setText(v.getAnnoImmatricolazione() == null ? "—" : String.valueOf(v.getAnnoImmatricolazione()));
        valoreAlimentazione.setText(vuotoSeNullo(v.getAlimentazione()));
        valoreKm.setText(v.getChilometraggio() + " km");
        valoreVIN.setText(vuotoSeNullo(v.getTelaioVIN()));
        valorePneumatici.setText(vuotoSeNullo(v.getMisuraPneumatici()));
    }

    private static String vuotoSeNullo(String s) {
        return s == null || s.isBlank() ? "—" : s;
    }

    // La schermata principale si ricarica da zero, quindi mostra i dati appena modificati
    @FXML
    void tornaAlGarage() {
        try {
            Finestre.naviga(etichettaVeicolo, "main-view.fxml", null);
        } catch (IOException e) {
            Finestre.errore("Impossibile tornare al garage: " + e.getMessage());
        }
    }

    @FXML
    void modificaVeicolo() {
        try {
            FormVeicoloController form = Finestre.<FormVeicoloController>apriModale("form-veicolo.fxml",
                    "Modifica veicolo", f -> f.prepara(veicolo));
            if (!form.isSalvato()) return;
            rileggiVeicolo();
        } catch (IOException e) {
            Finestre.errore("Impossibile aprire il form: " + e.getMessage());
        }
    }

    private void rileggiVeicolo() {
        try {
            Veicolo aggiornato = veicoloDAO.getVeicoloPerTarga(veicolo.getTarga());
            if (aggiornato != null) mostra(aggiornato);
        } catch (SQLException e) {
            Finestre.errore("Errore di lettura dal database: " + e.getMessage());
        }
    }
}
