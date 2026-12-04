package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.InterventoDAO;
import it.ha137ck.gestoreauto.dao.ManutenzioneFuturaDAO;
import it.ha137ck.gestoreauto.dao.ProblemaDAO;
import it.ha137ck.gestoreauto.dao.VeicoloDAO;
import it.ha137ck.gestoreauto.dao.impl.InterventoDAOImpl;
import it.ha137ck.gestoreauto.dao.impl.ManutenzioneFuturaDAOImpl;
import it.ha137ck.gestoreauto.dao.impl.ProblemaDAOImpl;
import it.ha137ck.gestoreauto.dao.impl.VeicoloDAOImpl;
import it.ha137ck.gestoreauto.entity.Intervento;
import it.ha137ck.gestoreauto.entity.ManutenzioneFutura;
import it.ha137ck.gestoreauto.entity.Problema;
import it.ha137ck.gestoreauto.entity.Veicolo;
import it.ha137ck.gestoreauto.util.Finestre;
import it.ha137ck.gestoreauto.util.FotoVeicoli;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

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
    @FXML private Label valoreScadenza, notaScadenza, valoreProblemi, notaProblemi, valoreIntervento, notaIntervento;
    @FXML private TextArea note;
    @FXML private Label statoNote;

    private static final int GIORNI_IMMINENTE = 15; // come il triangolo rosso della pagina Veicoli

    private final VeicoloDAO veicoloDAO = new VeicoloDAOImpl();
    private final InterventoDAO interventoDAO = new InterventoDAOImpl();
    private final ManutenzioneFuturaDAO manutenzioneDAO = new ManutenzioneFuturaDAOImpl();
    private final ProblemaDAO problemaDAO = new ProblemaDAOImpl();
    private Veicolo veicolo;

    // Note salvate da sole: poco dopo l'ultima modifica e quando il campo perde il focus (es. click sul menu)
    private final PauseTransition attesaNote = new PauseTransition(Duration.millis(600));
    private String noteSalvate = "";

    @FXML
    public void initialize() {
        // il dettaglio fa parte della sezione Veicoli: il menu laterale lo mostra anche se ci si arriva da Dashboard o Scadenze
        etichettaVeicolo.sceneProperty().addListener((o, prima, scena) -> {
            if (scena != null && scena.lookup("#voceVeicoli") instanceof ToggleButton voce) voce.setSelected(true);
        });
        attesaNote.setOnFinished(e -> salvaNote());
        note.textProperty().addListener((o, prima, dopo) -> {
            if (!dopo.equals(noteSalvate)) statoNote.setText("Modifiche non salvate");
            attesaNote.playFromStart();
        });
        note.focusedProperty().addListener((o, prima, haFocus) -> { if (!haFocus) salvaNote(); });
    }

    public void setVeicolo(Veicolo v) {
        PaginaSchedaController.ricorda(v.getTarga());
        mostra(v);
        mostraRiepilogo();
        try {
            noteSalvate = Objects.requireNonNullElse(veicoloDAO.getNote(v.getTarga()), "");
        } catch (SQLException e) {
            Finestre.errore("Errore di lettura dal database: " + e.getMessage());
            note.setDisable(true); // un campo vuoto salverebbe sopra le note vere
            return;
        }
        note.setText(noteSalvate);
        statoNote.setText("");
    }

    private void salvaNote() {
        attesaNote.stop();
        String testo = note.getText();
        if (veicolo == null || testo.equals(noteSalvate)) return;
        try {
            veicoloDAO.salvaNote(veicolo.getTarga(), testo);
            noteSalvate = testo;
            statoNote.setText("Salvate");
        } catch (SQLException e) {
            Finestre.errore("Impossibile salvare le note: " + e.getMessage());
        }
    }

    // Tre riquadri: prossima manutenzione da fare, problemi non risolti, ultimo intervento
    private void mostraRiepilogo() {
        String targa = veicolo.getTarga();
        List<ManutenzioneFutura> manutenzioni;
        List<Problema> problemi;
        List<Intervento> interventi;
        try {
            manutenzioni = manutenzioneDAO.getManutenzioniPerTarga(targa);
            problemi = problemaDAO.getProblemiPerTarga(targa);
            interventi = interventoDAO.getInterventiPerTarga(targa);
        } catch (SQLException e) {
            Finestre.errore("Errore di lettura dal database: " + e.getMessage());
            return;
        }

        ManutenzioneFutura prossima = manutenzioni.stream().filter(m -> !m.isCompletata() && m.getDataPrevista() != null)
                .min(Comparator.comparing(ManutenzioneFutura::getDataPrevista)).orElse(null);
        if (prossima == null) {
            valoreScadenza.setText("Nessuna");
            notaScadenza.setText("Nessuna manutenzione con data");
        } else {
            valoreScadenza.setText(prossima.getTipoManutenzione());
            notaScadenza.setText(prossima.getDataPrevista().format(Finestre.DATA) + " · " + Finestre.quando(prossima.getDataPrevista()));
        }
        evidenzia(valoreScadenza, prossima != null && !prossima.getDataPrevista().isAfter(LocalDate.now().plusDays(GIORNI_IMMINENTE)));

        long aperti = problemi.stream().filter(p -> !"Risolto".equals(p.getStato())).count();
        long inCorso = problemi.stream().filter(p -> "In corso".equals(p.getStato())).count();
        valoreProblemi.setText(String.valueOf(aperti));
        notaProblemi.setText(problemi.isEmpty() ? "Nessun problema segnalato"
                : inCorso + " in corso · " + problemi.size() + " segnalati in tutto");
        evidenzia(valoreProblemi, aperti > 0);

        // getInterventiPerTarga è ordinata dal più recente
        Intervento ultimo = interventi.isEmpty() ? null : interventi.getFirst();
        valoreIntervento.setText(ultimo == null ? "Nessuno" : ultimo.getTipoIntervento());
        notaIntervento.setText(ultimo == null ? "Nessun intervento registrato"
                : (ultimo.getDataIntervento() == null ? "senza data" : ultimo.getDataIntervento().format(Finestre.DATA))
                + " · " + Finestre.EURO.format(ultimo.getCostoTotale()));
    }

    // Valore in rosso quando richiede attenzione
    private static void evidenzia(Label valore, boolean attenzione) {
        valore.getStyleClass().setAll("label", "mini-valore");
        if (attenzione) valore.getStyleClass().add("avviso-veicolo");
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
        Image foto = FotoVeicoli.carica(veicolo.getTarga(), 820); // 2 × 410, lato del riquadro: nitida anche su schermi HiDPI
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
        salvaNote();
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
            Veicolo aggiornato = veicoloDAO.getVeicoloPerTarga(veicolo.getTarga());
            if (aggiornato != null) mostra(aggiornato);
        } catch (IOException e) {
            Finestre.errore("Impossibile aprire il form: " + e.getMessage());
        } catch (SQLException e) {
            Finestre.errore("Errore di lettura dal database: " + e.getMessage());
        }
    }
}
