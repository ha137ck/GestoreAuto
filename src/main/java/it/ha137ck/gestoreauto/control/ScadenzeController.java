package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.ManutenzioneFuturaDAO;
import it.ha137ck.gestoreauto.dao.VeicoloDAO;
import it.ha137ck.gestoreauto.dao.impl.ManutenzioneFuturaDAOImpl;
import it.ha137ck.gestoreauto.dao.impl.VeicoloDAOImpl;
import it.ha137ck.gestoreauto.entity.ManutenzioneFutura;
import it.ha137ck.gestoreauto.entity.Veicolo;
import it.ha137ck.gestoreauto.util.Finestre;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

// Tutte le manutenzioni non completate con una data, di tutti i veicoli
public class ScadenzeController {

    @FXML private TableView<ManutenzioneFutura> tabella;
    @FXML private TableColumn<ManutenzioneFutura, Object> colTarga;
    @FXML private TableColumn<ManutenzioneFutura, Object> colTipo;
    @FXML private TableColumn<ManutenzioneFutura, Object> colData;
    @FXML private TableColumn<ManutenzioneFutura, Object> colQuando;
    @FXML private TableColumn<ManutenzioneFutura, Object> colCosto;

    private final ManutenzioneFuturaDAO manutenzioneDAO = new ManutenzioneFuturaDAOImpl();
    private final VeicoloDAO veicoloDAO = new VeicoloDAOImpl();

    @FXML
    public void initialize() {
        colTarga.setCellValueFactory(new PropertyValueFactory<>("targaVeicolo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoManutenzione"));
        colData.setCellValueFactory(new PropertyValueFactory<>("dataPrevista"));
        Finestre.colonnaData(colData);
        colQuando.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(Finestre.quando(c.getValue().getDataPrevista())));
        colCosto.setCellValueFactory(new PropertyValueFactory<>("costoPrevisto"));
        Finestre.colonnaCosto(colCosto);
        Finestre.doppioClick(tabella, this::apriVeicolo);
        try {
            // getScadenzeEntro esclude le completate e quelle senza data; 100 anni = "tutte"
            tabella.setItems(FXCollections.observableArrayList(manutenzioneDAO.getScadenzeEntro(LocalDate.now().plusYears(100))));
        } catch (SQLException e) {
            Finestre.errore("Errore di lettura dal database: " + e.getMessage());
        }
    }

    private void apriVeicolo() {
        String targa = tabella.getSelectionModel().getSelectedItem().getTargaVeicolo();
        try {
            Veicolo v = veicoloDAO.getVeicoloPerTarga(targa);
            if (v != null) Finestre.<DettaglioVeicoloController>naviga(tabella, "dettaglio-veicolo.fxml", c -> c.setVeicolo(v));
        } catch (SQLException | IOException e) {
            Finestre.errore("Impossibile aprire il veicolo: " + e.getMessage());
        }
    }
}
