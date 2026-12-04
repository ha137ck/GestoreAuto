package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.util.Finestre;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableView;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

// Parte comune delle schede del dettaglio: tabella di un tipo di dato del veicolo con Aggiungi, Modifica ed Elimina.
// FXMLLoader inietta anche i campi @FXML e trova i gestori di questa superclasse.
public abstract class SchedaBase<T> {

    @FXML protected TableView<T> tabella;
    protected String targa;

    private final String nome;        // "intervento": titoli dei form
    private final String unoSolo;     // "un intervento": "Seleziona un intervento."
    private final String selezionato; // "l'intervento selezionato": conferma dell'eliminazione

    protected SchedaBase(String nome, String unoSolo, String selezionato) {
        this.nome = nome;
        this.unoSolo = unoSolo;
        this.selezionato = selezionato;
    }

    protected abstract List<T> leggi(String targa) throws SQLException;

    protected abstract void cancella(T elemento) throws SQLException;

    // Apre il form modale (esistente == null: inserimento) e dice se l'utente ha salvato
    protected abstract boolean apriForm(T esistente, String titolo) throws IOException;

    public void carica(String targa) {
        this.targa = targa;
        ricarica();
    }

    private void ricarica() {
        try {
            tabella.setItems(FXCollections.observableArrayList(leggi(targa)));
        } catch (SQLException e) {
            Finestre.errore("Errore di lettura dal database: " + e.getMessage());
        }
    }

    // Dopo un salvataggio dal form
    protected void dopoSalvataggio() {
        ricarica();
    }

    @FXML
    void aggiungi() {
        form(null);
    }

    @FXML
    void modifica() {
        T scelto = selezione();
        if (scelto != null) form(scelto);
    }

    @FXML
    void elimina() {
        T scelto = selezione();
        if (scelto == null || !Finestre.conferma("Eliminare " + selezionato + "?")) return;
        try {
            cancella(scelto);
        } catch (SQLException e) {
            Finestre.errore("Errore del database: " + e.getMessage());
        }
        ricarica();
    }

    private T selezione() {
        T scelto = tabella.getSelectionModel().getSelectedItem();
        if (scelto == null) Finestre.info("Seleziona " + unoSolo + ".");
        return scelto;
    }

    private void form(T esistente) {
        try {
            if (apriForm(esistente, (esistente == null ? "Aggiungi " : "Modifica ") + nome)) dopoSalvataggio();
        } catch (IOException e) {
            Finestre.errore("Impossibile aprire il form: " + e.getMessage());
        }
    }
}
