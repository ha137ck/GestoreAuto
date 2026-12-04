package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.dao.VeicoloDAO;
import it.ha137ck.gestoreauto.dao.impl.VeicoloDAOImpl;
import it.ha137ck.gestoreauto.entity.Veicolo;
import it.ha137ck.gestoreauto.util.Controlli;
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
    void salva() {
        Controlli c = new Controlli();
        String targa = c.testo(campoTarga, "Targa: è obbligatoria.").toUpperCase();
        String marcaModello = c.testo(campoMarcaModello, "Marca e Modello: è obbligatorio.");
        int annoMassimo = Year.now().getValue() + 1;
        Integer anno = c.intero(campoAnno, 1886, annoMassimo, "Anno immatricolazione: inserisci un anno tra 1886 e " + annoMassimo + ".");
        Integer km = c.intero(campoKm, 0, Integer.MAX_VALUE, "Chilometraggio: inserisci un numero intero non negativo (es. 85000).");
        if (!c.ok(etichettaErrore)) return;
        try {
            Veicolo v = new Veicolo(targa, marcaModello, anno, comboAlimentazione.getValue(), km,
                    campoTelaioVIN.getText().trim(), campoMisuraPneumatici.getText().trim());
            if (esistente != null) {
                veicoloDAO.aggiornaVeicolo(v);
            } else {
                if (veicoloDAO.getVeicoloPerTarga(targa) != null) {
                    Controlli duplicata = new Controlli();
                    duplicata.segna(campoTarga, "Targa: esiste già un veicolo con targa " + targa + ".");
                    duplicata.ok(etichettaErrore);
                    return;
                }
                veicoloDAO.inserisciVeicolo(v);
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
        campoTarga.getScene().getWindow().hide();
    }
}
