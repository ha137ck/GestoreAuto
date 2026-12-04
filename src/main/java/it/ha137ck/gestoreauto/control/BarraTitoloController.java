package it.ha137ck.gestoreauto.control;

import it.ha137ck.gestoreauto.util.AnteprimaAggancio;
import it.ha137ck.gestoreauto.util.AnteprimaAggancio.Zona;
import it.ha137ck.gestoreauto.util.Finestre;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.scene.shape.Circle;
import javafx.stage.Screen;
import javafx.stage.Stage;

// Barra del titolo della finestra principale (senza decorazioni), con aggancio ai bordi dello schermo come in Windows
public class BarraTitoloController {

    // MASSIMIZZATA e AGGANCIATA (metà o quarto di schermo) si comportano allo stesso modo: niente margine né ombra
    private enum Stato { NORMALE, MASSIMIZZATA, AGGANCIATA }

    private static final double SOGLIA_TRASCINAMENTO = 6; // px, per non ripristinare con un semplice click

    @FXML private ImageView icona;
    @FXML private Region icoMassimizza;

    private Stage stage;
    private AnteprimaAggancio anteprima;
    private double scartoX, scartoY, pressioneX, pressioneY;
    private boolean trascinata;
    private Stato stato = Stato.NORMALE;
    private Rectangle2D dimensioniPrecedenti;

    @FXML
    public void initialize() {
        icona.setImage(Finestre.icona());
        icona.setClip(new Circle(12, 12, 12)); // icona ritagliata in forma circolare
    }

    public void collega(Stage stage) {
        this.stage = stage;
        this.anteprima = new AnteprimaAggancio(stage);
    }

    // true se la finestra ha dimensioni libere (né massimizzata né agganciata): solo allora si può ridimensionare
    public boolean isNormale() {
        return stato == Stato.NORMALE;
    }

    @FXML
    void premuto(MouseEvent e) {
        scartoX = e.getScreenX() - stage.getX();
        scartoY = e.getScreenY() - stage.getY();
        pressioneX = e.getScreenX();
        pressioneY = e.getScreenY();
        trascinata = false;
    }

    @FXML
    void trascinato(MouseEvent e) {
        if (e.getButton() != MouseButton.PRIMARY) return;
        if (stato != Stato.NORMALE) {
            // trascinando una finestra massimizzata o agganciata torna alle dimensioni di prima, sotto il mouse
            if (Math.hypot(e.getScreenX() - pressioneX, e.getScreenY() - pressioneY) < SOGLIA_TRASCINAMENTO) return;
            double proporzione = e.getSceneX() / stage.getWidth();
            ripristina();
            scartoX = proporzione * stage.getWidth();
            scartoY = e.getSceneY();
        }
        trascinata = true;
        stage.setX(e.getScreenX() - scartoX);
        stage.setY(e.getScreenY() - scartoY);
        Zona zona = AnteprimaAggancio.zonaPer(e.getScreenX(), e.getScreenY());
        if (zona == null) anteprima.nascondi();
        else anteprima.mostra(zona.area());
    }

    // Rilasciando con il mouse su un bordo (o angolo) dello schermo la finestra si aggancia nell'area mostrata dall'anteprima
    @FXML
    void rilasciato(MouseEvent e) {
        boolean eraTrascinata = trascinata;
        trascinata = false;
        anteprima.nascondi();
        if (!eraTrascinata || stato != Stato.NORMALE) return;
        Zona zona = AnteprimaAggancio.zonaPer(e.getScreenX(), e.getScreenY());
        if (zona != null) applica(zona.area(), zona.massimizza() ? Stato.MASSIMIZZATA : Stato.AGGANCIATA);
    }

    @FXML
    void cliccato(MouseEvent e) {
        if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2) {
            if (stato == Stato.NORMALE) massimizza();
            else ripristina();
        }
    }

    @FXML
    void riduci() {
        stage.setIconified(true);
    }

    // Da agganciata il pulsante massimizza; da massimizzata ripristina
    @FXML
    void massimizzaRipristina() {
        if (stato == Stato.MASSIMIZZATA) ripristina();
        else massimizza();
    }

    // setMaximized su una finestra senza bordi coprirebbe la barra delle applicazioni: uso l'area visibile dello schermo
    private void massimizza() {
        var schermi = Screen.getScreensForRectangle(stage.getX(), stage.getY(), stage.getWidth(), stage.getHeight());
        Screen schermo = schermi.isEmpty() ? Screen.getPrimary() : schermi.get(0);
        applica(schermo.getVisualBounds(), Stato.MASSIMIZZATA);
    }

    private void applica(Rectangle2D area, Stato nuovo) {
        // la misura da ripristinare è quella libera: non si sovrascrive agganciando una finestra già agganciata
        if (stato == Stato.NORMALE) {
            dimensioniPrecedenti = new Rectangle2D(stage.getX(), stage.getY(), stage.getWidth(), stage.getHeight());
        }
        // stato prima delle misure: il margine dell'ombra sparisce subito, così la finestra riempie l'area esatta
        aggiornaStato(nuovo);
        stage.setX(area.getMinX());
        stage.setY(area.getMinY());
        stage.setWidth(area.getWidth());
        stage.setHeight(area.getHeight());
    }

    private void ripristina() {
        aggiornaStato(Stato.NORMALE);
        stage.setX(dimensioniPrecedenti.getMinX());
        stage.setY(dimensioniPrecedenti.getMinY());
        stage.setWidth(dimensioniPrecedenti.getWidth());
        stage.setHeight(dimensioniPrecedenti.getHeight());
    }

    // A schermo intero o agganciata gli angoli non sono arrotondati (classe "massimizzata" sulla root, vedi style.css)
    private void aggiornaStato(Stato nuovo) {
        stato = nuovo;
        icoMassimizza.getStyleClass().setAll(nuovo == Stato.MASSIMIZZATA ? "ico-ripristina" : "ico-massimizza");
        var classi = icona.getScene().getRoot().getStyleClass();
        if (nuovo == Stato.NORMALE) classi.remove("massimizzata");
        else if (!classi.contains("massimizzata")) classi.add("massimizzata");
    }

    @FXML
    void chiudi() {
        Platform.exit();
    }
}
