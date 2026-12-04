package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.InterventoDAO;
import it.ha137ck.gestoreauto.dao.impl.InterventoDAOImpl;
import it.ha137ck.gestoreauto.entity.Intervento;
import it.ha137ck.gestoreauto.util.Finestre;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class SchedaInterventiController extends SchedaBase<Intervento> {

    @FXML private TableColumn<Intervento, Object> colData;
    @FXML private TableColumn<Intervento, Object> colKm;
    @FXML private TableColumn<Intervento, Object> colTipo;
    @FXML private TableColumn<Intervento, Object> colDescrizione;
    @FXML private TableColumn<Intervento, Object> colCosto;

    private final InterventoDAO interventoDAO = new InterventoDAOImpl();
    private Runnable dopoSalvataggio = () -> {};

    public SchedaInterventiController() {
        super("intervento", "un intervento", "l'intervento selezionato");
    }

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

    @Override
    protected List<Intervento> leggi(String targa) throws SQLException {
        return interventoDAO.getInterventiPerTarga(targa);
    }

    @Override
    protected void cancella(Intervento i) throws SQLException {
        interventoDAO.eliminaIntervento(i.getIdIntervento());
    }

    @Override
    protected boolean apriForm(Intervento esistente, String titolo) throws IOException {
        return Finestre.<FormInterventoController>apriModale("form-intervento.fxml", titolo, f -> f.prepara(targa, esistente)).isSalvato();
    }

    @Override
    protected void dopoSalvataggio() {
        super.dopoSalvataggio();
        dopoSalvataggio.run();
    }
}
