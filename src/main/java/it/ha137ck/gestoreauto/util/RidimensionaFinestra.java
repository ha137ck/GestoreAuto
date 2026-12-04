package it.ha137ck.gestoreauto.util;

import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.layout.Region;
import javafx.scene.Scene;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.util.function.BooleanSupplier;

// Bordi sensibili per ridimensionare una finestra senza decorazioni (lati e angoli); la root deve essere una Region
public final class RidimensionaFinestra {

    private static final double BORDO = 6;

    private final Stage stage;
    private final Scene scena;
    private final BooleanSupplier attivo;
    private boolean sinistra, destra, sopra, sotto, inCorso;
    private double mouseX, mouseY, x, y, larghezza, altezza;

    // Va chiamato dopo stage.setScene(...); "attivo" dice se il ridimensionamento è consentito (non da massimizzata)
    public static void installa(Stage stage, BooleanSupplier attivo) {
        new RidimensionaFinestra(stage, attivo);
    }

    private RidimensionaFinestra(Stage stage, BooleanSupplier attivo) {
        this.stage = stage;
        this.scena = stage.getScene();
        this.attivo = attivo;
        scena.addEventFilter(MouseEvent.MOUSE_MOVED, this::muovi);
        scena.addEventFilter(MouseEvent.MOUSE_PRESSED, this::premi);
        scena.addEventFilter(MouseEvent.MOUSE_DRAGGED, this::trascina);
        scena.addEventFilter(MouseEvent.MOUSE_RELEASED, e -> inCorso = false);
    }

    // I bordi sensibili comprendono il margine trasparente dell'ombra (padding della root) più BORDO px dentro la finestra
    private void bordi(MouseEvent e) {
        Insets margine = ((Region) scena.getRoot()).getInsets();
        sinistra = e.getSceneX() < margine.getLeft() + BORDO;
        destra = e.getSceneX() > scena.getWidth() - margine.getRight() - BORDO;
        sopra = e.getSceneY() < margine.getTop() + BORDO;
        sotto = e.getSceneY() > scena.getHeight() - margine.getBottom() - BORDO;
    }

    private void muovi(MouseEvent e) {
        if (inCorso) return;
        bordi(e);
        if (!attivo.getAsBoolean() || !(sinistra || destra || sopra || sotto)) {
            scena.setCursor(Cursor.DEFAULT);
        } else if ((sinistra && sopra) || (destra && sotto)) {
            scena.setCursor(Cursor.NW_RESIZE);
        } else if ((destra && sopra) || (sinistra && sotto)) {
            scena.setCursor(Cursor.NE_RESIZE);
        } else if (sinistra || destra) {
            scena.setCursor(Cursor.H_RESIZE);
        } else {
            scena.setCursor(Cursor.V_RESIZE);
        }
    }

    private void premi(MouseEvent e) {
        if (e.getButton() != MouseButton.PRIMARY || !attivo.getAsBoolean()) return;
        bordi(e);
        if (!(sinistra || destra || sopra || sotto)) return;
        inCorso = true;
        mouseX = e.getScreenX();
        mouseY = e.getScreenY();
        x = stage.getX();
        y = stage.getY();
        larghezza = stage.getWidth();
        altezza = stage.getHeight();
        e.consume(); // il click sul bordo non deve arrivare ai controlli sotto
    }

    private void trascina(MouseEvent e) {
        if (!inCorso) return;
        double dx = e.getScreenX() - mouseX, dy = e.getScreenY() - mouseY;
        double nx = x, ny = y, nw = larghezza, nh = altezza;
        if (destra) nw = Math.max(stage.getMinWidth(), larghezza + dx);
        if (sotto) nh = Math.max(stage.getMinHeight(), altezza + dy);
        if (sinistra) {
            nw = Math.max(stage.getMinWidth(), larghezza - dx);
            nx = x + larghezza - nw; // il lato destro resta fermo
        }
        if (sopra) {
            nh = Math.max(stage.getMinHeight(), altezza - dy);
            ny = y + altezza - nh; // il lato inferiore resta fermo
        }
        stage.setX(nx);
        stage.setY(ny);
        stage.setWidth(nw);
        stage.setHeight(nh);
        e.consume();
    }
}
