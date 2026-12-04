package it.ha137ck.gestoreauto.util;

import javafx.application.Platform;
import javafx.css.PseudoClass;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;

// Ogni campo sbagliato ha il suo messaggio e il suo bordo rosso, quelli giusti no
class ControlliTest {

    private static final PseudoClass ERRATO = PseudoClass.getPseudoClass("errato");

    @Test
    void unMessaggioPerOgniCampoSbagliato() throws Exception {
        CountDownLatch avvio = new CountDownLatch(1);
        try { Platform.startup(avvio::countDown); } catch (IllegalStateException e) { avvio.countDown(); }
        avvio.await();
        CompletableFuture<Void> esito = new CompletableFuture<>();
        Platform.runLater(() -> {
            try {
                TextField km = new TextField("-5"), costo = new TextField("12,5"), tipo = new TextField(" "), anno = new TextField("abc");
                Label errore = new Label();
                Controlli c = new Controlli();
                assertNull(c.intero(km, 0, Integer.MAX_VALUE, "KM"));
                assertEquals(12.5, c.costo(costo, "COSTO"), 0.001);
                assertEquals("", c.testo(tipo, "TIPO"));
                assertNull(c.intero(anno, 1886, 2100, "ANNO"));
                assertFalse(c.ok(errore));
                assertEquals("KM\nTIPO\nANNO", errore.getText());
                assertTrue(km.getPseudoClassStates().contains(ERRATO));
                assertFalse(costo.getPseudoClassStates().contains(ERRATO));

                // corretto il campo, il rosso sparisce al controllo successivo
                km.setText("85000");
                Controlli dopo = new Controlli();
                assertEquals(85000, dopo.intero(km, 0, Integer.MAX_VALUE, "KM"));
                assertTrue(dopo.ok(errore));
                assertEquals("", errore.getText());
                assertFalse(km.getPseudoClassStates().contains(ERRATO));
                esito.complete(null);
            } catch (Throwable t) {
                esito.completeExceptionally(t);
            }
        });
        esito.get();
    }
}
