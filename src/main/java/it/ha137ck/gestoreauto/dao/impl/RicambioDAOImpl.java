package it.ha137ck.gestoreauto.dao.impl;

import it.ha137ck.gestoreauto.dao.RicambioDAO;
import it.ha137ck.gestoreauto.entity.Ricambio;
import it.ha137ck.gestoreauto.util.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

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
            pstmt.setString(6, codificaLink(r.getLinkAcquisto()));
            pstmt.setInt(7, r.isComprato() ? 1 : 0);
            pstmt.executeUpdate();
        }
    }

    @Override
    public List<Ricambio> getRicambiPerTarga(String targa) throws SQLException {
        return leggi("SELECT * FROM Ricambi WHERE targa_veicolo = ? ORDER BY nome_ricambio", targa);
    }

    @Override
    public List<Ricambio> getTuttiRicambi() throws SQLException {
        return leggi("SELECT * FROM Ricambi ORDER BY nome_ricambio");
    }

    // Query con zero o più parametri di tipo testo
    private List<Ricambio> leggi(String sql, String... parametri) throws SQLException {
        List<Ricambio> lista = new ArrayList<>();
        try (Connection conn = DatabaseManager.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < parametri.length; i++) pstmt.setString(i + 1, parametri[i]);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Ricambio(rs.getInt("id_ricambio"), rs.getString("targa_veicolo"), rs.getString("nome_ricambio"),
                            rs.getString("codice_oem"), rs.getString("descrizione"), rs.getDouble("costo"),
                            decodificaLink(rs.getString("link_acquisto")), rs.getInt("comprato") == 1));
                }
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
            pstmt.setString(5, codificaLink(r.getLinkAcquisto()));
            pstmt.setInt(6, r.isComprato() ? 1 : 0);
            pstmt.setInt(7, r.getIdRicambio());
            pstmt.executeUpdate();
        }
    }

    @Override
    public void eliminaRicambio(int id) throws SQLException {
        try (Connection conn = DatabaseManager.connect();
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM Ricambi WHERE id_ricambio = ?")) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    // Virgola come separatore: dentro un URL "%" diventa %25 e "," diventa %2C, così un %2C già presente torna identico
    private static String codificaLink(List<String> link) {
        return link == null ? "" : link.stream().map(l -> l.replace("%", "%25").replace(",", "%2C")).collect(Collectors.joining(","));
    }

    // Lista modificabile (la scheda e il form possono cambiarla)
    private static List<String> decodificaLink(String testo) {
        if (testo == null || testo.isEmpty()) return new ArrayList<>();
        return Arrays.stream(testo.split(","))
                .map(l -> l.replace("%2C", ",").replace("%25", "%"))
                .collect(Collectors.toCollection(ArrayList::new));
    }
}
