package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.InterventoDAO;
import it.ha137ck.gestoreauto.dao.ManutenzioneFuturaDAO;
import it.ha137ck.gestoreauto.dao.VeicoloDAO;
import it.ha137ck.gestoreauto.dao.impl.InterventoDAOImpl;
import it.ha137ck.gestoreauto.dao.impl.ManutenzioneFuturaDAOImpl;
import it.ha137ck.gestoreauto.dao.impl.VeicoloDAOImpl;
import it.ha137ck.gestoreauto.entity.Intervento;
import it.ha137ck.gestoreauto.entity.ManutenzioneFutura;
import it.ha137ck.gestoreauto.entity.Veicolo;
import it.ha137ck.gestoreauto.util.Finestre;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// Prima pagina: KPI, interventi recenti filtrabili e lista rapida dei veicoli
public class DashboardController {

    @FXML private TextField ricerca;
    @FXML private Label badge;
    @FXML private Label numVeicoli, notaVeicoli, numAttivita, notaAttivita, numSpesa, notaSpesa;
    @FXML private ProgressBar barraVeicoli, barraAttivita, barraSpesa;
    @FXML private ComboBox<String> periodo;
    @FXML private ListView<Intervento> listaInterventi;
    @FXML private ListView<Veicolo> listaVeicoli;

    private static final int GIORNI_IMMINENTE = 15; // come il triangolo rosso della pagina Veicoli

    private final VeicoloDAO veicoloDAO = new VeicoloDAOImpl();
    private final InterventoDAO interventoDAO = new InterventoDAOImpl();
    private final ManutenzioneFuturaDAO manutenzioneDAO = new ManutenzioneFuturaDAOImpl();

    private final ObservableList<Intervento> interventi = FXCollections.observableArrayList();
    private final ObservableList<Veicolo> veicoli = FXCollections.observableArrayList();
    private final FilteredList<Intervento> interventiFiltrati = new FilteredList<>(interventi);
    private final FilteredList<Veicolo> veicoliFiltrati = new FilteredList<>(veicoli);
    // targa -> scadenze non completate entro GIORNI_IMMINENTE giorni (comprese le scadute)
    private Map<String, Long> imminenti = Map.of();

    @FXML
    public void initialize() {
        periodo.getItems().setAll("Oggi", "Ultimi 7 giorni", "Questo mese", "Quest'anno", "Tutti");
        periodo.setValue("Questo mese");
        listaInterventi.setItems(interventiFiltrati);
        listaVeicoli.setItems(veicoliFiltrati);
        listaInterventi.setCellFactory(l -> new CellaIntervento());
        listaVeicoli.setCellFactory(l -> new CellaVeicolo());
        listaVeicoli.setOnMouseClicked(e -> {
            Veicolo v = listaVeicoli.getSelectionModel().getSelectedItem();
            if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2 && v != null) apriVeicolo(v);
        });
        ricerca.textProperty().addListener(o -> filtra());
        periodo.valueProperty().addListener(o -> filtra());
        carica();
    }

    private void carica() {
        List<ManutenzioneFutura> manutenzioni;
        try {
            veicoli.setAll(veicoloDAO.getTuttiVeicoli());
            interventi.setAll(interventoDAO.getTuttiInterventi());
            manutenzioni = manutenzioneDAO.getTutteManutenzioni();
        } catch (SQLException e) {
            Finestre.errore("Errore di lettura dal database: " + e.getMessage());
            return;
        }
        LocalDate oggi = LocalDate.now();
        LocalDate limite = oggi.plusDays(GIORNI_IMMINENTE);
        imminenti = manutenzioni.stream()
                .filter(m -> !m.isCompletata() && m.getDataPrevista() != null && !m.getDataPrevista().isAfter(limite))
                .collect(Collectors.groupingBy(ManutenzioneFutura::getTargaVeicolo, Collectors.counting()));

        int n = veicoli.size();
        long inRegola = veicoli.stream().filter(v -> !imminenti.containsKey(v.getTarga())).count();
        numVeicoli.setText(String.valueOf(n));
        barraVeicoli.setProgress(n == 0 ? 0 : (double) inRegola / n);
        notaVeicoli.setText(inRegola + " in regola, " + (n - inRegola) + " con scadenze vicine");

        long completate = manutenzioni.stream().filter(ManutenzioneFutura::isCompletata).count();
        numAttivita.setText(String.valueOf(interventi.size() + manutenzioni.size()));
        barraAttivita.setProgress(manutenzioni.isEmpty() ? 0 : (double) completate / manutenzioni.size());
        notaAttivita.setText(completate + " di " + manutenzioni.size() + " manutenzioni completate");

        double totale = interventi.stream().mapToDouble(Intervento::getCostoTotale).sum();
        double anno = interventi.stream().filter(i -> i.getDataIntervento() != null && i.getDataIntervento().getYear() == oggi.getYear())
                .mapToDouble(Intervento::getCostoTotale).sum();
        numSpesa.setText(Finestre.EURO.format(totale));
        barraSpesa.setProgress(totale == 0 ? 0 : anno / totale);
        notaSpesa.setText(Finestre.EURO.format(anno) + " nel " + oggi.getYear());

        long totaleImminenti = imminenti.values().stream().mapToLong(Long::longValue).sum();
        badge.setText(String.valueOf(totaleImminenti));
        badge.setVisible(totaleImminenti > 0);

        filtra();
        listaVeicoli.refresh(); // i triangoli dipendono da "imminenti", non dagli elementi della lista
    }

    // Ricerca (targa, marca/modello, tipo e descrizione) e periodo degli interventi
    private void filtra() {
        String testo = ricerca.getText().trim().toLowerCase();
        LocalDate oggi = LocalDate.now();
        LocalDate dal = switch (periodo.getValue()) {
            case "Oggi" -> oggi;
            case "Ultimi 7 giorni" -> oggi.minusDays(6);
            case "Questo mese" -> oggi.withDayOfMonth(1);
            case "Quest'anno" -> oggi.withDayOfYear(1);
            default -> null; // Tutti
        };
        interventiFiltrati.setPredicate(i -> (dal == null || (i.getDataIntervento() != null && !i.getDataIntervento().isBefore(dal)))
                && contiene(testo, i.getTargaVeicolo(), i.getTipoIntervento(), i.getDescrizione()));
        veicoliFiltrati.setPredicate(v -> contiene(testo, v.getTarga(), v.getMarcaModello()));
    }

    private static boolean contiene(String testo, String... campi) {
        return testo.isEmpty() || Arrays.stream(campi).anyMatch(c -> c != null && c.toLowerCase().contains(testo));
    }

    private void apriVeicolo(Veicolo v) {
        try {
            Finestre.<DettaglioVeicoloController>naviga(listaVeicoli, "dettaglio-veicolo.fxml", c -> c.setVeicolo(v));
        } catch (IOException e) {
            Finestre.errore("Impossibile aprire la schermata: " + e.getMessage());
        }
    }

    @FXML
    void nuovoVeicolo() {
        try {
            FormVeicoloController form = Finestre.<FormVeicoloController>apriModale("form-veicolo.fxml", "Aggiungi veicolo", null);
            if (form.isSalvato()) carica();
        } catch (IOException e) {
            Finestre.errore("Impossibile aprire il form: " + e.getMessage());
        }
    }

    // Passa dalla voce del menu laterale, così resta evidenziata "Scadenze"
    @FXML
    void apriScadenze() {
        if (badge.getScene().lookup("#voceScadenze") instanceof ToggleButton voce) voce.fire();
    }

    @FXML
    void aggiorna() {
        carica();
    }

    // "03/12/2026   AB123CD · Tagliando          120,00 €"
    private static class CellaIntervento extends ListCell<Intervento> {
        private final Label data = new Label(), descrizione = new Label(), costo = new Label();
        private final HBox riga = new HBox(16, data, descrizione, costo);
        {
            data.getStyleClass().add("testo-secondario");
            data.setMinWidth(90);
            costo.getStyleClass().add("testo-forte");
            descrizione.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(descrizione, Priority.ALWAYS);
        }
        @Override protected void updateItem(Intervento i, boolean vuota) {
            super.updateItem(i, vuota);
            if (vuota || i == null) { setGraphic(null); return; }
            data.setText(i.getDataIntervento() == null ? "—" : i.getDataIntervento().format(Finestre.DATA));
            descrizione.setText(i.getTargaVeicolo() + " · " + i.getTipoIntervento());
            costo.setText(Finestre.EURO.format(i.getCostoTotale()));
            setGraphic(riga);
        }
    }

    // Targa in grassetto, sotto marca/modello e km; a destra "▲ n" se ci sono scadenze vicine
    private class CellaVeicolo extends ListCell<Veicolo> {
        private final Label targa = new Label(), dettagli = new Label(), avviso = new Label();
        private final VBox testi = new VBox(2, targa, dettagli);
        private final HBox riga = new HBox(8, testi, avviso);
        {
            targa.getStyleClass().add("testo-forte");
            dettagli.getStyleClass().add("testo-secondario");
            avviso.getStyleClass().add("avviso-veicolo");
            HBox.setHgrow(testi, Priority.ALWAYS);
            testi.setMaxWidth(Double.MAX_VALUE);
        }
        @Override protected void updateItem(Veicolo v, boolean vuota) {
            super.updateItem(v, vuota);
            if (vuota || v == null) { setGraphic(null); return; }
            targa.setText(v.getTarga());
            dettagli.setText(v.getMarcaModello() + " · " + v.getChilometraggio() + " km");
            long n = imminenti.getOrDefault(v.getTarga(), 0L);
            avviso.setText("▲ " + n);
            avviso.setVisible(n > 0);
            setGraphic(riga);
        }
    }
}
