package it.ha137ck.gestoreauto.dao.impl;

import it.ha137ck.gestoreauto.dao.ManutenzioneFuturaDAO;
import it.ha137ck.gestoreauto.entity.ManutenzioneFutura;
import it.ha137ck.gestoreauto.util.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ManutenzioneFuturaDAOImpl implements ManutenzioneFuturaDAO {

    @Override
    public void inserisciManutenzione(ManutenzioneFutura m) throws SQLException {
        String sql = "INSERT INTO ManutenzioniFuture (targa_veicolo, tipo_manutenzione, descrizione, costo_previsto, data_prevista, completata) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, m.getTargaVeicolo());
            pstmt.setString(2, m.getTipoManutenzione());
            pstmt.setString(3, m.getDescrizione());
            pstmt.setDouble(4, m.getCostoPrevisto());
            pstmt.setString(5, Objects.toString(m.getDataPrevista(), null));
            pstmt.setInt(6, m.isCompletata() ? 1 : 0);
            pstmt.executeUpdate();
        }
    }

    @Override
    public List<ManutenzioneFutura> getManutenzioniPerTarga(String targa) throws SQLException {
        return leggi("SELECT * FROM ManutenzioniFuture WHERE targa_veicolo = ? ORDER BY data_prevista", targa);
    }

    @Override
    public List<ManutenzioneFutura> getTutteManutenzioni() throws SQLException {
        return leggi("SELECT * FROM ManutenzioniFuture ORDER BY data_prevista");
    }

    @Override
    public List<ManutenzioneFutura> getScadenzeEntro(LocalDate limite) throws SQLException {
        // le date sono ISO-8601, quindi il confronto tra stringhe equivale a quello tra date
        return leggi("SELECT * FROM ManutenzioniFuture WHERE completata = 0 AND data_prevista IS NOT NULL AND data_prevista <> '' AND data_prevista <= ? ORDER BY data_prevista",
                limite.toString());
    }

    // Query con zero o più parametri di tipo testo
    private List<ManutenzioneFutura> leggi(String sql, String... parametri) throws SQLException {
        List<ManutenzioneFutura> lista = new ArrayList<>();
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < parametri.length; i++) pstmt.setString(i + 1, parametri[i]);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new ManutenzioneFutura(rs.getInt("id_manutenzione"), rs.getString("targa_veicolo"),
                            rs.getString("tipo_manutenzione"), rs.getString("descrizione"), rs.getDouble("costo_previsto"),
                            DatabaseManager.leggiData(rs, "data_prevista"), rs.getInt("completata") == 1));
                }
            }
        }
        return lista;
    }

    @Override
    public void aggiornaManutenzione(ManutenzioneFutura m) throws SQLException {
        String sql = "UPDATE ManutenzioniFuture SET tipo_manutenzione = ?, descrizione = ?, costo_previsto = ?, data_prevista = ?, completata = ? WHERE id_manutenzione = ?";
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, m.getTipoManutenzione());
            pstmt.setString(2, m.getDescrizione());
            pstmt.setDouble(3, m.getCostoPrevisto());
            pstmt.setString(4, Objects.toString(m.getDataPrevista(), null));
            pstmt.setInt(5, m.isCompletata() ? 1 : 0);
            pstmt.setInt(6, m.getIdManutenzione());
            pstmt.executeUpdate();
        }
    }

    @Override
    public void eliminaManutenzione(int id) throws SQLException {
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM ManutenzioniFuture WHERE id_manutenzione = ?")) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
}
