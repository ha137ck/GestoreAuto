package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.VeicoloDAO;
import it.ha137ck.gestoreauto.dao.impl.VeicoloDAOImpl;
import it.ha137ck.gestoreauto.dao.impl.ManutenzioneFuturaDAOImpl;
import it.ha137ck.gestoreauto.entity.ManutenzioneFutura;
import it.ha137ck.gestoreauto.entity.Veicolo;
import it.ha137ck.gestoreauto.util.FotoVeicoli;
import java.util.Map;
import javafx.scene.layout.StackPane;
import java.util.stream.Collectors;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import it.ha137ck.gestoreauto.util.Finestre;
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
    @FXML private TableColumn<Veicolo, Integer> colKm;

    @FXML private TableColumn<Veicolo, Veicolo> colFoto;
    @FXML private TableColumn<Veicolo, Veicolo> colImminente;

    @FXML private Label avvisoScadenze;

    private static final int GIORNI_PREAVVISO = 30;
    private static final int GIORNI_IMMINENTE = 15;
    private static final double LATO_FOTO = 40;
    // targhe con una scadenza entro GIORNI_IMMINENTE giorni (comprese le scadute)
    private Map<String, Long> scadenzeImminenti = Map.of();
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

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
        colKm.setCellValueFactory(new PropertyValueFactory<>("chilometraggio"));

        colFoto.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        colFoto.setCellFactory(c -> new TableCell<>() {
            private final ImageView vista = new ImageView();
            { vista.setFitWidth(LATO_FOTO); vista.setFitHeight(LATO_FOTO); vista.setPreserveRatio(true); }
            @Override protected void updateItem(Veicolo v, boolean vuota) {
                super.updateItem(v, vuota);
                Image foto = vuota || v == null ? null : FotoVeicoli.carica(v.getTarga(), LATO_FOTO * 2);
                vista.setImage(foto);
                setGraphic(foto == null ? null : vista);
            }
        });
        colImminente.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        colImminente.setCellFactory(c -> new TableCell<>() {
            private final Label triangolo = new Label("▲");
            private final Label numero = new Label();
            private final StackPane icona = new StackPane(triangolo, numero);
            {
                getStyleClass().add("cella-imminente");
                triangolo.getStyleClass().add("triangolo");
                numero.getStyleClass().add("numero-triangolo");
            }
            @Override protected void updateItem(Veicolo v, boolean vuota) {
                super.updateItem(v, vuota);
                int n = vuota || v == null ? 0 : scadenzeImminenti.getOrDefault(v.getTarga(), 0L).intValue();
                numero.setText(String.valueOf(n));
                setGraphic(n > 0 ? icona : null);
                setTooltip(n > 0 ? new Tooltip(n + (n == 1 ? " scadenza" : " scadenze") + " entro " + GIORNI_IMMINENTE + " giorni") : null);
            }
        });
        Finestre.doppioClick(tabellaVeicoli, () -> gestisciAutoSelezionata(null));

        // 2. Carichiamo i dati
        caricaDatiTabella();
        mostraScadenze();
    }

    // Riquadro con le manutenzioni scadute o in scadenza entro GIORNI_PREAVVISO giorni; nascosto se non ce ne sono
    private void mostraScadenze() {
        LocalDate oggi = LocalDate.now();
        List<ManutenzioneFutura> scadenze;
        try {
            scadenze = new ManutenzioneFuturaDAOImpl().getScadenzeEntro(oggi.plusDays(GIORNI_PREAVVISO));
        } catch (SQLException e) {
            Finestre.errore("Errore di lettura dal database: " + e.getMessage());
            return;
        }
        StringBuilder testo = new StringBuilder("Scadenze da controllare:");
        for (ManutenzioneFutura m : scadenze) {
            long giorni = ChronoUnit.DAYS.between(oggi, m.getDataPrevista());
            String quando = giorni < 0 ? "scaduta da " + (-giorni) + " gg"
                    : giorni == 0 ? "scade oggi" : "scade tra " + giorni + " gg";
            testo.append("\n• ").append(m.getTargaVeicolo()).append(" – ").append(m.getTipoManutenzione())
                    .append(" (").append(m.getDataPrevista().format(DATA)).append(", ").append(quando).append(")");
        }
        avvisoScadenze.setText(testo.toString());
        avvisoScadenze.setVisible(!scadenze.isEmpty());
        avvisoScadenze.setManaged(!scadenze.isEmpty());
    }

    private void caricaDatiTabella() {
        // Chiediamo al corriere la lista delle auto
        List<Veicolo> listaAuto;
        try {
            listaAuto = veicoloDAO.getTuttiVeicoli();
        } catch (SQLException e) {
            Finestre.errore("Errore di lettura dal database: " + e.getMessage());
            return;
        }

        try {
            scadenzeImminenti = new ManutenzioneFuturaDAOImpl().getScadenzeEntro(LocalDate.now().plusDays(GIORNI_IMMINENTE))
                    .stream().collect(Collectors.groupingBy(ManutenzioneFutura::getTargaVeicolo, Collectors.counting()));
        } catch (SQLException e) {
            Finestre.errore("Errore di lettura dal database: " + e.getMessage());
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
            FormVeicoloController form = Finestre.<FormVeicoloController>apriModale("form-veicolo.fxml", "Aggiungi veicolo", null);
            if (form.isSalvato()) caricaDatiTabella();
        } catch (IOException e) {
            Finestre.errore("Impossibile aprire il form: " + e.getMessage());
        }
    }

    // Metodo scatenato dal click sul bottone "Gestisci"
    @FXML
    void gestisciAutoSelezionata(ActionEvent event) {
        Veicolo autoSelezionata = tabellaVeicoli.getSelectionModel().getSelectedItem();
        if (autoSelezionata == null) {
            Finestre.info("Seleziona prima un'auto.");
            return;
        }
        try {
            Finestre.<DettaglioVeicoloController>naviga(tabellaVeicoli, "dettaglio-veicolo.fxml",
                    c -> c.setVeicolo(autoSelezionata));
        } catch (IOException e) {
            Finestre.errore("Impossibile aprire la schermata: " + e.getMessage());
        }
    }

    // Metodo scatenato dal click sul bottone "Elimina Auto"
    @FXML
    void eliminaAutoSelezionata(ActionEvent event) {
        Veicolo autoSelezionata = tabellaVeicoli.getSelectionModel().getSelectedItem();
        if (autoSelezionata == null) {
            Finestre.info("Seleziona prima un'auto.");
            return;
        }
        if (!Finestre.conferma("Eliminare " + autoSelezionata.getMarcaModello() + " (" + autoSelezionata.getTarga()
                + ")?\nVerranno eliminati anche tutti gli interventi, le manutenzioni, i problemi e i ricambi associati.")) return;
        try {
            veicoloDAO.eliminaVeicolo(autoSelezionata.getTarga());
        } catch (SQLException e) {
            Finestre.errore("Errore del database: " + e.getMessage());
            return;
        }
        FotoVeicoli.elimina(autoSelezionata.getTarga());
        caricaDatiTabella();
    }
}