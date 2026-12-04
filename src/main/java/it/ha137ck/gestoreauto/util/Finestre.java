package it.ha137ck.gestoreauto.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.input.MouseButton;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.function.Consumer;

public class Finestre {

    // Doppio click su una riga (non su spazio vuoto) esegue l'azione; la riga è già selezionata dal primo click
    public static <S> void doppioClick(TableView<S> tabella, Runnable azione) {
        tabella.setRowFactory(t -> {
            TableRow<S> riga = new TableRow<>();
            riga.setOnMouseClicked(e -> {
                if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2 && !riga.isEmpty()) azione.run();
            });
            return riga;
        });
    }

    // Apre un FXML come finestra modale; "prepara" riceve il controller prima della visualizzazione
    public static <C> C apriModale(String fxml, String titolo, Consumer<C> prepara) throws IOException {
        FXMLLoader loader = carica(fxml);
        Parent radice = loader.load();
        C controller = loader.getController();
        if (prepara != null) prepara.accept(controller);
        Stage finestra = new Stage();
        finestra.initModality(Modality.APPLICATION_MODAL);
        finestra.setTitle(titolo);
        finestra.getIcons().add(icona());
        finestra.setScene(tema(new Scene(radice)));
        finestra.showAndWait();
        return controller;
    }

    // Sostituisce il contenuto della finestra che contiene "origine" (stessa Scene, quindi stesso style.css)
    public static <C> C naviga(Node origine, String fxml, Consumer<C> prepara) throws IOException {
        FXMLLoader loader = carica(fxml);
        Parent radice = loader.load();
        C controller = loader.getController();
        if (prepara != null) prepara.accept(controller);
        // finestra principale: cambia solo il contenuto, la barra del titolo resta
        if (origine.getScene().getRoot().lookup(".guscio") instanceof BorderPane guscio) guscio.setCenter(radice);
        else origine.getScene().setRoot(radice);
        return controller;
    }

    private static Image icona;

    // Icona dell'app (barra del titolo, barra delle applicazioni, finestre secondarie)
    public static Image icona() {
        if (icona == null) icona = new Image(Finestre.class.getResourceAsStream("/it/ha137ck/gestoreauto/img/icona.png"));
        return icona;
    }

    public static FXMLLoader carica(String fxml) {
        return new FXMLLoader(Finestre.class.getResource("/it/ha137ck/gestoreauto/fxml/" + fxml));
    }

    private static final String FOGLIO_STILE = Finestre.class.getResource("/it/ha137ck/gestoreauto/style.css").toExternalForm();

    // Applica il tema scuro (style.css) alla scena
    public static Scene tema(Scene scena) {
        scena.getStylesheets().add(FOGLIO_STILE);
        return scena;
    }

    // Alert con il tema scuro, senza intestazione né icona di default
    private static Alert alert(Alert.AlertType tipo, String messaggio) {
        Alert a = new Alert(tipo, messaggio);
        a.setHeaderText(null);
        a.setGraphic(null);
        a.getDialogPane().getStylesheets().add(FOGLIO_STILE);
        ((Stage) a.getDialogPane().getScene().getWindow()).getIcons().add(icona());
        return a;
    }

    public static void errore(String messaggio) {
        alert(Alert.AlertType.ERROR, messaggio).showAndWait();
    }

    public static void info(String messaggio) {
        alert(Alert.AlertType.INFORMATION, messaggio).showAndWait();
    }

    public static boolean conferma(String messaggio) {
        return alert(Alert.AlertType.CONFIRMATION, messaggio).showAndWait().filter(b -> b == ButtonType.OK).isPresent();
    }

    // Costo con virgola o punto; campo vuoto = 0; lancia NumberFormatException se non numerico o negativo
    public static double parseCosto(String testo) {
        String t = testo.trim().replace(',', '.');
        if (t.isEmpty()) return 0;
        double valore = Double.parseDouble(t);
        if (valore < 0) throw new NumberFormatException("negativo");
        return valore;
    }

    public static final NumberFormat EURO = NumberFormat.getCurrencyInstance(Locale.ITALY);
    public static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // "scaduta da 3 gg", "scade oggi", "scade tra 5 gg"
    public static String quando(LocalDate data) {
        long giorni = ChronoUnit.DAYS.between(LocalDate.now(), data);
        return giorni < 0 ? "scaduta da " + (-giorni) + " gg" : giorni == 0 ? "scade oggi" : "scade tra " + giorni + " gg";
    }

    // Mostra i valori della colonna come "120,00 €"
    public static <S> void colonnaCosto(TableColumn<S, Object> colonna) {
        colonna.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Object v, boolean vuota) {
                super.updateItem(v, vuota);
                setText(vuota || v == null ? null : EURO.format(((Number) v).doubleValue()));
            }
        });
    }

    // Mostra le LocalDate come "03/12/2026"
    public static <S> void colonnaData(TableColumn<S, Object> colonna) {
        colonna.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(Object v, boolean vuota) {
                super.updateItem(v, vuota);
                setText(vuota || v == null ? null : ((LocalDate) v).format(DATA));
            }
        });
    }
}
