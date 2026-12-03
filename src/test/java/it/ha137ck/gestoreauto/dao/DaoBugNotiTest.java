package it.ha137ck.gestoreauto.dao;

import it.ha137ck.gestoreauto.dao.impl.RicambioDAOImpl;
import it.ha137ck.gestoreauto.dao.impl.VeicoloDAOImpl;
import it.ha137ck.gestoreauto.entity.Ricambio;
import it.ha137ck.gestoreauto.entity.Veicolo;
import it.ha137ck.gestoreauto.util.DatabaseManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DaoBugNotiTest {

    @BeforeAll
    static void creaDatabaseTemporaneo() throws Exception {
        File f = File.createTempFile("gestore_auto_test", ".db");
        f.deleteOnExit();
        System.setProperty("gestoreauto.db", f.getAbsolutePath()); // prima del primo uso di DatabaseManager
        DatabaseManager.inizializzaDatabase();
    }

    @Test
    void annoNullRestaNull() throws Exception {
        VeicoloDAOImpl dao = new VeicoloDAOImpl();
        dao.inserisciVeicolo(new Veicolo("AA111AA", "Fiat Panda", null, null, 100, null, null));
        assertNull(dao.getVeicoloPerTarga("AA111AA").getAnnoImmatricolazione());
    }

    @Test
    void linkConVirgolaNonSiSpezza() throws Exception {
        new VeicoloDAOImpl().inserisciVeicolo(new Veicolo("BB222BB", "Fiat Punto", 2010, null, 100, null, null));
        List<String> link = List.of("https://a.it/x?q=1,2", "https://b.it");
        RicambioDAOImpl dao = new RicambioDAOImpl();
        dao.inserisciRicambio(new Ricambio(0, "BB222BB", "Filtro", "", "", 10, link, false));
        assertEquals(link, dao.getRicambiPerTarga("BB222BB").get(0).getLinkAcquisto());
    }
}
