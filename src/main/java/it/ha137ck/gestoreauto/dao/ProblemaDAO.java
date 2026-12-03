package it.ha137ck.gestoreauto.dao;

import java.sql.SQLException;
import it.ha137ck.gestoreauto.entity.Problema;
import java.util.List;

public interface ProblemaDAO {

    void inserisciProblema(Problema p) throws SQLException;
    List<Problema> getProblemiPerTarga(String targa) throws SQLException;
    void aggiornaProblema(Problema p) throws SQLException;
    void eliminaProblema(int idProblema) throws SQLException;

}