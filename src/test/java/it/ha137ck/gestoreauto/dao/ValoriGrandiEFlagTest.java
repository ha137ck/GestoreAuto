package it.ha137ck.gestoreauto.dao;

import it.ha137ck.gestoreauto.dao.impl.*;
import it.ha137ck.gestoreauto.entity.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ValoriGrandiEFlagTest extends BaseDbTest {

    @Test
    void kmGrandiECostiGrandiESalvatiConFlag() throws Exception {
        new VeicoloDAOImpl().inserisciVeicolo(new Veicolo("AB123CD", "Fiat Panda", 2010, null, 1212121, null, null));
        assertEquals(1212121, new VeicoloDAOImpl().getVeicoloPerTarga("AB123CD").getChilometraggio());

        new InterventoDAOImpl().inserisciIntervento(new Intervento(0, "AB123CD", LocalDate.now(), 1212121, "Tagliando", "", 12345678.9));
        assertEquals(1212121, new InterventoDAOImpl().getInterventiPerTarga("AB123CD").get(0).getKmAlMomento());

        new ManutenzioneFuturaDAOImpl().inserisciManutenzione(new ManutenzioneFutura(0, "AB123CD", "Revisione", "", 1.0, LocalDate.now(), true));
        assertTrue(new ManutenzioneFuturaDAOImpl().getManutenzioniPerTarga("AB123CD").get(0).isCompletata());

        new RicambioDAOImpl().inserisciRicambio(new Ricambio(0, "AB123CD", "Filtro", "", "", 1.0, new java.util.ArrayList<>(List.of()), true));
        assertTrue(new RicambioDAOImpl().getRicambiPerTarga("AB123CD").get(0).isComprato());
    }
}
