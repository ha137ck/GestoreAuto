package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.HelloApplication;
import it.ha137ck.gestoreauto.dao.RicambioDAO;
import it.ha137ck.gestoreauto.dao.impl.RicambioDAOImpl;
import it.ha137ck.gestoreauto.entity.Ricambio;
import it.ha137ck.gestoreauto.util.Finestre;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.beans.binding.Bindings;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class SchedaRicambiController extends SchedaBase<Ricambio> {

    @FXML private TableColumn<Ricambio, Object> colNome;
    @FXML private TableColumn<Ricambio, Object> colOem;
    @FXML private TableColumn<Ricambio, Object> colDescrizione;
    @FXML private TableColumn<Ricambio, Object> colCosto;
    @FXML private TableColumn<Ricambio, String> colComprato;
    @FXML private TableColumn<Ricambio, String> colLink;
    @FXML private VBox boxLink;

    private final RicambioDAO ricambioDAO = new RicambioDAOImpl();

    public SchedaRicambiController() {
        super("ricambio", "un ricambio", "il ricambio selezionato");
    }

    @FXML
    public void initialize() {
        Finestre.doppioClick(tabella, this::modifica);
        colNome.setCellValueFactory(new PropertyValueFactory<>("nomeRicambio"));
        colOem.setCellValueFactory(new PropertyValueFactory<>("codiceOEM"));
        colDescrizione.setCellValueFactory(new PropertyValueFactory<>("descrizione"));
        colCosto.setCellValueFactory(new PropertyValueFactory<>("costo"));
        Finestre.colonnaCosto(colCosto);
        colComprato.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isComprato() ? "Sì" : "No"));
        colLink.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getLinkAcquisto().size())));
        // Sotto la tabella: un Hyperlink cliccabile per ogni link del ricambio selezionato.
        // Vuoto non occupa spazio, altrimenti la VBox gli riserva comunque lo "spacing" e la tabella è più bassa delle altre
        boxLink.managedProperty().bind(Bindings.isNotEmpty(boxLink.getChildren()));
        tabella.getSelectionModel().selectedItemProperty().addListener((o, vecchio, nuovo) -> mostraLink(nuovo));
    }

    private void mostraLink(Ricambio r) {
        boxLink.getChildren().clear();
        if (r == null || r.getLinkAcquisto().isEmpty()) return;
        boxLink.getChildren().add(new Label("Link di acquisto:"));
        for (String url : r.getLinkAcquisto()) {
            Hyperlink h = new Hyperlink(url);
            h.setOnAction(e -> {
                // senza schema (es. "www.sito.it") il browser non saprebbe come aprirlo
                String completo = url.matches("(?i)^[a-z][a-z0-9+.-]*://.*") ? url : "https://" + url;
                if (HelloApplication.servizi != null) HelloApplication.servizi.showDocument(completo);
            });
            boxLink.getChildren().add(h);
        }
    }

    @Override
    protected List<Ricambio> leggi(String targa) throws SQLException {
        return ricambioDAO.getRicambiPerTarga(targa);
    }

    @Override
    protected void cancella(Ricambio r) throws SQLException {
        ricambioDAO.eliminaRicambio(r.getIdRicambio());
    }

    @Override
    protected boolean apriForm(Ricambio esistente, String titolo) throws IOException {
        return Finestre.<FormRicambioController>apriModale("form-ricambio.fxml", titolo, f -> f.prepara(targa, esistente)).isSalvato();
    }
}
