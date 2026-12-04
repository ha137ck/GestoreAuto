package it.ha137ck.gestoreauto.dao;

import it.ha137ck.gestoreauto.dao.impl.InterventoDAOImpl;
import it.ha137ck.gestoreauto.dao.impl.RicambioDAOImpl;
import it.ha137ck.gestoreauto.dao.impl.VeicoloDAOImpl;
import it.ha137ck.gestoreauto.entity.Intervento;
import it.ha137ck.gestoreauto.entity.Ricambio;
import it.ha137ck.gestoreauto.entity.Veicolo;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DaoBugNotiTest extends BaseDbTest {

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

    @Test
    void linkConPercentualeNonCambia() throws Exception {
        new VeicoloDAOImpl().inserisciVeicolo(new Veicolo("CC333CC", "Fiat Uno", 2000, null, 100, null, null));
        List<String> link = List.of("https://a.it/x?q=1%2C2", "https://b.it/a%252Cb%25,c");
        RicambioDAOImpl dao = new RicambioDAOImpl();
        dao.inserisciRicambio(new Ricambio(0, "CC333CC", "Filtro", "", "", 10, link, false));
        assertEquals(link, dao.getRicambiPerTarga("CC333CC").get(0).getLinkAcquisto());
    }

    @Test
    void interventoAlzaSoloKmMaggiori() throws Exception {
        VeicoloDAOImpl veicoli = new VeicoloDAOImpl();
        veicoli.inserisciVeicolo(new Veicolo("DD444DD", "Fiat Tipo", 2018, null, 50000, null, null));
        InterventoDAOImpl interventi = new InterventoDAOImpl();
        interventi.inserisciIntervento(new Intervento(0, "DD444DD", LocalDate.now(), 40000, "Vecchio", null, 0));
        assertEquals(50000, veicoli.getVeicoloPerTarga("DD444DD").getChilometraggio());
        interventi.inserisciIntervento(new Intervento(0, "DD444DD", LocalDate.now(), 60000, "Tagliando", null, 0));
        assertEquals(60000, veicoli.getVeicoloPerTarga("DD444DD").getChilometraggio());
        Intervento i = interventi.getInterventiPerTarga("DD444DD").get(0);
        i.setKmAlMomento(70000);
        interventi.aggiornaIntervento(i);
        assertEquals(70000, veicoli.getVeicoloPerTarga("DD444DD").getChilometraggio());
    }
}
