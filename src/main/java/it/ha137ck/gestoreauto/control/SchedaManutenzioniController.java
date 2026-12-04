package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.ManutenzioneFuturaDAO;
import it.ha137ck.gestoreauto.dao.impl.ManutenzioneFuturaDAOImpl;
import it.ha137ck.gestoreauto.entity.ManutenzioneFutura;
import it.ha137ck.gestoreauto.util.Finestre;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class SchedaManutenzioniController extends SchedaBase<ManutenzioneFutura> {

    @FXML private TableColumn<ManutenzioneFutura, Object> colData;
    @FXML private TableColumn<ManutenzioneFutura, Object> colTipo;
    @FXML private TableColumn<ManutenzioneFutura, Object> colDescrizione;
    @FXML private TableColumn<ManutenzioneFutura, Object> colCosto;
    @FXML private TableColumn<ManutenzioneFutura, String> colCompletata;

    private final ManutenzioneFuturaDAO manutenzioneDAO = new ManutenzioneFuturaDAOImpl();

    public SchedaManutenzioniController() {
        super("manutenzione", "una manutenzione", "la manutenzione selezionata");
    }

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

    @Override
    protected List<ManutenzioneFutura> leggi(String targa) throws SQLException {
        return manutenzioneDAO.getManutenzioniPerTarga(targa);
    }

    @Override
    protected void cancella(ManutenzioneFutura m) throws SQLException {
        manutenzioneDAO.eliminaManutenzione(m.getIdManutenzione());
    }

    @Override
    protected boolean apriForm(ManutenzioneFutura esistente, String titolo) throws IOException {
        return Finestre.<FormManutenzioneController>apriModale("form-manutenzione.fxml", titolo, f -> f.prepara(targa, esistente)).isSalvato();
    }
}
