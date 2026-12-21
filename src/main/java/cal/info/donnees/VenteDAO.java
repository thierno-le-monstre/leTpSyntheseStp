package cal.info.donnees;

import cal.info.modele.Chaussette;
import cal.info.modele.Vente;


import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VenteDAO implements IVenteDAO{
    public static void initialiserTable(Statement stmt) throws SQLException {
        stmt.execute("""
                    CREATE TABLE IF NOT EXISTS Vente (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    date_vente DATE NOT NULL,
                    client VARCHAR(255) NOT NULL    
                    );"""
        );
    }

    static Vente makeVente(ResultSet rs) throws SQLException {
        Vente vente = new Vente();
        vente.setId(rs.getInt("id"));
        vente.setId(rs.getInt("id"));
        vente.setDate(rs.getObject("date_vente", LocalDate.class));
        vente.setClient(rs.getString("client"));
        return vente;
    }
    @Override
    public List<Chaussette> chargerChaussettes(Connection conn, int idVente) throws SQLException {
        List<Chaussette> chaussettes = new ArrayList<>();
        String selectSQL = "SELECT * FROM Chaussette WHERE id_vente=? ORDER BY id";
        try (PreparedStatement stmt = conn.prepareStatement(selectSQL)) {
            stmt.setInt(1, idVente);
            ResultSet rs = stmt.executeQuery();
            while (rs.next())
                chaussettes.add(ChaussetteDAO.makeChaussette(rs));
        }
        return chaussettes;
    }

    @Override
    public List<Vente> trouverEntre(LocalDate debut, LocalDate fin) throws SQLException {
        List<Vente> ventes = new ArrayList<>();
        String selectSQL = "SELECT * FROM Vente WHERE date_vente BETWEEN ? AND ? ORDER BY date_vente, id";
        try (Connection conn = ConnectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(selectSQL)) {
            stmt.setObject(1, debut);
            stmt.setObject(2, fin);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Vente vente = makeVente(rs);
                vente.getChaussettes().addAll(chargerChaussettes(conn, vente.getId()));
                ventes.add(vente);
            }
        }
        return ventes;
    }

    @Override
    public List<Vente> trouverTous() throws Exception {
        List<Vente> ventes = new ArrayList<>();
        String selectSQL = "SELECT * FROM Vente ORDER BY date_vente, id";
        try (java.sql.Connection conn = ConnectionPool.getConnection();
             Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(selectSQL);
            while (rs.next()) {
                Vente vente = makeVente(rs);
                // Il faut aussi remplir la liste des chaussettes de la vente:
                vente.getChaussettes().addAll(chargerChaussettes(conn, vente.getId()));
                ventes.add(vente);
            }
        }
        return ventes;
    }

    @Override
    public Vente trouverParId(Integer id) throws SQLException {
        String selectSQL = "SELECT * FROM Vente WHERE id=?";
        try (Connection conn = ConnectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(selectSQL)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Vente vente = makeVente(rs);
                vente.getChaussettes().addAll(chargerChaussettes(conn, id));
                return vente;
            }
        }
        return null;
    }

    @Override
    public Vente sauvegarder(Vente vente) throws SQLException {
        try (Connection conn = ConnectionPool.getConnection()) {
            conn.setAutoCommit(false); // Les changements ne sont pas enregistrés tant qu'on n'appelle pas commit()
            try {
                if (vente.getId() == 0) {
                    String insertSQL = "INSERT INTO Vente (date_vente, client) VALUES (?, ?)";
                    try (PreparedStatement stmt = conn.prepareStatement(insertSQL, Statement.RETURN_GENERATED_KEYS)) {
                        stmt.setObject(1, vente.getDate());
                        stmt.setString(2, vente.getClient());
                        stmt.executeUpdate();

                        // On ajoute l'id généré par la DB dans l'objet vente
                        ResultSet rs = stmt.getGeneratedKeys();
                        if (rs.next())
                            vente.setId(rs.getInt("id"));
                    }
                } else {
                    String updateSQL = "UPDATE Vente SET client=? WHERE id=?";
                    try (PreparedStatement stmt = conn.prepareStatement(updateSQL)) {
                        stmt.setString(1, vente.getClient());
                        stmt.setInt(2, vente.getId());
                        stmt.executeUpdate();
                    }
                }

                // On associe chaque chaussette à la vente,
                // seulement si elle est disponible (ou déjà dans CETTE vente)
                String updateChaussetteSQL = "UPDATE Chaussette SET id_vente=? "
                        + "WHERE id=? AND (id_vente IS NULL OR id_vente=?)";
                try (PreparedStatement stmt = conn.prepareStatement(updateChaussetteSQL)) {
                    for (Chaussette chaussette : vente.getChaussettes()) {
                        stmt.setInt(1, vente.getId());
                        stmt.setInt(2, chaussette.getId());
                        stmt.setInt(3, vente.getId());
                        if (stmt.executeUpdate() == 0)
                            throw new IllegalStateException("La chaussette " + chaussette.getId() + " n'est plus disponible");
                    }
                }

                conn.commit(); // Tout a fonctionné : on enregistre les changements
            } catch (SQLException | IllegalStateException e) {
                conn.rollback(); // Un problème : on annule TOUS les changements depuis setAutoCommit(false)
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
        return vente;
    }

    @Override
    public boolean supprimer(Integer id) throws Exception {
        String libererChaussettes = "UPDATE Chaussette SET id_vente=NULL WHERE id_vente=?";
        String deleteVente = "DELETE FROM Vente WHERE id=?";
        try (Connection conn = ConnectionPool.getConnection();
             PreparedStatement stmtLiberer = conn.prepareStatement(libererChaussettes);
             PreparedStatement stmtDelete = conn.prepareStatement(deleteVente)) {
            stmtLiberer.setInt(1, id);
            stmtLiberer.executeUpdate();

            // Puis on peut supprimer la vente elle-même (et on retourne true si elle existait)
            stmtDelete.setInt(1, id);
            return stmtDelete.executeUpdate() > 0;
        }
    }

    @Override
    public boolean existe(Integer id) throws Exception {
        String selectSQL = "SELECT 1 FROM Vente WHERE id=?";
        try (Connection conn = ConnectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(selectSQL)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        }
    }
}
