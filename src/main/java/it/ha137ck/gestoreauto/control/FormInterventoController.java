package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.InterventoDAO;
import it.ha137ck.gestoreauto.dao.impl.InterventoDAOImpl;
import it.ha137ck.gestoreauto.entity.Intervento;
import it.ha137ck.gestoreauto.util.Controlli;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.time.LocalDate;

public class FormInterventoController {

    @FXML private DatePicker campoData;
    @FXML private TextField campoKm;
    @FXML private TextField campoTipo;
    @FXML private TextArea campoDescrizione;
    @FXML private TextField campoCosto;
    @FXML private Label etichettaErrore;

    private final InterventoDAO interventoDAO = new InterventoDAOImpl();
    private String targa;
    private Intervento esistente;
    private boolean salvato = false;

    public boolean isSalvato() {
        return salvato;
    }

    // esistente == null: inserimento; altrimenti modifica
    public void prepara(String targa, Intervento esistente) {
        this.targa = targa;
        this.esistente = esistente;
        if (esistente == null) {
            campoData.setValue(LocalDate.now());
            return;
        }
        campoData.setValue(esistente.getDataIntervento());
        campoKm.setText(String.valueOf(esistente.getKmAlMomento()));
        campoTipo.setText(esistente.getTipoIntervento());
        campoDescrizione.setText(esistente.getDescrizione());
        campoCosto.setText(String.valueOf(esistente.getCostoTotale()));
    }

    @FXML
    void salva() {
        Controlli c = new Controlli();
        LocalDate data = c.data(campoData, "Data: scegli la data dell'intervento.");
        Integer km = c.intero(campoKm, 0, Integer.MAX_VALUE, "Km al momento: inserisci un numero intero non negativo (es. 85000).");
        String tipo = c.testo(campoTipo, "Tipo: è obbligatorio.");
        double costo = c.costo(campoCosto, "Costo totale: inserisci un importo non negativo (es. 120,50) o lascia vuoto.");
        if (!c.ok(etichettaErrore)) return;
        Intervento i = new Intervento(esistente == null ? 0 : esistente.getIdIntervento(), targa, data,
                km, tipo, campoDescrizione.getText().trim(), costo);
        try {
            // il DAO alza anche i km del veicolo, nella stessa transazione
            if (esistente == null) interventoDAO.inserisciIntervento(i);
            else interventoDAO.aggiornaIntervento(i);
        } catch (SQLException e) {
            etichettaErrore.setText("Errore del database: " + e.getMessage());
            return;
        }
        salvato = true;
        annulla();
    }

    @FXML
    void annulla() {
        campoTipo.getScene().getWindow().hide();
    }
}
