package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.ProblemaDAO;
import it.ha137ck.gestoreauto.dao.impl.ProblemaDAOImpl;
import it.ha137ck.gestoreauto.entity.Problema;
import it.ha137ck.gestoreauto.util.Controlli;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.time.LocalDate;

public class FormProblemaController {

    @FXML private TextField campoTipo;
    @FXML private DatePicker campoData;
    @FXML private ComboBox<String> comboUrgenza;
    @FXML private ComboBox<String> comboStato;
    @FXML private TextField campoCodiceErrore;
    @FXML private TextArea campoDescrizione;
    @FXML private Label etichettaErrore;

    private final ProblemaDAO problemaDAO = new ProblemaDAOImpl();
    private String targa;
    private Problema esistente;
    private boolean salvato = false;

    @FXML
    public void initialize() {
        comboUrgenza.getItems().addAll("Bassa", "Media", "Alta");
        comboStato.getItems().addAll("Aperto", "In corso", "Risolto");
        comboUrgenza.setValue("Media");
        comboStato.setValue("Aperto");
    }

    public boolean isSalvato() {
        return salvato;
    }

    // esistente == null: inserimento; altrimenti modifica
    public void prepara(String targa, Problema esistente) {
        this.targa = targa;
        this.esistente = esistente;
        if (esistente == null) {
            campoData.setValue(LocalDate.now());
            return;
        }
        campoTipo.setText(esistente.getTipoProblema());
        campoData.setValue(esistente.getDataSegnalazione());
        if (esistente.getUrgenza() != null) comboUrgenza.setValue(esistente.getUrgenza());
        if (esistente.getStato() != null) comboStato.setValue(esistente.getStato());
        campoCodiceErrore.setText(esistente.getCodiceErrore());
        campoDescrizione.setText(esistente.getDescrizione());
    }

    @FXML
    void salva() {
        Controlli c = new Controlli();
        String tipo = c.testo(campoTipo, "Tipo: è obbligatorio.");
        LocalDate data = c.data(campoData, "Data segnalazione: scegli una data.");
        if (!c.ok(etichettaErrore)) return;
        Problema p = new Problema(esistente == null ? 0 : esistente.getIdProblema(), targa, tipo,
                campoDescrizione.getText().trim(), data, comboUrgenza.getValue(), comboStato.getValue(),
                campoCodiceErrore.getText().trim());
        try {
            if (esistente == null) problemaDAO.inserisciProblema(p);
            else problemaDAO.aggiornaProblema(p);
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
