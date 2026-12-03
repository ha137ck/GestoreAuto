package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.RicambioDAO;
import it.ha137ck.gestoreauto.dao.impl.RicambioDAOImpl;
import it.ha137ck.gestoreauto.entity.Ricambio;
import it.ha137ck.gestoreauto.util.Finestre;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FormRicambioController {

    @FXML private TextField campoNome;
    @FXML private TextField campoOem;
    @FXML private TextArea campoDescrizione;
    @FXML private TextField campoCosto;
    @FXML private TextArea campoLink;
    @FXML private CheckBox checkComprato;
    @FXML private Label etichettaErrore;

    private final RicambioDAO ricambioDAO = new RicambioDAOImpl();
    private String targa;
    private Ricambio esistente;
    private boolean salvato = false;

    public boolean isSalvato() {
        return salvato;
    }

    // esistente == null: inserimento; altrimenti modifica
    public void prepara(String targa, Ricambio esistente) {
        this.targa = targa;
        this.esistente = esistente;
        if (esistente == null) return;
        campoNome.setText(esistente.getNomeRicambio());
        campoOem.setText(esistente.getCodiceOEM());
        campoDescrizione.setText(esistente.getDescrizione());
        campoCosto.setText(String.valueOf(esistente.getCosto()));
        if (esistente.getLinkAcquisto() != null) campoLink.setText(String.join("\n", esistente.getLinkAcquisto()));
        checkComprato.setSelected(esistente.isComprato());
    }

    @FXML
    void salva() {
        String nome = campoNome.getText().trim();
        if (nome.isEmpty()) {
            etichettaErrore.setText("Il nome del ricambio è obbligatorio.");
            return;
        }
        double costo;
        try {
            costo = Finestre.parseCosto(campoCosto.getText());
        } catch (NumberFormatException e) {
            etichettaErrore.setText("Il costo deve essere un numero non negativo.");
            return;
        }
        // Lista modificabile, una riga = un link (il DAO li salva separati da virgola)
        List<String> link = new ArrayList<>();
        Arrays.stream(campoLink.getText().split("\\R")).map(String::trim).filter(s -> !s.isEmpty()).forEach(link::add);
        Ricambio r = new Ricambio(esistente == null ? 0 : esistente.getIdRicambio(), targa, nome, campoOem.getText().trim(),
                campoDescrizione.getText().trim(), costo, link, checkComprato.isSelected());
        try {
            if (esistente == null) ricambioDAO.inserisciRicambio(r);
            else ricambioDAO.aggiornaRicambio(r);
        } catch (SQLException e) {
            etichettaErrore.setText("Errore del database: " + e.getMessage());
            return;
        }
        salvato = true;
        annulla();
    }

    @FXML
    void annulla() {
        campoNome.getScene().getWindow().hide();
    }
}
