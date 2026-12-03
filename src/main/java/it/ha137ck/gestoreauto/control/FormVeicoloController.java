package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.VeicoloDAO;
import it.ha137ck.gestoreauto.dao.impl.VeicoloDAOImpl;
import it.ha137ck.gestoreauto.entity.Veicolo;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.time.Year;

public class FormVeicoloController {

    @FXML private TextField campoTarga;
    @FXML private TextField campoMarcaModello;
    @FXML private TextField campoAnno;
    @FXML private ComboBox<String> comboAlimentazione;
    @FXML private TextField campoKm;
    @FXML private TextField campoTelaioVIN;
    @FXML private TextField campoMisuraPneumatici;
    @FXML private Label etichettaErrore;

    private final VeicoloDAO veicoloDAO = new VeicoloDAOImpl();
    private Veicolo esistente;
    private boolean salvato = false;

    @FXML
    public void initialize() {
        comboAlimentazione.getItems().addAll("Benzina", "Diesel", "GPL", "Metano", "Ibrida", "Elettrica");
    }

    public boolean isSalvato() {
        return salvato;
    }

    // Modalità modifica: precompila i campi e blocca la targa (è la chiave primaria)
    public void prepara(Veicolo esistente) {
        this.esistente = esistente;
        campoTarga.setText(esistente.getTarga());
        campoTarga.setDisable(true);
        campoMarcaModello.setText(esistente.getMarcaModello());
        if (esistente.getAnnoImmatricolazione() != null) campoAnno.setText(String.valueOf(esistente.getAnnoImmatricolazione()));
        comboAlimentazione.setValue(esistente.getAlimentazione());
        campoKm.setText(String.valueOf(esistente.getChilometraggio()));
        campoTelaioVIN.setText(esistente.getTelaioVIN());
        campoMisuraPneumatici.setText(esistente.getMisuraPneumatici());
    }

    @FXML
    void salva(ActionEvent event) {
        String targa = campoTarga.getText().trim().toUpperCase();
        String marcaModello = campoMarcaModello.getText().trim();
        if (targa.isEmpty() || marcaModello.isEmpty()) {
            etichettaErrore.setText("Targa e Marca/Modello sono obbligatori.");
            return;
        }
        int anno, km;
        try {
            anno = Integer.parseInt(campoAnno.getText().trim());
            km = Integer.parseInt(campoKm.getText().trim());
        } catch (NumberFormatException e) {
            etichettaErrore.setText("Anno e chilometraggio devono essere numeri interi.");
            return;
        }
        if (anno < 1886 || anno > Year.now().getValue() + 1 || km < 0) {
            etichettaErrore.setText("Anno o chilometraggio non validi.");
            return;
        }
        try {
            Veicolo v = new Veicolo(targa, marcaModello, anno, comboAlimentazione.getValue(), km,
                    campoTelaioVIN.getText().trim(), campoMisuraPneumatici.getText().trim());
            if (esistente != null) {
                veicoloDAO.aggiornaVeicolo(v);
            } else {
                if (veicoloDAO.getVeicoloPerTarga(targa) != null) {
                    etichettaErrore.setText("Esiste già un veicolo con targa " + targa + ".");
                    return;
                }
                veicoloDAO.inserisciVeicolo(v);
            }
        } catch (SQLException e) {
            etichettaErrore.setText("Errore del database: " + e.getMessage());
            return;
        }
        salvato = true;
        annulla(event);
    }

    @FXML
    void annulla(ActionEvent event) {
        campoTarga.getScene().getWindow().hide();
    }
}
