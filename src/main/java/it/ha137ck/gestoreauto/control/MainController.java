package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.VeicoloDAO;
import it.ha137ck.gestoreauto.dao.impl.VeicoloDAOImpl;
import it.ha137ck.gestoreauto.entity.Veicolo;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import it.ha137ck.gestoreauto.util.Finestre;
import javafx.scene.control.Alert;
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
    }

    private void caricaDatiTabella() {
        // Chiediamo al corriere la lista delle auto
        List<Veicolo> listaAuto;
        try {
            listaAuto = veicoloDAO.getTuttiVeicoli();
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Errore di lettura dal database: " + e.getMessage()).showAndWait();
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
            Finestre.<DettaglioVeicoloController>apriModale("dettaglio-veicolo.fxml", "Gestisci – " + autoSelezionata.getTarga(),
                    c -> c.setVeicolo(autoSelezionata));
        } catch (IOException e) {
            Finestre.errore("Impossibile aprire la schermata: " + e.getMessage());
        }
        caricaDatiTabella(); // i dati del veicolo possono essere stati modificati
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