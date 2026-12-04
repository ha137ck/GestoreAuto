package it.ha137ck.gestoreauto.dao.impl;

import it.ha137ck.gestoreauto.dao.VeicoloDAO;
import it.ha137ck.gestoreauto.entity.Veicolo;
import it.ha137ck.gestoreauto.util.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VeicoloDAOImpl implements VeicoloDAO {

    @Override
    public void inserisciVeicolo(Veicolo veicolo) throws SQLException {
        String sql = "INSERT INTO Veicoli (targa, marca_modello, anno_immatricolazione, alimentazione, chilometraggio, telaio_vin, misura_pneumatici) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, veicolo.getTarga());
            pstmt.setString(2, veicolo.getMarcaModello());
            pstmt.setObject(3, veicolo.getAnnoImmatricolazione());
            pstmt.setString(4, veicolo.getAlimentazione());
            pstmt.setInt(5, veicolo.getChilometraggio());
            pstmt.setString(6, veicolo.getTelaioVIN());
            pstmt.setString(7, veicolo.getMisuraPneumatici());
            pstmt.executeUpdate();
        }
    }

    @Override
    public List<Veicolo> getTuttiVeicoli() throws SQLException {
        List<Veicolo> lista = new ArrayList<>();
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM Veicoli");
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) lista.add(daRiga(rs));
        }
        return lista;
    }

    @Override
    public Veicolo getVeicoloPerTarga(String targa) throws SQLException {
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM Veicoli WHERE targa = ?")) {
            pstmt.setString(1, targa);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? daRiga(rs) : null;
            }
        }
    }

    @Override
    public void aggiornaVeicolo(Veicolo veicolo) throws SQLException {
        String sql = "UPDATE Veicoli SET marca_modello = ?, anno_immatricolazione = ?, alimentazione = ?, " +
                "chilometraggio = ?, telaio_vin = ?, misura_pneumatici = ? WHERE targa = ?";
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, veicolo.getMarcaModello());
            pstmt.setObject(2, veicolo.getAnnoImmatricolazione());
            pstmt.setString(3, veicolo.getAlimentazione());
            pstmt.setInt(4, veicolo.getChilometraggio());
            pstmt.setString(5, veicolo.getTelaioVIN());
            pstmt.setString(6, veicolo.getMisuraPneumatici());
            pstmt.setString(7, veicolo.getTarga());
            pstmt.executeUpdate();
        }
    }

    @Override
    public void eliminaVeicolo(String targa) throws SQLException {
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM Veicoli WHERE targa = ?")) {
            pstmt.setString(1, targa);
            pstmt.executeUpdate();
        }
    }

    @Override
    public String getNote(String targa) throws SQLException {
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement("SELECT note FROM Veicoli WHERE targa = ?")) {
            pstmt.setString(1, targa);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? rs.getString("note") : null;
            }
        }
    }

    @Override
    public void salvaNote(String targa, String note) throws SQLException {
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement("UPDATE Veicoli SET note = ? WHERE targa = ?")) {
            pstmt.setString(1, note);
            pstmt.setString(2, targa);
            pstmt.executeUpdate();
        }
    }

    private static Veicolo daRiga(ResultSet rs) throws SQLException {
        // rs.getInt darebbe 0 per NULL
        int anno = rs.getInt("anno_immatricolazione");
        Integer annoONull = rs.wasNull() ? null : anno;
        return new Veicolo(rs.getString("targa"), rs.getString("marca_modello"), annoONull, rs.getString("alimentazione"),
                rs.getInt("chilometraggio"), rs.getString("telaio_vin"), rs.getString("misura_pneumatici"));
    }
}
