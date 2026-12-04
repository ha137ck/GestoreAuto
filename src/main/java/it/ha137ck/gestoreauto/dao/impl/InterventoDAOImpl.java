package it.ha137ck.gestoreauto.dao.impl;

import it.ha137ck.gestoreauto.dao.InterventoDAO;
import it.ha137ck.gestoreauto.entity.Intervento;
import it.ha137ck.gestoreauto.util.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class InterventoDAOImpl implements InterventoDAO {

    @Override
    public void inserisciIntervento(Intervento i) throws SQLException {
        String sql = "INSERT INTO Interventi (targa_veicolo, data_intervento, km_al_momento, tipo_intervento, descrizione, costo_totale) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false);
            pstmt.setString(1, i.getTargaVeicolo());
            pstmt.setString(2, Objects.toString(i.getDataIntervento(), null));
            pstmt.setInt(3, i.getKmAlMomento());
            pstmt.setString(4, i.getTipoIntervento());
            pstmt.setString(5, i.getDescrizione());
            pstmt.setDouble(6, i.getCostoTotale());
            pstmt.executeUpdate();
            aggiornaKmVeicolo(conn, i);
            conn.commit();
        }
    }

    // Stessa transazione dell'intervento: se una delle due scritture fallisce, la chiusura senza commit annulla tutto
    private static void aggiornaKmVeicolo(Connection conn, Intervento i) throws SQLException {
        try (PreparedStatement pstmt = conn.prepareStatement(
                "UPDATE Veicoli SET chilometraggio = ? WHERE targa = ? AND chilometraggio < ?")) {
            pstmt.setInt(1, i.getKmAlMomento());
            pstmt.setString(2, i.getTargaVeicolo());
            pstmt.setInt(3, i.getKmAlMomento());
            pstmt.executeUpdate();
        }
    }

    @Override
    public List<Intervento> getInterventiPerTarga(String targa) throws SQLException {
        return leggi("SELECT * FROM Interventi WHERE targa_veicolo = ? ORDER BY data_intervento DESC", targa);
    }

    @Override
    public List<Intervento> getTuttiInterventi() throws SQLException {
        return leggi("SELECT * FROM Interventi ORDER BY data_intervento DESC");
    }

    // Query con zero o più parametri di tipo testo
    private List<Intervento> leggi(String sql, String... parametri) throws SQLException {
        List<Intervento> lista = new ArrayList<>();
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < parametri.length; i++) pstmt.setString(i + 1, parametri[i]);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Intervento(rs.getInt("id_intervento"), rs.getString("targa_veicolo"),
                            DatabaseManager.leggiData(rs, "data_intervento"), rs.getInt("km_al_momento"),
                            rs.getString("tipo_intervento"), rs.getString("descrizione"), rs.getDouble("costo_totale")));
                }
            }
        }
        return lista;
    }

    @Override
    public void aggiornaIntervento(Intervento i) throws SQLException {
        String sql = "UPDATE Interventi SET data_intervento = ?, km_al_momento = ?, tipo_intervento = ?, descrizione = ?, costo_totale = ? WHERE id_intervento = ?";
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            conn.setAutoCommit(false);
            pstmt.setString(1, Objects.toString(i.getDataIntervento(), null));
            pstmt.setInt(2, i.getKmAlMomento());
            pstmt.setString(3, i.getTipoIntervento());
            pstmt.setString(4, i.getDescrizione());
            pstmt.setDouble(5, i.getCostoTotale());
            pstmt.setInt(6, i.getIdIntervento());
            pstmt.executeUpdate();
            aggiornaKmVeicolo(conn, i);
            conn.commit();
        }
    }

    @Override
    public void eliminaIntervento(int idIntervento) throws SQLException {
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM Interventi WHERE id_intervento = ?")) {
            pstmt.setInt(1, idIntervento);
            pstmt.executeUpdate();
        }
    }
}
