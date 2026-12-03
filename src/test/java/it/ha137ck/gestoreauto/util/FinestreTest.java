package it.ha137ck.gestoreauto.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FinestreTest {

    @Test
    void parseCostoAccettaVirgolaEPunto() {
        assertEquals(12.5, Finestre.parseCosto("12,5"), 0.001);
        assertEquals(12.5, Finestre.parseCosto("12.5"), 0.001);
        assertEquals(3, Finestre.parseCosto("  3 "), 0.001);
    }

    @Test
    void parseCostoVuotoVale0() {
        assertEquals(0, Finestre.parseCosto(""), 0.001);
        assertEquals(0, Finestre.parseCosto("   "), 0.001);
    }

    @Test
    void parseCostoRifiutaNegativiENonNumeri() {
        assertThrows(NumberFormatException.class, () -> Finestre.parseCosto("-1"));
        assertThrows(NumberFormatException.class, () -> Finestre.parseCosto("abc"));
    }
}
