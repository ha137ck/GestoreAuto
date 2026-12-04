package it.ha137ck.gestoreauto.dao;

import it.ha137ck.gestoreauto.dao.impl.*;
import it.ha137ck.gestoreauto.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Interventi, manutenzioni, problemi e ricambi: CRUD, ordinamento, cascade e chiave esterna
class FigliDAOTest extends BaseDbTest {

    private static final String TARGA = "AB123CD";

    private final VeicoloDAO veicoli = new VeicoloDAOImpl();
    private final InterventoDAO interventi = new InterventoDAOImpl();
    private final ManutenzioneFuturaDAO manutenzioni = new ManutenzioneFuturaDAOImpl();
    private final ProblemaDAO problemi = new ProblemaDAOImpl();
    private final RicambioDAO ricambi = new RicambioDAOImpl();

    @BeforeEach
    void creaVeicolo() throws Exception {
        veicoli.inserisciVeicolo(new Veicolo(TARGA, "Fiat Panda", 2015, null, 1000, null, null));
    }

    // ---------- Interventi ----------

    @Test
    void interventiCrudEOrdineDalPiuRecente() throws Exception {
        interventi.inserisciIntervento(new Intervento(0, TARGA, LocalDate.of(2024, 1, 10), 50000, "Tagliando", "Olio", 120.50));
        interventi.inserisciIntervento(new Intervento(0, TARGA, LocalDate.of(2025, 6, 1), 60000, "Gomme", null, 400));

        List<Intervento> lista = interventi.getInterventiPerTarga(TARGA);
        assertEquals(2, lista.size());
        assertEquals("Gomme", lista.get(0).getTipoIntervento()); // data più recente per prima
        Intervento tagliando = lista.get(1);
        assertEquals(LocalDate.of(2024, 1, 10), tagliando.getDataIntervento());
        assertEquals(50000, tagliando.getKmAlMomento());
        assertEquals(120.50, tagliando.getCostoTotale(), 0.001);

        tagliando.setCostoTotale(99);
        interventi.aggiornaIntervento(tagliando);
        assertEquals(99, interventi.getInterventiPerTarga(TARGA).get(1).getCostoTotale(), 0.001);

        interventi.eliminaIntervento(tagliando.getIdIntervento());
        assertEquals(1, interventi.getInterventiPerTarga(TARGA).size());
    }

    @Test
    void interventoSenzaDataRestaSenzaData() throws Exception {
        interventi.inserisciIntervento(new Intervento(0, TARGA, null, 0, "Controllo", null, 0));
        assertNull(interventi.getInterventiPerTarga(TARGA).get(0).getDataIntervento());
    }

    // ---------- Manutenzioni ----------

    @Test
    void scadenzeEntroIncludonoScaduteEEscludonoCompletateLontaneESenzaData() throws Exception {
        LocalDate oggi = LocalDate.now();
        manutenzioni.inserisciManutenzione(new ManutenzioneFutura(0, TARGA, "Scaduta", null, 0, oggi.minusDays(5), false));
        manutenzioni.inserisciManutenzione(new ManutenzioneFutura(0, TARGA, "Vicina", null, 0, oggi.plusDays(30), false));
        manutenzioni.inserisciManutenzione(new ManutenzioneFutura(0, TARGA, "Lontana", null, 0, oggi.plusDays(31), false));
        manutenzioni.inserisciManutenzione(new ManutenzioneFutura(0, TARGA, "Fatta", null, 0, oggi.minusDays(5), true));
        manutenzioni.inserisciManutenzione(new ManutenzioneFutura(0, TARGA, "SenzaData", null, 0, null, false));

        List<ManutenzioneFutura> scadenze = manutenzioni.getScadenzeEntro(oggi.plusDays(30));
        assertEquals(List.of("Scaduta", "Vicina"), scadenze.stream().map(ManutenzioneFutura::getTipoManutenzione).toList());
    }

    @Test
    void manutenzioniCrudEOrdineDallaPiuVicina() throws Exception {
        manutenzioni.inserisciManutenzione(new ManutenzioneFutura(0, TARGA, "Revisione", null, 80, LocalDate.of(2027, 3, 1), false));
        manutenzioni.inserisciManutenzione(new ManutenzioneFutura(0, TARGA, "Cinghia", "Distribuzione", 500, LocalDate.of(2026, 12, 1), false));

        List<ManutenzioneFutura> lista = manutenzioni.getManutenzioniPerTarga(TARGA);
        assertEquals("Cinghia", lista.get(0).getTipoManutenzione()); // data prevista più vicina per prima
        ManutenzioneFutura revisione = lista.get(1);
        assertFalse(revisione.isCompletata());

        revisione.setCompletata(true);
        manutenzioni.aggiornaManutenzione(revisione);
        assertTrue(manutenzioni.getManutenzioniPerTarga(TARGA).get(1).isCompletata());

        manutenzioni.eliminaManutenzione(revisione.getIdManutenzione());
        assertEquals(1, manutenzioni.getManutenzioniPerTarga(TARGA).size());
    }

    // ---------- Problemi ----------

    @Test
    void problemiCrudEOrdineDalPiuRecente() throws Exception {
        problemi.inserisciProblema(new Problema(0, TARGA, "Rumore", "Freni", LocalDate.of(2025, 1, 1), "Alta", "Aperto"));
        problemi.inserisciProblema(new Problema(0, TARGA, "Spia", null, LocalDate.of(2026, 1, 1), "Bassa", "Aperto"));

        List<Problema> lista = problemi.getProblemiPerTarga(TARGA);
        assertEquals("Spia", lista.get(0).getTipoProblema());
        Problema rumore = lista.get(1);
        assertEquals("Alta", rumore.getUrgenza());

        rumore.setStato("Risolto");
        problemi.aggiornaProblema(rumore);
        assertEquals("Risolto", problemi.getProblemiPerTarga(TARGA).get(1).getStato());

        problemi.eliminaProblema(rumore.getIdProblema());
        assertEquals(1, problemi.getProblemiPerTarga(TARGA).size());
    }

    // ---------- Ricambi ----------

    @Test
    void ricambiCrudEOrdinePerNome() throws Exception {
        ricambi.inserisciRicambio(new Ricambio(0, TARGA, "Pastiglie", "OEM2", "Anteriori", 45, List.of("https://a.it"), false));
        ricambi.inserisciRicambio(new Ricambio(0, TARGA, "Filtro olio", "OEM1", null, 12, List.of("https://b.it", "https://c.it"), false));

        List<Ricambio> lista = ricambi.getRicambiPerTarga(TARGA);
        assertEquals("Filtro olio", lista.get(0).getNomeRicambio()); // ordine alfabetico
        assertEquals(List.of("https://b.it", "https://c.it"), lista.get(0).getLinkAcquisto());

        Ricambio pastiglie = lista.get(1);
        pastiglie.setComprato(true);
        pastiglie.setLinkAcquisto(List.of());
        ricambi.aggiornaRicambio(pastiglie);
        Ricambio riletto = ricambi.getRicambiPerTarga(TARGA).get(1);
        assertTrue(riletto.isComprato());
        assertTrue(riletto.getLinkAcquisto().isEmpty());

        ricambi.eliminaRicambio(pastiglie.getIdRicambio());
        assertEquals(1, ricambi.getRicambiPerTarga(TARGA).size());
    }

    // ---------- Relazione con il veicolo ----------

    @Test
    void ogniVeicoloVedeSoloLeProprieRighe() throws Exception {
        veicoli.inserisciVeicolo(new Veicolo("ZZ999ZZ", "Fiat Punto", 2010, null, 0, null, null));
        interventi.inserisciIntervento(new Intervento(0, "ZZ999ZZ", LocalDate.now(), 0, "Altro", null, 0));
        assertTrue(interventi.getInterventiPerTarga(TARGA).isEmpty());
        assertEquals(1, interventi.getInterventiPerTarga("ZZ999ZZ").size());
    }

    @Test
    void tuttiInterventiManutenzioniERicambiDiTuttiIVeicoli() throws Exception {
        veicoli.inserisciVeicolo(new Veicolo("ZZ999ZZ", "Fiat Punto", 2010, null, 0, null, null));
        interventi.inserisciIntervento(new Intervento(0, TARGA, LocalDate.of(2024, 1, 1), 0, "Vecchio", null, 10));
        interventi.inserisciIntervento(new Intervento(0, "ZZ999ZZ", LocalDate.of(2025, 1, 1), 0, "Recente", null, 20));
        manutenzioni.inserisciManutenzione(new ManutenzioneFutura(0, TARGA, "Fatta", null, 0, LocalDate.of(2024, 1, 1), true));
        manutenzioni.inserisciManutenzione(new ManutenzioneFutura(0, "ZZ999ZZ", "Da fare", null, 0, LocalDate.of(2027, 1, 1), false));

        assertEquals(List.of("Recente", "Vecchio"), interventi.getTuttiInterventi().stream().map(Intervento::getTipoIntervento).toList());
        assertEquals(List.of("Fatta", "Da fare"), manutenzioni.getTutteManutenzioni().stream().map(ManutenzioneFutura::getTipoManutenzione).toList());
        ricambi.inserisciRicambio(new Ricambio(0, TARGA, "Pastiglie", null, null, 45, List.of(), true));
        ricambi.inserisciRicambio(new Ricambio(0, "ZZ999ZZ", "Filtro", null, null, 12, List.of(), false));
        assertEquals(List.of("Filtro", "Pastiglie"), ricambi.getTuttiRicambi().stream().map(Ricambio::getNomeRicambio).toList());
    }

    @Test
    void eliminaVeicoloEliminaAncheIFigli() throws Exception {
        interventi.inserisciIntervento(new Intervento(0, TARGA, LocalDate.now(), 0, "Tagliando", null, 0));
        manutenzioni.inserisciManutenzione(new ManutenzioneFutura(0, TARGA, "Revisione", null, 0, LocalDate.now(), false));
        problemi.inserisciProblema(new Problema(0, TARGA, "Rumore", null, LocalDate.now(), "Alta", "Aperto"));
        ricambi.inserisciRicambio(new Ricambio(0, TARGA, "Filtro", null, null, 0, List.of(), false));

        veicoli.eliminaVeicolo(TARGA);

        assertTrue(interventi.getInterventiPerTarga(TARGA).isEmpty());
        assertTrue(manutenzioni.getManutenzioniPerTarga(TARGA).isEmpty());
        assertTrue(problemi.getProblemiPerTarga(TARGA).isEmpty());
        assertTrue(ricambi.getRicambiPerTarga(TARGA).isEmpty());
    }

    @Test
    void figlioDiVeicoloInesistenteViolaLaChiaveEsterna() {
        assertThrows(SQLException.class,
                () -> interventi.inserisciIntervento(new Intervento(0, "NONEXIST", LocalDate.now(), 0, "Tagliando", null, 0)));
    }
}
