package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.InterventoDAO;
import it.ha137ck.gestoreauto.dao.impl.InterventoDAOImpl;
import it.ha137ck.gestoreauto.entity.Intervento;
import it.ha137ck.gestoreauto.util.Finestre;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.sql.SQLException;

public class SchedaInterventiController {

    @FXML private TableView<Intervento> tabella;
    @FXML private TableColumn<Intervento, Object> colData;
    @FXML private TableColumn<Intervento, Object> colKm;
    @FXML private TableColumn<Intervento, Object> colTipo;
    @FXML private TableColumn<Intervento, Object> colDescrizione;
    @FXML private TableColumn<Intervento, Object> colCosto;

    private final InterventoDAO interventoDAO = new InterventoDAOImpl();
    private String targa;
    private Runnable dopoSalvataggio = () -> {};

    // Chiamato quando un intervento salvato può aver cambiato i km del veicolo
    public void setDopoSalvataggio(Runnable r) {
        dopoSalvataggio = r;
    }

    @FXML
    public void initialize() {
        Finestre.doppioClick(tabella, this::modifica);
        colData.setCellValueFactory(new PropertyValueFactory<>("dataIntervento"));
        Finestre.colonnaData(colData);
        colKm.setCellValueFactory(new PropertyValueFactory<>("kmAlMomento"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoIntervento"));
        colDescrizione.setCellValueFactory(new PropertyValueFactory<>("descrizione"));
        colCosto.setCellValueFactory(new PropertyValueFactory<>("costoTotale"));
        Finestre.colonnaCosto(colCosto);
    }

    public void carica(String targa) {
        this.targa = targa;
        ricarica();
    }

    private void ricarica() {
        try {
            tabella.setItems(FXCollections.observableArrayList(interventoDAO.getInterventiPerTarga(targa)));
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
        Intervento selezionato = tabella.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            Finestre.info("Seleziona un intervento.");
            return;
        }
        apriForm(selezionato);
    }

    @FXML
    void elimina() {
        Intervento selezionato = tabella.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            Finestre.info("Seleziona un intervento.");
            return;
        }
        if (!Finestre.conferma("Eliminare l'intervento selezionato?")) return;
        try {
            interventoDAO.eliminaIntervento(selezionato.getIdIntervento());
        } catch (SQLException e) {
            Finestre.errore("Errore del database: " + e.getMessage());
        }
        ricarica();
    }

    private void apriForm(Intervento esistente) {
        try {
            FormInterventoController form = Finestre.<FormInterventoController>apriModale("form-intervento.fxml",
                    esistente == null ? "Aggiungi intervento" : "Modifica intervento", f -> f.prepara(targa, esistente));
            if (form.isSalvato()) {
                ricarica();
                dopoSalvataggio.run();
            }
        } catch (IOException e) {
            Finestre.errore("Impossibile aprire il form: " + e.getMessage());
        }
    }
}
