package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.ManutenzioneFuturaDAO;
import it.ha137ck.gestoreauto.dao.impl.ManutenzioneFuturaDAOImpl;
import it.ha137ck.gestoreauto.entity.ManutenzioneFutura;
import it.ha137ck.gestoreauto.util.Finestre;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.sql.SQLException;

public class SchedaManutenzioniController {

    @FXML private TableView<ManutenzioneFutura> tabella;
    @FXML private TableColumn<ManutenzioneFutura, Object> colData;
    @FXML private TableColumn<ManutenzioneFutura, Object> colTipo;
    @FXML private TableColumn<ManutenzioneFutura, Object> colDescrizione;
    @FXML private TableColumn<ManutenzioneFutura, Object> colCosto;
    @FXML private TableColumn<ManutenzioneFutura, String> colCompletata;

    private final ManutenzioneFuturaDAO manutenzioneDAO = new ManutenzioneFuturaDAOImpl();
    private String targa;

    @FXML
    public void initialize() {
        Finestre.doppioClick(tabella, this::modifica);
        colData.setCellValueFactory(new PropertyValueFactory<>("dataPrevista"));
        Finestre.colonnaData(colData);
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoManutenzione"));
        colDescrizione.setCellValueFactory(new PropertyValueFactory<>("descrizione"));
        colCosto.setCellValueFactory(new PropertyValueFactory<>("costoPrevisto"));
        Finestre.colonnaCosto(colCosto);
        colCompletata.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isCompletata() ? "Sì" : "No"));
    }

    public void carica(String targa) {
        this.targa = targa;
        ricarica();
    }

    private void ricarica() {
        try {
            tabella.setItems(FXCollections.observableArrayList(manutenzioneDAO.getManutenzioniPerTarga(targa)));
        } catch (SQLException e) {
            Finestre.errore("Errore di lettura dal database: " + e.getMessage());
        }
    }

    @FXML
    void aggiungi() {
        apriForm(null);
    }

    @FXML
    void modifica() {
        ManutenzioneFutura selezionata = tabella.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            Finestre.info("Seleziona una manutenzione.");
            return;
        }
        apriForm(selezionata);
    }

    @FXML
    void elimina() {
        ManutenzioneFutura selezionata = tabella.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            Finestre.info("Seleziona una manutenzione.");
            return;
        }
        if (!Finestre.conferma("Eliminare la manutenzione selezionata?")) return;
        try {
            manutenzioneDAO.eliminaManutenzione(selezionata.getIdManutenzione());
        } catch (SQLException e) {
            Finestre.errore("Errore del database: " + e.getMessage());
        }
        ricarica();
    }

    private void apriForm(ManutenzioneFutura esistente) {
        try {
            FormManutenzioneController form = Finestre.<FormManutenzioneController>apriModale("form-manutenzione.fxml",
                    esistente == null ? "Aggiungi manutenzione" : "Modifica manutenzione", f -> f.prepara(targa, esistente));
            if (form.isSalvato()) ricarica();
        } catch (IOException e) {
            Finestre.errore("Impossibile aprire il form: " + e.getMessage());
        }
    }
}
