package it.ha137ck.gestoreauto.dao;

import it.ha137ck.gestoreauto.dao.impl.VeicoloDAOImpl;
import it.ha137ck.gestoreauto.util.DatabaseManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import java.io.File;

// Database temporaneo condiviso: l'URL di DatabaseManager è fissato al primo uso, quindi vale per tutte le classi di test.
abstract class BaseDbTest {

    @BeforeAll
    static void creaDatabaseTemporaneo() throws Exception {
        if (System.getProperty("gestoreauto.db") == null) {
            File f = File.createTempFile("gestore_auto_test", ".db");
            f.deleteOnExit();
            System.setProperty("gestoreauto.db", f.getAbsolutePath());
        }
        DatabaseManager.inizializzaDatabase();
    }

    // Ogni test parte da database vuoto (il cascade svuota anche le tabelle figlie)
    @BeforeEach
    void svuota() throws Exception {
        VeicoloDAOImpl dao = new VeicoloDAOImpl();
        for (var v : dao.getTuttiVeicoli()) dao.eliminaVeicolo(v.getTarga());
    }
}
