package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.RicambioDAO;
import it.ha137ck.gestoreauto.dao.impl.RicambioDAOImpl;
import it.ha137ck.gestoreauto.entity.Ricambio;
import it.ha137ck.gestoreauto.util.Finestre;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import it.ha137ck.gestoreauto.HelloApplication;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.sql.SQLException;

public class SchedaRicambiController {

    @FXML private TableView<Ricambio> tabella;
    @FXML private TableColumn<Ricambio, Object> colNome;
    @FXML private TableColumn<Ricambio, Object> colOem;
    @FXML private TableColumn<Ricambio, Object> colDescrizione;
    @FXML private TableColumn<Ricambio, Object> colCosto;
    @FXML private TableColumn<Ricambio, String> colComprato;
    @FXML private TableColumn<Ricambio, String> colLink;
    @FXML private VBox boxLink;

    private final RicambioDAO ricambioDAO = new RicambioDAOImpl();
    private String targa;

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
        // Sotto la tabella: un Hyperlink cliccabile per ogni link del ricambio selezionato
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

    public void carica(String targa) {
        this.targa = targa;
        ricarica();
    }

    private void ricarica() {
        try {
            tabella.setItems(FXCollections.observableArrayList(ricambioDAO.getRicambiPerTarga(targa)));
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
        Ricambio selezionato = tabella.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            Finestre.info("Seleziona un ricambio.");
            return;
        }
        apriForm(selezionato);
    }

    @FXML
    void elimina() {
        Ricambio selezionato = tabella.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            Finestre.info("Seleziona un ricambio.");
            return;
        }
        if (!Finestre.conferma("Eliminare il ricambio selezionato?")) return;
        try {
            ricambioDAO.eliminaRicambio(selezionato.getIdRicambio());
        } catch (SQLException e) {
            Finestre.errore("Errore del database: " + e.getMessage());
        }
        ricarica();
    }

    private void apriForm(Ricambio esistente) {
        try {
            FormRicambioController form = Finestre.<FormRicambioController>apriModale("form-ricambio.fxml",
                    esistente == null ? "Aggiungi ricambio" : "Modifica ricambio", f -> f.prepara(targa, esistente));
            if (form.isSalvato()) ricarica();
        } catch (IOException e) {
            Finestre.errore("Impossibile aprire il form: " + e.getMessage());
        }
    }
}
