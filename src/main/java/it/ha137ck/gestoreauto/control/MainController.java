package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.ManutenzioneFuturaDAO;
import it.ha137ck.gestoreauto.dao.VeicoloDAO;
import it.ha137ck.gestoreauto.dao.impl.ManutenzioneFuturaDAOImpl;
import it.ha137ck.gestoreauto.dao.impl.VeicoloDAOImpl;
import it.ha137ck.gestoreauto.entity.ManutenzioneFutura;
import it.ha137ck.gestoreauto.entity.Veicolo;
import it.ha137ck.gestoreauto.util.Finestre;
import it.ha137ck.gestoreauto.util.FotoVeicoli;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MainController {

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

    private final VeicoloDAO veicoloDAO = new VeicoloDAOImpl();
    private final ManutenzioneFuturaDAO manutenzioneDAO = new ManutenzioneFuturaDAOImpl();
    // targa -> numero di scadenze entro GIORNI_IMMINENTE giorni (comprese le scadute)
    private Map<String, Long> scadenzeImminenti = Map.of();
    // targa -> miniatura, letta dal disco una volta per caricamento invece che a ogni updateItem
    private final Map<String, Image> foto = new HashMap<>();

    @FXML
    public void initialize() {
        // i nomi tra virgolette devono corrispondere ai getter di Veicolo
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
                Image immagine = vuota || v == null ? null : foto.get(v.getTarga());
                vista.setImage(immagine);
                setGraphic(immagine == null ? null : vista);
            }
        });
        colImminente.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        colImminente.setCellFactory(c -> new TableCell<>() {
            private final Label triangolo = new Label("▲");
            private final Label numero = new Label();
            private final StackPane icona = new StackPane(triangolo, numero);
            private final Tooltip suggerimento = new Tooltip();
            {
                getStyleClass().add("cella-imminente");
                triangolo.getStyleClass().add("triangolo");
                numero.getStyleClass().add("numero-triangolo");
            }
            @Override protected void updateItem(Veicolo v, boolean vuota) {
                super.updateItem(v, vuota);
                int n = vuota || v == null ? 0 : scadenzeImminenti.getOrDefault(v.getTarga(), 0L).intValue();
                numero.setText(String.valueOf(n));
                suggerimento.setText(n + (n == 1 ? " scadenza" : " scadenze") + " entro " + GIORNI_IMMINENTE + " giorni");
                setGraphic(n > 0 ? icona : null);
                setTooltip(n > 0 ? suggerimento : null);
            }
        });
        Finestre.doppioClick(tabellaVeicoli, this::gestisciAutoSelezionata);

        caricaDatiTabella();
    }

    // Veicoli, miniature, triangoli e riquadro delle scadenze (dopo ogni inserimento o eliminazione)
    private void caricaDatiTabella() {
        List<Veicolo> listaAuto;
        try {
            listaAuto = veicoloDAO.getTuttiVeicoli();
        } catch (SQLException e) {
            Finestre.errore("Errore di lettura dal database: " + e.getMessage());
            return;
        }
        foto.clear();
        for (Veicolo v : listaAuto) {
            Image immagine = FotoVeicoli.carica(v.getTarga(), LATO_FOTO * 2);
            if (immagine != null) foto.put(v.getTarga(), immagine);
        }

        LocalDate oggi = LocalDate.now();
        List<ManutenzioneFutura> scadenze;
        try {
            scadenze = manutenzioneDAO.getScadenzeEntro(oggi.plusDays(GIORNI_PREAVVISO));
        } catch (SQLException e) {
            Finestre.errore("Errore di lettura dal database: " + e.getMessage());
            scadenze = List.of();
        }
        LocalDate limiteImminente = oggi.plusDays(GIORNI_IMMINENTE);
        scadenzeImminenti = scadenze.stream().filter(m -> !m.getDataPrevista().isAfter(limiteImminente))
                .collect(Collectors.groupingBy(ManutenzioneFutura::getTargaVeicolo, Collectors.counting()));
        mostraScadenze(scadenze, oggi);

        tabellaVeicoli.setItems(FXCollections.observableArrayList(listaAuto));
    }

    // Riquadro con le manutenzioni scadute o in scadenza entro GIORNI_PREAVVISO giorni; nascosto se non ce ne sono
    private void mostraScadenze(List<ManutenzioneFutura> scadenze, LocalDate oggi) {
        StringBuilder testo = new StringBuilder("Scadenze da controllare:");
        for (ManutenzioneFutura m : scadenze) {
            long giorni = ChronoUnit.DAYS.between(oggi, m.getDataPrevista());
            String quando = giorni < 0 ? "scaduta da " + (-giorni) + " gg"
                    : giorni == 0 ? "scade oggi" : "scade tra " + giorni + " gg";
            testo.append("\n• ").append(m.getTargaVeicolo()).append(" – ").append(m.getTipoManutenzione())
                    .append(" (").append(m.getDataPrevista().format(Finestre.DATA)).append(", ").append(quando).append(")");
        }
        avvisoScadenze.setText(testo.toString());
        avvisoScadenze.setVisible(!scadenze.isEmpty());
        avvisoScadenze.setManaged(!scadenze.isEmpty());
    }

    @FXML
    void apriAggiungiVeicolo() {
        try {
            FormVeicoloController form = Finestre.<FormVeicoloController>apriModale("form-veicolo.fxml", "Aggiungi veicolo", null);
            if (form.isSalvato()) caricaDatiTabella();
        } catch (IOException e) {
            Finestre.errore("Impossibile aprire il form: " + e.getMessage());
        }
    }

    @FXML
    void gestisciAutoSelezionata() {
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

    @FXML
    void eliminaAutoSelezionata() {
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
