package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.util.Finestre;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ToggleButton;

import java.io.IOException;
import java.util.Set;

// Menu laterale: resta fisso a sinistra, Finestre.naviga cambia solo il centro del guscio
public class BarraLateraleController {

    // voci che mostrano una scheda del dettaglio con la scelta del veicolo (pagina-scheda.fxml + scheda-<nome>.fxml)
    private static final Set<String> SCHEDE = Set.of("interventi", "manutenzioni", "problemi", "ricambi");

    @FXML
    void vai(ActionEvent e) {
        ToggleButton voce = (ToggleButton) e.getSource();
        voce.setSelected(true); // un secondo click sulla voce attiva non deve spegnerla
        String pagina = (String) voce.getUserData();
        try {
            if (SCHEDE.contains(pagina)) {
                Finestre.<PaginaSchedaController>naviga(voce, "pagina-scheda.fxml", c -> c.setScheda(pagina, voce.getText()));
            } else {
                Finestre.naviga(voce, pagina + ".fxml", null);
            }
        } catch (IOException ex) {
            Finestre.errore("Impossibile aprire la pagina: " + ex.getMessage());
        }
    }

    @FXML
    void esci() {
        Platform.exit();
    }
}
