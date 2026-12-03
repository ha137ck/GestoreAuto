package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.VeicoloDAO;
import it.ha137ck.gestoreauto.dao.impl.VeicoloDAOImpl;
import it.ha137ck.gestoreauto.entity.Veicolo;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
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
    @FXML private TableColumn<Veicolo, String> colAlimentazione;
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
        colAlimentazione.setCellValueFactory(new PropertyValueFactory<>("alimentazione"));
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
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/it/ha137ck/gestoreauto/fxml/form-veicolo.fxml"));
            Stage finestra = new Stage();
            finestra.initModality(Modality.APPLICATION_MODAL);
            finestra.setTitle("Aggiungi veicolo");
            finestra.setScene(new Scene(loader.load()));
            finestra.showAndWait();
            if (loader.<FormVeicoloController>getController().isSalvato()) caricaDatiTabella();
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "Impossibile aprire il form: " + e.getMessage()).showAndWait();
        }
    }

    // Metodo scatenato dal click sul bottone "Gestisci"
    @FXML
    void gestisciAutoSelezionata(ActionEvent event) {
        Veicolo autoSelezionata = tabellaVeicoli.getSelectionModel().getSelectedItem();
        if (autoSelezionata != null) {
            System.out.println("Hai selezionato: " + autoSelezionata.getMarcaModello());
        } else {
            System.out.println("Nessuna auto selezionata!");
        }
    }
}