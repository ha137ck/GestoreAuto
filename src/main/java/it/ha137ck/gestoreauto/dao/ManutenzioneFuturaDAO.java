package it.ha137ck.gestoreauto.dao;

import java.sql.SQLException;
import it.ha137ck.gestoreauto.entity.ManutenzioneFutura;
import java.time.LocalDate;
import java.util.List;

public interface ManutenzioneFuturaDAO {

    void inserisciManutenzione(ManutenzioneFutura m) throws SQLException;
    List<ManutenzioneFutura> getManutenzioniPerTarga(String targa) throws SQLException;
    // manutenzioni di tutti i veicoli, completate comprese
    List<ManutenzioneFutura> getTutteManutenzioni() throws SQLException;
    // manutenzioni non completate con data prevista entro il limite (comprese quelle già scadute), di tutti i veicoli
    List<ManutenzioneFutura> getScadenzeEntro(LocalDate limite) throws SQLException;
    void aggiornaManutenzione(ManutenzioneFutura m) throws SQLException;
    void eliminaManutenzione(int idManutenzione) throws SQLException;

}