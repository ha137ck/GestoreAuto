package it.ha137ck.gestoreauto.dao;

import it.ha137ck.gestoreauto.dao.impl.VeicoloDAOImpl;
import it.ha137ck.gestoreauto.entity.Veicolo;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class VeicoloDAOTest extends BaseDbTest {

    private final VeicoloDAO dao = new VeicoloDAOImpl();

    @Test
    void inserisciELeggiConservaTuttiICampi() throws Exception {
        dao.inserisciVeicolo(new Veicolo("AB123CD", "Fiat Panda", 2015, "Benzina", 85000, "ZFA1234567890", "175/65 R14"));
        Veicolo v = dao.getVeicoloPerTarga("AB123CD");
        assertEquals("Fiat Panda", v.getMarcaModello());
        assertEquals(2015, v.getAnnoImmatricolazione());
        assertEquals("Benzina", v.getAlimentazione());
        assertEquals(85000, v.getChilometraggio());
        assertEquals("ZFA1234567890", v.getTelaioVIN());
        assertEquals("175/65 R14", v.getMisuraPneumatici());
    }

    @Test
    void veicoloInesistenteDaNull() throws Exception {
        assertNull(dao.getVeicoloPerTarga("XX000XX"));
    }

    @Test
    void targaDuplicataLanciaSQLException() throws Exception {
        dao.inserisciVeicolo(new Veicolo("AB123CD", "Fiat Panda", 2015, null, 0, null, null));
        assertThrows(SQLException.class,
                () -> dao.inserisciVeicolo(new Veicolo("AB123CD", "Fiat Punto", 2010, null, 0, null, null)));
    }

    @Test
    void getTuttiVeicoliRestituisceTuttiGliInseriti() throws Exception {
        dao.inserisciVeicolo(new Veicolo("AA111AA", "Fiat Panda", 2015, null, 0, null, null));
        dao.inserisciVeicolo(new Veicolo("BB222BB", "Fiat Punto", 2010, null, 0, null, null));
        assertEquals(2, dao.getTuttiVeicoli().size());
    }

    @Test
    void aggiornaModificaICampiMaNonLaTarga() throws Exception {
        dao.inserisciVeicolo(new Veicolo("AB123CD", "Fiat Panda", 2015, "Benzina", 100, null, null));
        dao.aggiornaVeicolo(new Veicolo("AB123CD", "Fiat Panda 4x4", 2016, "Diesel", 90000, "VIN1", "185/65 R15"));
        Veicolo v = dao.getVeicoloPerTarga("AB123CD");
        assertEquals("Fiat Panda 4x4", v.getMarcaModello());
        assertEquals(2016, v.getAnnoImmatricolazione());
        assertEquals("Diesel", v.getAlimentazione());
        assertEquals(90000, v.getChilometraggio());
        assertEquals("VIN1", v.getTelaioVIN());
        assertEquals(1, dao.getTuttiVeicoli().size());
    }

    @Test
    void eliminaRimuoveIlVeicolo() throws Exception {
        dao.inserisciVeicolo(new Veicolo("AB123CD", "Fiat Panda", 2015, null, 0, null, null));
        dao.eliminaVeicolo("AB123CD");
        assertNull(dao.getVeicoloPerTarga("AB123CD"));
    }

    @Test
    void noteSiSalvanoESopravvivonoAllaModificaDelVeicolo() throws Exception {
        Veicolo v = new Veicolo("AB123CD", "Fiat Panda", 2015, null, 0, null, null);
        dao.inserisciVeicolo(v);
        assertNull(dao.getNote("AB123CD"));
        dao.salvaNote("AB123CD", "Cambiare tergicristalli");
        v.setChilometraggio(1000);
        dao.aggiornaVeicolo(v);
        assertEquals("Cambiare tergicristalli", dao.getNote("AB123CD"));
    }
}
