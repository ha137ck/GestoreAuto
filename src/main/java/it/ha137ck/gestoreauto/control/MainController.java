package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.VeicoloDAO;
import it.ha137ck.gestoreauto.dao.impl.VeicoloDAOImpl;
import it.ha137ck.gestoreauto.dao.impl.ManutenzioneFuturaDAOImpl;
import it.ha137ck.gestoreauto.entity.ManutenzioneFutura;
import it.ha137ck.gestoreauto.entity.Veicolo;
import javafx.scene.control.Label;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import it.ha137ck.gestoreauto.util.Finestre;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class MainController {

    // L'etichetta @FXML dice a Java che queste variabili corrispondono agli elementi nel file .fxml
    @FXML private TableView<Veicolo> tabellaVeicoli;
    @FXML private TableColumn<Veicolo, String> colTarga;
    @FXML private TableColumn<Veicolo, String> colMarca;
    @FXML private TableColumn<Veicolo, Integer> colAnno;
    @FXML private TableColumn<Veicolo, Integer> colKm;

    @FXML private Label avvisoScadenze;

    private static final int GIORNI_PREAVVISO = 30;
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private VeicoloDAO veicoloDAO;

    // Questo metodo viene chiamato in automatico appena la schermata si apre
    @FXML
    public void initialize() {
        veicoloDAO = new VeicoloDAOImpl();

        // 1. Spieghiamo alle colonne quali variabili dell'entità Veicolo devono leggere
        // Attenzione: i nomi tra virgolette devono corrispondere ESATTAMENTE ai nomi delle variabili in Veicolo.java!
        colTarga.setCellValueFactory(new PropertyValueFactory<>("targa"));
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marcaModello"));
        colAnno.setCellValueFactory(new PropertyValueFactory<>("annoImmatricolazione"));
        colKm.setCellValueFactory(new PropertyValueFactory<>("chilometraggio"));

        // 2. Carichiamo i dati
        caricaDatiTabella();
        mostraScadenze();
    }

    // Riquadro con le manutenzioni scadute o in scadenza entro GIORNI_PREAVVISO giorni; nascosto se non ce ne sono
    private void mostraScadenze() {
        LocalDate oggi = LocalDate.now();
        List<ManutenzioneFutura> scadenze;
        try {
            scadenze = new ManutenzioneFuturaDAOImpl().getScadenzeEntro(oggi.plusDays(GIORNI_PREAVVISO));
        } catch (SQLException e) {
            Finestre.errore("Errore di lettura dal database: " + e.getMessage());
            return;
        }
        StringBuilder testo = new StringBuilder("Scadenze da controllare:");
        for (ManutenzioneFutura m : scadenze) {
            long giorni = ChronoUnit.DAYS.between(oggi, m.getDataPrevista());
            String quando = giorni < 0 ? "scaduta da " + (-giorni) + " gg"
                    : giorni == 0 ? "scade oggi" : "scade tra " + giorni + " gg";
            testo.append("\n• ").append(m.getTargaVeicolo()).append(" – ").append(m.getTipoManutenzione())
                    .append(" (").append(m.getDataPrevista().format(DATA)).append(", ").append(quando).append(")");
        }
        avvisoScadenze.setText(testo.toString());
        avvisoScadenze.setVisible(!scadenze.isEmpty());
        avvisoScadenze.setManaged(!scadenze.isEmpty());
    }

    private void caricaDatiTabella() {
        // Chiediamo al corriere la lista delle auto
        List<Veicolo> listaAuto;
        try {
            listaAuto = veicoloDAO.getTuttiVeicoli();
        } catch (SQLException e) {
            Finestre.errore("Errore di lettura dal database: " + e.getMessage());
            return;
        }

        // JavaFX usa una lista speciale chiamata ObservableList per aggiornare la grafica in automatico
        ObservableList<Veicolo> observableList = FXCollections.observableArrayList(listaAuto);

        // Mettiamo la lista nella tabella
        tabellaVeicoli.setItems(observableList);
    }

    // Metodo scatenato dal click sul bottone "Aggiungi"
    @FXML
    void apriAggiungiVeicolo(ActionEvent event) {
        try {
            FormVeicoloController form = Finestre.<FormVeicoloController>apriModale("form-veicolo.fxml", "Aggiungi veicolo", null);
            if (form.isSalvato()) caricaDatiTabella();
        } catch (IOException e) {
            Finestre.errore("Impossibile aprire il form: " + e.getMessage());
        }
    }

    // Metodo scatenato dal click sul bottone "Gestisci"
    @FXML
    void gestisciAutoSelezionata(ActionEvent event) {
        Veicolo autoSelezionata = tabellaVeicoli.getSelectionModel().getSelectedItem();
        if (autoSelezionata == null) {
            Finestre.info("Seleziona prima un'auto.");
            return;
        }
        try {
            Finestre.<DettaglioVeicoloController>naviga(tabellaVeicoli, "dettaglio-veicolo.fxml",
                    c -> c.setVeicolo(autoSelezionata));
        } catch (IOException e) {
            Finestre.errore("Impossibile aprire la schermata: " + e.getMessage());
        }
    }

    // Metodo scatenato dal click sul bottone "Elimina Auto"
    @FXML
    void eliminaAutoSelezionata(ActionEvent event) {
        Veicolo autoSelezionata = tabellaVeicoli.getSelectionModel().getSelectedItem();
        if (autoSelezionata == null) {
            Finestre.info("Seleziona prima un'auto.");
            return;
        }
        if (!Finestre.conferma("Eliminare " + autoSelezionata.getMarcaModello() + " (" + autoSelezionata.getTarga()
                + ")?\nVerranno eliminati anche tutti gli interventi, le manutenzioni, i problemi e i ricambi associati.")) return;
        try {
            veicoloDAO.eliminaVeicolo(autoSelezionata.getTarga());
        } catch (SQLException e) {
            Finestre.errore("Errore del database: " + e.getMessage());
            return;
        }
        caricaDatiTabella();
    }
}