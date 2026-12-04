package it.ha137ck.gestoreauto.util;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Insets;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import javafx.util.Duration;

// Aggancio ai bordi dello schermo come in Windows: zone sensibili e anteprima trasparente della posizione che la finestra prenderà
public final class AnteprimaAggancio {

    // Dove si aggancia la finestra: "area" in coordinate dello schermo; "massimizza" vale per il bordo superiore
    public record Zona(Rectangle2D area, boolean massimizza) {}

    private static final double BORDO = 2;    // px dal bordo dello schermo che attivano l'aggancio
    private static final double ANGOLO = 40;  // px lungo il bordo dove scatta l'angolo (un quarto di schermo)

    // Zona di aggancio per la posizione del mouse (coordinate schermo), null se il mouse non è sui bordi
    public static Zona zonaPer(double x, double y) {
        var schermi = Screen.getScreensForRectangle(x, y, 1, 1);
        if (schermi.isEmpty()) return null;
        Rectangle2D bordi = schermi.get(0).getBounds();
        Rectangle2D area = schermi.get(0).getVisualBounds(); // esclude la barra delle applicazioni
        boolean aSx = x <= bordi.getMinX() + BORDO, aDx = x >= bordi.getMaxX() - BORDO - 1;
        boolean aSu = y <= bordi.getMinY() + BORDO, aGiu = y >= bordi.getMaxY() - BORDO - 1;
        boolean vicinoSx = x <= bordi.getMinX() + ANGOLO, vicinoDx = x >= bordi.getMaxX() - ANGOLO;
        boolean vicinoSu = y <= bordi.getMinY() + ANGOLO, vicinoGiu = y >= bordi.getMaxY() - ANGOLO;

        int colonna = (aSx || ((aSu || aGiu) && vicinoSx)) ? -1 : (aDx || ((aSu || aGiu) && vicinoDx)) ? 1 : 0;
        if (colonna == 0) return aSu ? new Zona(area, true) : null; // solo il bordo alto: schermo intero
        int riga = vicinoSu ? -1 : vicinoGiu ? 1 : 0;               // vicino a un angolo: un quarto, altrimenti metà schermo
        double larghezza = area.getWidth() / 2;
        double altezza = riga == 0 ? area.getHeight() : area.getHeight() / 2;
        double sx = colonna < 0 ? area.getMinX() : area.getMinX() + larghezza;
        double sy = riga == 1 ? area.getMinY() + area.getHeight() / 2 : area.getMinY();
        return new Zona(new Rectangle2D(sx, sy, larghezza, altezza), false);
    }

    private final Window proprietaria;
    private final Stage finestra = new Stage(StageStyle.TRANSPARENT);
    private final DoubleProperty avanzamento = new SimpleDoubleProperty();
    private Rectangle2D attuale, partenza;
    private Timeline animazione;

    public AnteprimaAggancio(Window proprietaria) {
        this.proprietaria = proprietaria;
        Region riquadro = new Region();
        riquadro.getStyleClass().add("anteprima-aggancio");
        StackPane radice = new StackPane(riquadro);
        radice.getStyleClass().add("anteprima");
        radice.setPadding(new Insets(8)); // la finestra vera, agganciata, ha un piccolo scarto dal bordo
        Scene scena = Finestre.tema(new Scene(radice));
        scena.setFill(Color.TRANSPARENT);
        finestra.initOwner(proprietaria);
        finestra.setScene(scena);
        avanzamento.addListener((o, a, b) -> {
            double t = b.doubleValue();
            imposta(new Rectangle2D(
                    partenza.getMinX() + (attuale.getMinX() - partenza.getMinX()) * t,
                    partenza.getMinY() + (attuale.getMinY() - partenza.getMinY()) * t,
                    partenza.getWidth() + (attuale.getWidth() - partenza.getWidth()) * t,
                    partenza.getHeight() + (attuale.getHeight() - partenza.getHeight()) * t));
        });
    }

    private void imposta(Rectangle2D r) {
        finestra.setX(r.getMinX());
        finestra.setY(r.getMinY());
        finestra.setWidth(r.getWidth());
        finestra.setHeight(r.getHeight());
    }

    public boolean isVisibile() {
        return finestra.isShowing();
    }

    public Rectangle2D getArea() {
        return attuale;
    }

    // Mostra l'anteprima su "area"; se è già visibile si sposta con una breve animazione
    public void mostra(Rectangle2D area) {
        if (animazione != null) animazione.stop();
        if (!finestra.isShowing()) {
            attuale = area;
            imposta(area);
            finestra.setOpacity(0);
            finestra.show();
            proprietaria.requestFocus(); // l'anteprima non deve togliere il focus alla finestra trascinata
            animazione = new Timeline(new KeyFrame(Duration.millis(150), new KeyValue(finestra.opacityProperty(), 1, Interpolator.EASE_OUT)));
        } else {
            if (area.equals(attuale)) return;
            partenza = new Rectangle2D(finestra.getX(), finestra.getY(), finestra.getWidth(), finestra.getHeight());
            attuale = area;
            avanzamento.set(0);
            animazione = new Timeline(new KeyFrame(Duration.millis(150), new KeyValue(avanzamento, 1, Interpolator.EASE_BOTH)));
        }
        animazione.play();
    }

    public void nascondi() {
        if (animazione != null) animazione.stop();
        if (finestra.isShowing()) finestra.hide();
        attuale = null;
    }
}
