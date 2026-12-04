package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.util.Finestre;
import javafx.fxml.FXML;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;

// Barra del titolo della finestra principale: il comportamento (trascinamento, aggancio, pulsanti) è di HeaderBar e Windows
public class BarraTitoloController {

    @FXML private ImageView icona;

    @FXML
    public void initialize() {
        icona.setImage(Finestre.icona());
        icona.setClip(new Circle(12, 12, 12)); // icona ritagliata in forma circolare
    }
}
