package it.ha137ck.gestoreauto.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Consumer;

public class Finestre {

    // Apre un FXML come finestra modale; "prepara" riceve il controller prima della visualizzazione
    public static <C> C apriModale(String fxml, String titolo, Consumer<C> prepara) throws IOException {
        FXMLLoader loader = new FXMLLoader(Finestre.class.getResource("/it/ha137ck/gestoreauto/fxml/" + fxml));
        Parent radice = loader.load();
        C controller = loader.getController();
        if (prepara != null) prepara.accept(controller);
        Stage finestra = new Stage();
        finestra.initModality(Modality.APPLICATION_MODAL);
        finestra.setTitle(titolo);
        finestra.setScene(new Scene(radice));
        finestra.showAndWait();
        return controller;
    }

    public static void errore(String messaggio) {
        new Alert(Alert.AlertType.ERROR, messaggio).showAndWait();
    }

    public static void info(String messaggio) {
        new Alert(Alert.AlertType.INFORMATION, messaggio).showAndWait();
    }

    public static boolean conferma(String messaggio) {
        return new Alert(Alert.AlertType.CONFIRMATION, messaggio).showAndWait().filter(b -> b == ButtonType.OK).isPresent();
    }

    // Costo con virgola o punto; campo vuoto = 0; lancia NumberFormatException se non numerico o negativo
    public static double parseCosto(String testo) {
        String t = testo.trim().replace(',', '.');
        if (t.isEmpty()) return 0;
        double valore = Double.parseDouble(t);
        if (valore < 0) throw new NumberFormatException("negativo");
        return valore;
    }

    private static final NumberFormat EURO = NumberFormat.getCurrencyInstance(Locale.ITALY);
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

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
