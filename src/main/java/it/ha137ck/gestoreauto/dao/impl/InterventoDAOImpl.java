package it.ha137ck.gestoreauto.dao.impl;

import it.ha137ck.gestoreauto.dao.InterventoDAO;
import it.ha137ck.gestoreauto.util.DatabaseManager;
import it.ha137ck.gestoreauto.entity.Intervento;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InterventoDAOImpl implements InterventoDAO {

    @Override
    public void inserisciIntervento(Intervento i) {
        String sql = "INSERT INTO Interventi (targa_veicolo, data_intervento, km_al_momento, tipo_intervento, descrizione, costo_totale) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, i.getTargaVeicolo());
            pstmt.setString(2, i.getDataIntervento() != null ? i.getDataIntervento().toString() : null);
            pstmt.setInt(3, i.getKmAlMomento());
            pstmt.setString(4, i.getTipoIntervento());
            pstmt.setString(5, i.getDescrizione());
            pstmt.setDouble(6, i.getCostoTotale());
            pstmt.executeUpdate();
        } catch (SQLException e) { System.err.println("Errore: " + e.getMessage()); }
    }

    @Override
    public List<Intervento> getInterventiPerTarga(String targa) {
        List<Intervento> lista = new ArrayList<>();
        String sql = "SELECT * FROM Interventi WHERE targa_veicolo = ?";
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, targa);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String dataStr = rs.getString("data_intervento");
                LocalDate data = (dataStr != null && !dataStr.isEmpty()) ? LocalDate.parse(dataStr) : null;
                lista.add(new Intervento(rs.getInt("id_intervento"), rs.getString("targa_veicolo"), data,
                        rs.getInt("km_al_momento"), rs.getString("tipo_intervento"), rs.getString("descrizione"), rs.getDouble("costo_totale")));
            }
        } catch (SQLException e) { System.err.println("Errore: " + e.getMessage()); }
        return lista;
    }

    @Override
    public void aggiornaIntervento(Intervento i) {
        String sql = "UPDATE Interventi SET data_intervento = ?, km_al_momento = ?, tipo_intervento = ?, descrizione = ?, costo_totale = ? WHERE id_intervento = ?";
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, i.getDataIntervento() != null ? i.getDataIntervento().toString() : null);
            pstmt.setInt(2, i.getKmAlMomento());
            pstmt.setString(3, i.getTipoIntervento());
            pstmt.setString(4, i.getDescrizione());
            pstmt.setDouble(5, i.getCostoTotale());
            pstmt.setInt(6, i.getIdIntervento());
            pstmt.executeUpdate();
        } catch (SQLException e) { System.err.println("Errore: " + e.getMessage()); }
    }

    @Override
    public void eliminaIntervento(int idIntervento) {
        String sql = "DELETE FROM Interventi WHERE id_intervento = ?";
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idIntervento);
            pstmt.executeUpdate();
        } catch (SQLException e) { System.err.println("Errore: " + e.getMessage()); }
    }
}