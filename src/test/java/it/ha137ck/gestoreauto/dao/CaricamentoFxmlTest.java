package it.ha137ck.gestoreauto.dao;

import it.ha137ck.gestoreauto.util.Finestre;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.assertNull;

// Tutti gli FXML devono almeno caricarsi (XML valido, fx:id e controller coerenti)
class CaricamentoFxmlTest extends BaseDbTest {

    @Test
    void tuttiGliFxmlSiCaricano() throws Exception {
        System.setProperty("javafx.enablePreview", "true"); // HeaderBar in barra-titolo.fxml (vedi HelloApplication)
        CountDownLatch avvio = new CountDownLatch(1);
        try { Platform.startup(avvio::countDown); } catch (IllegalStateException e) { avvio.countDown(); }
        avvio.await();
        CompletableFuture<String> esito = new CompletableFuture<>();
        Platform.runLater(() -> {
            for (String f : List.of("barra-titolo", "barra-laterale", "dashboard", "scadenze", "pagina-scheda", "main-view",
                    "dettaglio-veicolo", "scheda-interventi", "scheda-manutenzioni", "scheda-problemi", "scheda-ricambi", "form-veicolo", "form-intervento", "form-manutenzione", "form-problema", "form-ricambio")) {
                try {
                    new FXMLLoader(Finestre.class.getResource("/it/ha137ck/gestoreauto/fxml/" + f + ".fxml")).load();
                } catch (Exception e) {
                    esito.complete(f + ": " + e);
                    return;
                }
            }
            esito.complete(null);
        });
        assertNull(esito.get());
    }
}
