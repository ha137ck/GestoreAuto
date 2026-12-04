package it.ha137ck.gestoreauto.util;

import javafx.css.PseudoClass;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Controlli di un form, uno per campo: ogni campo sbagliato ha il bordo rosso e un suo messaggio
public class Controlli {

    private static final PseudoClass ERRATO = PseudoClass.getPseudoClass("errato");
    private final List<String> messaggi = new ArrayList<>();

    // messaggio null = campo valido (toglie il rosso di un salvataggio precedente)
    public void segna(Control campo, String messaggio) {
        campo.pseudoClassStateChanged(ERRATO, messaggio != null);
        if (messaggio != null) messaggi.add(messaggio);
    }

    // Testo senza spazi ai lati; obbligatorio se messaggioSeVuoto != null
    public String testo(TextField campo, String messaggioSeVuoto) {
        String t = campo.getText().trim();
        segna(campo, t.isEmpty() ? messaggioSeVuoto : null);
        return t;
    }

    public LocalDate data(DatePicker campo, String messaggioSeVuota) {
        segna(campo, campo.getValue() == null ? messaggioSeVuota : null);
        return campo.getValue();
    }

    // Intero tra min e max (compresi); null se non lo è
    public Integer intero(TextField campo, int min, int max, String messaggio) {
        Integer n;
        try {
            n = Integer.valueOf(campo.getText().trim());
        } catch (NumberFormatException e) {
            n = null;
        }
        if (n != null && (n < min || n > max)) n = null;
        segna(campo, n == null ? messaggio : null);
        return n;
    }

    // Costo come Finestre.parseCosto (vuoto = 0); 0 anche se non è valido, ma allora ok() è false
    public double costo(TextField campo, String messaggio) {
        try {
            double c = Finestre.parseCosto(campo.getText());
            segna(campo, null);
            return c;
        } catch (NumberFormatException e) {
            segna(campo, messaggio);
            return 0;
        }
    }

    // Scrive i messaggi, uno per riga, e adatta la finestra al testo; true se non ci sono errori
    public boolean ok(Label etichetta) {
        etichetta.setText(String.join("\n", messaggi));
        if (etichetta.getScene() != null && etichetta.getScene().getWindow() != null) etichetta.getScene().getWindow().sizeToScene();
        return messaggi.isEmpty();
    }
}
