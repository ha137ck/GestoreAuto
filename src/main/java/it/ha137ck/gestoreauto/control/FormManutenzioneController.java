package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.ManutenzioneFuturaDAO;
import it.ha137ck.gestoreauto.dao.impl.ManutenzioneFuturaDAOImpl;
import it.ha137ck.gestoreauto.entity.ManutenzioneFutura;
import it.ha137ck.gestoreauto.util.Controlli;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.time.LocalDate;

public class FormManutenzioneController {

    @FXML private TextField campoTipo;
    @FXML private DatePicker campoData;
    @FXML private TextArea campoDescrizione;
    @FXML private TextField campoCosto;
    @FXML private CheckBox checkCompletata;
    @FXML private Label etichettaErrore;

    private final ManutenzioneFuturaDAO manutenzioneDAO = new ManutenzioneFuturaDAOImpl();
    private String targa;
    private ManutenzioneFutura esistente;
    private boolean salvato = false;

    public boolean isSalvato() {
        return salvato;
    }

    // esistente == null: inserimento; altrimenti modifica
    public void prepara(String targa, ManutenzioneFutura esistente) {
        this.targa = targa;
        this.esistente = esistente;
        if (esistente == null) return;
        campoTipo.setText(esistente.getTipoManutenzione());
        campoData.setValue(esistente.getDataPrevista());
        campoDescrizione.setText(esistente.getDescrizione());
        campoCosto.setText(String.valueOf(esistente.getCostoPrevisto()));
        checkCompletata.setSelected(esistente.isCompletata());
    }

    @FXML
    void salva() {
        Controlli c = new Controlli();
        String tipo = c.testo(campoTipo, "Tipo: è obbligatorio.");
        LocalDate data = c.data(campoData, "Data prevista: scegli una data.");
        double costo = c.costo(campoCosto, "Costo previsto: inserisci un importo non negativo (es. 120,50) o lascia vuoto.");
        if (!c.ok(etichettaErrore)) return;
        ManutenzioneFutura m = new ManutenzioneFutura(esistente == null ? 0 : esistente.getIdManutenzione(), targa, tipo,
                campoDescrizione.getText().trim(), costo, data, checkCompletata.isSelected());
        try {
            if (esistente == null) manutenzioneDAO.inserisciManutenzione(m);
            else manutenzioneDAO.aggiornaManutenzione(m);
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
