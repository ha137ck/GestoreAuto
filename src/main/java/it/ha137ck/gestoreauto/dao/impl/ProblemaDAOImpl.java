package it.ha137ck.gestoreauto.dao.impl;

import it.ha137ck.gestoreauto.dao.ProblemaDAO;
import it.ha137ck.gestoreauto.util.DatabaseManager;
import it.ha137ck.gestoreauto.entity.Problema;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProblemaDAOImpl implements ProblemaDAO {

    @Override
    public void inserisciProblema(Problema p) throws SQLException {
        String sql = "INSERT INTO Problemi (targa_veicolo, tipo_problema, descrizione, data_segnalazione, urgenza, stato, codice_errore) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(7, p.getCodiceErrore());
            pstmt.setString(1, p.getTargaVeicolo());
            pstmt.setString(2, p.getTipoProblema());
            pstmt.setString(3, p.getDescrizione());
            pstmt.setString(4, p.getDataSegnalazione() != null ? p.getDataSegnalazione().toString() : null);
            pstmt.setString(5, p.getUrgenza());
            pstmt.setString(6, p.getStato());
            pstmt.executeUpdate();
        }
    }

    @Override
    public List<Problema> getProblemiPerTarga(String targa) throws SQLException {
        List<Problema> lista = new ArrayList<>();
        String sql = "SELECT * FROM Problemi WHERE targa_veicolo = ? ORDER BY data_segnalazione DESC";
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, targa);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String dataStr = rs.getString("data_segnalazione");
                LocalDate data = (dataStr != null && !dataStr.isEmpty()) ? LocalDate.parse(dataStr) : null;
                lista.add(new Problema(rs.getInt("id_problema"), rs.getString("targa_veicolo"), rs.getString("tipo_problema"),
                        rs.getString("descrizione"), data, rs.getString("urgenza"), rs.getString("stato"), rs.getString("codice_errore")));
            }
        }
        return lista;
    }

    @Override
    public void aggiornaProblema(Problema p) throws SQLException {
        String sql = "UPDATE Problemi SET tipo_problema = ?, descrizione = ?, data_segnalazione = ?, urgenza = ?, stato = ?, codice_errore = ? WHERE id_problema = ?";
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(6, p.getCodiceErrore());
            pstmt.setString(1, p.getTipoProblema());
            pstmt.setString(2, p.getDescrizione());
            pstmt.setString(3, p.getDataSegnalazione() != null ? p.getDataSegnalazione().toString() : null);
            pstmt.setString(4, p.getUrgenza());
            pstmt.setString(5, p.getStato());
            pstmt.setInt(7, p.getIdProblema());
            pstmt.executeUpdate();
        }
    }

    @Override
    public void eliminaProblema(int id) throws SQLException {
        String sql = "DELETE FROM Problemi WHERE id_problema = ?";
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
}