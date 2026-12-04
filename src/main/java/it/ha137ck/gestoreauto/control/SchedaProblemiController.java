package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.ProblemaDAO;
import it.ha137ck.gestoreauto.dao.impl.ProblemaDAOImpl;
import it.ha137ck.gestoreauto.entity.Problema;
import it.ha137ck.gestoreauto.util.Finestre;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class SchedaProblemiController extends SchedaBase<Problema> {

    @FXML private TableColumn<Problema, Object> colData;
    @FXML private TableColumn<Problema, Object> colTipo;
    @FXML private TableColumn<Problema, Object> colUrgenza;
    @FXML private TableColumn<Problema, Object> colStato;
    @FXML private TableColumn<Problema, Object> colCodice;
    @FXML private TableColumn<Problema, Object> colDescrizione;

    private final ProblemaDAO problemaDAO = new ProblemaDAOImpl();

    public SchedaProblemiController() {
        super("problema", "un problema", "il problema selezionato");
    }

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

    @Override
    protected List<Problema> leggi(String targa) throws SQLException {
        return problemaDAO.getProblemiPerTarga(targa);
    }

    @Override
    protected void cancella(Problema p) throws SQLException {
        problemaDAO.eliminaProblema(p.getIdProblema());
    }

    @Override
    protected boolean apriForm(Problema esistente, String titolo) throws IOException {
        return Finestre.<FormProblemaController>apriModale("form-problema.fxml", titolo, f -> f.prepara(targa, esistente)).isSalvato();
    }
}
