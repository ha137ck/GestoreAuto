package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.ManutenzioneFuturaDAO;
import it.ha137ck.gestoreauto.dao.impl.ManutenzioneFuturaDAOImpl;
import it.ha137ck.gestoreauto.entity.ManutenzioneFutura;
import it.ha137ck.gestoreauto.util.Finestre;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.sql.SQLException;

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
        String tipo = campoTipo.getText().trim();
        if (tipo.isEmpty() || campoData.getValue() == null) {
            etichettaErrore.setText("Tipo e Data prevista sono obbligatori.");
            return;
        }
        double costo;
        try {
            costo = Finestre.parseCosto(campoCosto.getText());
        } catch (NumberFormatException e) {
            etichettaErrore.setText("Il costo deve essere un numero non negativo.");
            return;
        }
        ManutenzioneFutura m = new ManutenzioneFutura(esistente == null ? 0 : esistente.getIdManutenzione(), targa, tipo,
                campoDescrizione.getText().trim(), costo, campoData.getValue(), checkCompletata.isSelected());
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
