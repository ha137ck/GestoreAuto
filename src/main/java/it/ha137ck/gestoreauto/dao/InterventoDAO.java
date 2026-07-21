package it.ha137ck.gestoreauto.dao;

import it.ha137ck.gestoreauto.entity.Intervento;
import java.util.List;

public interface InterventoDAO {

    void inserisciIntervento(Intervento intervento);
    List<Intervento> getInterventiPerTarga(String targa);
    void aggiornaIntervento(Intervento intervento);
    void eliminaIntervento(int idIntervento);

}