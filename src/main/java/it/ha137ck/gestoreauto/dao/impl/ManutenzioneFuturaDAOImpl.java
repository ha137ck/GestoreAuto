package it.ha137ck.gestoreauto.dao.impl;

import it.ha137ck.gestoreauto.dao.ManutenzioneFuturaDAO;
import it.ha137ck.gestoreauto.util.DatabaseManager;
import it.ha137ck.gestoreauto.entity.ManutenzioneFutura;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ManutenzioneFuturaDAOImpl implements ManutenzioneFuturaDAO {

    @Override
    public void inserisciManutenzione(ManutenzioneFutura m) throws SQLException {
        String sql = "INSERT INTO ManutenzioniFuture (targa_veicolo, tipo_manutenzione, descrizione, costo_previsto, data_prevista, completata) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, m.getTargaVeicolo());
            pstmt.setString(2, m.getTipoManutenzione());
            pstmt.setString(3, m.getDescrizione());
            pstmt.setDouble(4, m.getCostoPrevisto());
            pstmt.setString(5, m.getDataPrevista() != null ? m.getDataPrevista().toString() : null);
            pstmt.setInt(6, m.isCompletata() ? 1 : 0);
            pstmt.executeUpdate();
        }
    }

    @Override
    public List<ManutenzioneFutura> getManutenzioniPerTarga(String targa) throws SQLException {
        List<ManutenzioneFutura> lista = new ArrayList<>();
        String sql = "SELECT * FROM ManutenzioniFuture WHERE targa_veicolo = ? ORDER BY data_prevista";
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, targa);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) lista.add(daRiga(rs));
        }
        return lista;
    }

    @Override
    public List<ManutenzioneFutura> getScadenzeEntro(LocalDate limite) throws SQLException {
        List<ManutenzioneFutura> lista = new ArrayList<>();
        // le date sono ISO-8601, quindi il confronto tra stringhe equivale a quello tra date
        String sql = "SELECT * FROM ManutenzioniFuture WHERE completata = 0 AND data_prevista IS NOT NULL AND data_prevista <> '' AND data_prevista <= ? ORDER BY data_prevista";
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, limite.toString());
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) lista.add(daRiga(rs));
        }
        return lista;
    }

    private ManutenzioneFutura daRiga(ResultSet rs) throws SQLException {
        String dataStr = rs.getString("data_prevista");
        LocalDate data = (dataStr != null && !dataStr.isEmpty()) ? LocalDate.parse(dataStr) : null;
        return new ManutenzioneFutura(rs.getInt("id_manutenzione"), rs.getString("targa_veicolo"), rs.getString("tipo_manutenzione"),
                rs.getString("descrizione"), rs.getDouble("costo_previsto"), data, rs.getInt("completata") == 1);
    }

    @Override
    public void aggiornaManutenzione(ManutenzioneFutura m) throws SQLException {
        String sql = "UPDATE ManutenzioniFuture SET tipo_manutenzione = ?, descrizione = ?, costo_previsto = ?, data_prevista = ?, completata = ? WHERE id_manutenzione = ?";
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, m.getTipoManutenzione());
            pstmt.setString(2, m.getDescrizione());
            pstmt.setDouble(3, m.getCostoPrevisto());
            pstmt.setString(4, m.getDataPrevista() != null ? m.getDataPrevista().toString() : null);
            pstmt.setInt(5, m.isCompletata() ? 1 : 0);
            pstmt.setInt(6, m.getIdManutenzione());
            pstmt.executeUpdate();
        }
    }

    @Override
    public void eliminaManutenzione(int id) throws SQLException {
        String sql = "DELETE FROM ManutenzioniFuture WHERE id_manutenzione = ?";
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
}