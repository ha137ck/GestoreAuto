package it.ha137ck.gestoreauto.dao;

import java.sql.SQLException;
import it.ha137ck.gestoreauto.entity.ManutenzioneFutura;
import java.util.List;

public interface ManutenzioneFuturaDAO {

    void inserisciManutenzione(ManutenzioneFutura m) throws SQLException;
    List<ManutenzioneFutura> getManutenzioniPerTarga(String targa) throws SQLException;
    void aggiornaManutenzione(ManutenzioneFutura m) throws SQLException;
    void eliminaManutenzione(int idManutenzione) throws SQLException;

}