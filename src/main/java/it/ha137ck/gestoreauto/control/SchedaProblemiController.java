package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.ProblemaDAO;
import it.ha137ck.gestoreauto.dao.impl.ProblemaDAOImpl;
import it.ha137ck.gestoreauto.entity.Problema;
import it.ha137ck.gestoreauto.util.Finestre;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.sql.SQLException;

public class SchedaProblemiController {

    @FXML private TableView<Problema> tabella;
    @FXML private TableColumn<Problema, Object> colData;
    @FXML private TableColumn<Problema, Object> colTipo;
    @FXML private TableColumn<Problema, Object> colUrgenza;
    @FXML private TableColumn<Problema, Object> colStato;
    @FXML private TableColumn<Problema, Object> colCodice;
    @FXML private TableColumn<Problema, Object> colDescrizione;

    private final ProblemaDAO problemaDAO = new ProblemaDAOImpl();
    private String targa;

    @FXML
    public void initialize() {
        Finestre.doppioClick(tabella, this::modifica);
        colData.setCellValueFactory(new PropertyValueFactory<>("dataSegnalazione"));
        Finestre.colonnaData(colData);
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoProblema"));
        colUrgenza.setCellValueFactory(new PropertyValueFactory<>("urgenza"));
        colStato.setCellValueFactory(new PropertyValueFactory<>("stato"));
        colCodice.setCellValueFactory(new PropertyValueFactory<>("codiceErrore"));
        colDescrizione.setCellValueFactory(new PropertyValueFactory<>("descrizione"));
    }

    public void carica(String targa) {
        this.targa = targa;
        ricarica();
    }

    private void ricarica() {
        try {
            tabella.setItems(FXCollections.observableArrayList(problemaDAO.getProblemiPerTarga(targa)));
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
        Problema selezionato = tabella.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            Finestre.info("Seleziona un problema.");
            return;
        }
        apriForm(selezionato);
    }

    @FXML
    void elimina() {
        Problema selezionato = tabella.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            Finestre.info("Seleziona un problema.");
            return;
        }
        if (!Finestre.conferma("Eliminare il problema selezionato?")) return;
        try {
            problemaDAO.eliminaProblema(selezionato.getIdProblema());
        } catch (SQLException e) {
            Finestre.errore("Errore del database: " + e.getMessage());
        }
        ricarica();
    }

    private void apriForm(Problema esistente) {
        try {
            FormProblemaController form = Finestre.<FormProblemaController>apriModale("form-problema.fxml",
                    esistente == null ? "Aggiungi problema" : "Modifica problema", f -> f.prepara(targa, esistente));
            if (form.isSalvato()) ricarica();
        } catch (IOException e) {
            Finestre.errore("Impossibile aprire il form: " + e.getMessage());
        }
    }
}
