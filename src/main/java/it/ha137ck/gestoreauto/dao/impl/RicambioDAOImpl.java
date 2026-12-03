package it.ha137ck.gestoreauto.dao.impl;

import it.ha137ck.gestoreauto.dao.RicambioDAO;
import it.ha137ck.gestoreauto.util.DatabaseManager;
import it.ha137ck.gestoreauto.entity.Ricambio;
import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RicambioDAOImpl implements RicambioDAO {

    @Override
    public void inserisciRicambio(Ricambio r) throws SQLException {
        String sql = "INSERT INTO Ricambi (targa_veicolo, nome_ricambio, codice_oem, descrizione, costo, link_acquisto, comprato) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, r.getTargaVeicolo());
            pstmt.setString(2, r.getNomeRicambio());
            pstmt.setString(3, r.getCodiceOEM());
            pstmt.setString(4, r.getDescrizione());
            pstmt.setDouble(5, r.getCosto());
            // Virgola come separatore: quelle dentro un URL diventano %2C
            pstmt.setString(6, r.getLinkAcquisto() != null ? r.getLinkAcquisto().stream().map(l -> l.replace(",", "%2C")).collect(java.util.stream.Collectors.joining(",")) : "");
            pstmt.setInt(7, r.isComprato() ? 1 : 0);
            pstmt.executeUpdate();
        }
    }

    @Override
    public List<Ricambio> getRicambiPerTarga(String targa) throws SQLException {
        List<Ricambio> lista = new ArrayList<>();
        String sql = "SELECT * FROM Ricambi WHERE targa_veicolo = ? ORDER BY nome_ricambio";
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, targa);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String linksStr = rs.getString("link_acquisto");
                // Ricostruiamo la lista di stringhe
                List<String> links = (linksStr != null && !linksStr.isEmpty()) ? Arrays.stream(linksStr.split(",")).map(l -> l.replace("%2C", ",")).collect(java.util.stream.Collectors.toCollection(ArrayList::new)) : new ArrayList<>();
                lista.add(new Ricambio(rs.getInt("id_ricambio"), rs.getString("targa_veicolo"), rs.getString("nome_ricambio"),
                        rs.getString("codice_oem"), rs.getString("descrizione"), rs.getDouble("costo"), links, rs.getInt("comprato") == 1));
            }
        }
        return lista;
    }

    @Override
    public void aggiornaRicambio(Ricambio r) throws SQLException {
        String sql = "UPDATE Ricambi SET nome_ricambio = ?, codice_oem = ?, descrizione = ?, costo = ?, link_acquisto = ?, comprato = ? WHERE id_ricambio = ?";
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, r.getNomeRicambio());
            pstmt.setString(2, r.getCodiceOEM());
            pstmt.setString(3, r.getDescrizione());
            pstmt.setDouble(4, r.getCosto());
            pstmt.setString(5, r.getLinkAcquisto() != null ? r.getLinkAcquisto().stream().map(l -> l.replace(",", "%2C")).collect(java.util.stream.Collectors.joining(",")) : "");
            pstmt.setInt(6, r.isComprato() ? 1 : 0);
            pstmt.setInt(7, r.getIdRicambio());
            pstmt.executeUpdate();
        }
    }

    @Override
    public void eliminaRicambio(int id) throws SQLException {
        String sql = "DELETE FROM Ricambi WHERE id_ricambio = ?";
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
}