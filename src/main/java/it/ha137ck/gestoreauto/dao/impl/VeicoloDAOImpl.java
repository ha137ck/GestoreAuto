package it.ha137ck.gestoreauto.dao.impl;

import it.ha137ck.gestoreauto.dao.VeicoloDAO;
import it.ha137ck.gestoreauto.util.DatabaseManager;
import it.ha137ck.gestoreauto.entity.Veicolo;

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
            System.out.println("Veicolo " + veicolo.getMarcaModello() + " salvato con successo!");

        }
    }

    @Override
    public List<Veicolo> getTuttiVeicoli() throws SQLException {
        List<Veicolo> listaVeicoli = new ArrayList<>();
        String sql = "SELECT * FROM Veicoli";

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Veicolo v = new Veicolo(
                        rs.getString("targa"),
                        rs.getString("marca_modello"),
                        anno(rs),
                        rs.getString("alimentazione"),
                        rs.getInt("chilometraggio"),
                        rs.getString("telaio_vin"),
                        rs.getString("misura_pneumatici")
                );
                listaVeicoli.add(v);
            }

        }

        return listaVeicoli;
    }

    @Override
    public Veicolo getVeicoloPerTarga(String targa) throws SQLException {
        String sql = "SELECT * FROM Veicoli WHERE targa = ?";
        Veicolo veicoloTrovato = null;

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, targa);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    veicoloTrovato = new Veicolo(
                            rs.getString("targa"),
                            rs.getString("marca_modello"),
                            anno(rs),
                            rs.getString("alimentazione"),
                            rs.getInt("chilometraggio"),
                            rs.getString("telaio_vin"),
                            rs.getString("misura_pneumatici")
                    );
                }
            }
        }
        return veicoloTrovato;
    }

    @Override
    public void aggiornaVeicolo(Veicolo veicolo) throws SQLException {
        // Aggiorniamo tutti i campi usando la targa come riferimento (WHERE targa = ?)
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
            pstmt.setString(7, veicolo.getTarga()); // Questo è per il WHERE!

            int righeModificate = pstmt.executeUpdate();
            if (righeModificate > 0) {
                System.out.println("Veicolo con targa " + veicolo.getTarga() + " aggiornato con successo!");
            }

        }
    }

    @Override
    public void eliminaVeicolo(String targa) throws SQLException {
        String sql = "DELETE FROM Veicoli WHERE targa = ?";

        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, targa);

            int righeEliminate = pstmt.executeUpdate();
            if (righeEliminate > 0) {
                System.out.println("Veicolo con targa " + targa + " eliminato definitivamente.");
            }

        }
    }



    // rs.getInt darebbe 0 per NULL
    private static Integer anno(ResultSet rs) throws SQLException {
        int anno = rs.getInt("anno_immatricolazione");
        return rs.wasNull() ? null : anno;
    }
}
