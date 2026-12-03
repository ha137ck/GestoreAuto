package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.InterventoDAO;
import it.ha137ck.gestoreauto.dao.impl.InterventoDAOImpl;
import it.ha137ck.gestoreauto.entity.Intervento;
import it.ha137ck.gestoreauto.dao.VeicoloDAO;
import it.ha137ck.gestoreauto.dao.impl.VeicoloDAOImpl;
import it.ha137ck.gestoreauto.entity.Veicolo;
import it.ha137ck.gestoreauto.util.Finestre;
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
    private final VeicoloDAO veicoloDAO = new VeicoloDAOImpl();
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
        String tipo = campoTipo.getText().trim();
        if (campoData.getValue() == null || tipo.isEmpty()) {
            etichettaErrore.setText("Data e Tipo sono obbligatori.");
            return;
        }
        int km;
        double costo;
        try {
            km = Integer.parseInt(campoKm.getText().trim());
            costo = Finestre.parseCosto(campoCosto.getText());
        } catch (NumberFormatException e) {
            etichettaErrore.setText("Km (intero) e costo devono essere numeri non negativi.");
            return;
        }
        if (km < 0) {
            etichettaErrore.setText("I km non possono essere negativi.");
            return;
        }
        Intervento i = new Intervento(esistente == null ? 0 : esistente.getIdIntervento(), targa, campoData.getValue(),
                km, tipo, campoDescrizione.getText().trim(), costo);
        try {
            if (esistente == null) interventoDAO.inserisciIntervento(i);
            else interventoDAO.aggiornaIntervento(i);
            Veicolo v = veicoloDAO.getVeicoloPerTarga(targa);
            if (v != null && km > v.getChilometraggio()) {
                v.setChilometraggio(km);
                veicoloDAO.aggiornaVeicolo(v);
            }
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
