package it.ha137ck.gestoreauto.dao;

import java.sql.SQLException;
import it.ha137ck.gestoreauto.entity.Intervento;
import java.util.List;

public interface InterventoDAO {

    void inserisciIntervento(Intervento intervento) throws SQLException;
    List<Intervento> getInterventiPerTarga(String targa) throws SQLException;
    // interventi di tutti i veicoli, dal più recente
    List<Intervento> getTuttiInterventi() throws SQLException;
    void aggiornaIntervento(Intervento intervento) throws SQLException;
    void eliminaIntervento(int idIntervento) throws SQLException;

}