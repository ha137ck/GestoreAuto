package it.ha137ck.gestoreauto.dao;

import it.ha137ck.gestoreauto.entity.Problema;
import java.util.List;

public interface ProblemaDAO {

    void inserisciProblema(Problema p);
    List<Problema> getProblemiPerTarga(String targa);
    void aggiornaProblema(Problema p);
    void eliminaProblema(int idProblema);

}