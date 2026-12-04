package it.ha137ck.gestoreauto.dao;

import java.sql.SQLException;
import it.ha137ck.gestoreauto.entity.Ricambio;
import java.util.List;

public interface RicambioDAO {

    void inserisciRicambio(Ricambio r) throws SQLException;
    List<Ricambio> getRicambiPerTarga(String targa) throws SQLException;
    // ricambi di tutti i veicoli, comprati compresi
    List<Ricambio> getTuttiRicambi() throws SQLException;
    void aggiornaRicambio(Ricambio r) throws SQLException;
    void eliminaRicambio(int idRicambio) throws SQLException;

}