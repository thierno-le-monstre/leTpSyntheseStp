package cal.info.donnees;

import cal.info.modele.Chaussette;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ChaussetteDAO implements IChaussetteDAO{

    public static void initialiserTable(Statement stmt) throws SQLException {
        stmt.execute("""
                CREATE TABLE IF NOT EXISTS Chaussette (
                id INT AUTO_INCREMENT PRIMARY KEY,
                taille VARCHAR(10) NOT NULL,
                couleur VARCHAR(100) NOT NULL,
                tissu VARCHAR(255) NOT NULL,
                prix DOUBLE NOT NULL,
                id_vente INT,
                FOREIGN KEY (id_vente) REFERENCES Vente(id)
                );"""
        );
    }

    static Chaussette makeChaussette(ResultSet rs) throws SQLException {
        Chaussette chaussette = new Chaussette();
        chaussette.setId(rs.getInt("id"));
        chaussette.setTaille(rs.getString("taille"));
        chaussette.setCouleur(rs.getString("couleur"));
        chaussette.setTissu(rs.getString("tissu"));
        chaussette.setPrix(rs.getDouble("prix"));

        return chaussette;
    }

    @Override
    public List<Chaussette> trouverTous() throws SQLException{
        // Toutes les chaussettes
        List<Chaussette> chaussettes = new ArrayList<>();
        String selectSQL = "SELECT * FROM Chaussette";
        try (Connection conn = ConnectionPool.getConnection();
         Statement stmt = conn.createStatement()){
            ResultSet rs = stmt.executeQuery(selectSQL);
            while (rs.next())
                chaussettes.add(makeChaussette(rs));
        }
        return chaussettes;
    }

    @Override
    public Chaussette trouverParId(Integer id) throws Exception {
        String selectSQL = "SELECT * FROM CHAUSSETTE WHERE id=?";

        try(Connection conn = ConnectionPool.getConnection();
            PreparedStatement stmt = conn.prepareStatement(selectSQL)) {

            stmt.setInt(1, id);

            ResultSet rs = stmt.executeQuery();

            if (rs.next())
                return makeChaussette(rs);
        }
        return null;
    }

    @Override
    public Chaussette sauvegarder(Chaussette chaussette) throws Exception {
        if (chaussette.getId() == 0) {

            String insertSQL = "INSERT INTO Chaussette (taille, couleur, tissu, prix) VALUES (?, ?, ?, ?)";
            try (Connection conn = ConnectionPool.getConnection();
                PreparedStatement stmt = conn.prepareStatement(insertSQL, Statement.RETURN_GENERATED_KEYS)) {

                stmt.setString(1, chaussette.getTaille());
                stmt.setString(2, chaussette.getCouleur());
                stmt.setString(3, chaussette.getTissu());
                stmt.setDouble(4, chaussette.getPrix());
                stmt.executeUpdate();

                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next())
                    chaussette.setId(rs.getInt("id"));
            }
        } else {
            // Si la chaussette existe
            String updateSQL = "UPDATE Chaussette SET taille=?, couleur=?, tissu=?, prix=? WHERE id=?";
            try (Connection conn = ConnectionPool.getConnection();
                PreparedStatement stmt = conn.prepareStatement(updateSQL)) {
                stmt.setString(1, chaussette.getTaille());
                stmt.setString(2, chaussette.getCouleur());
                stmt.setString(3, chaussette.getTissu());
                stmt.setDouble(4, chaussette.getPrix());
                stmt.setInt(5, chaussette.getId());

                stmt.executeUpdate();

            }
        }
        return chaussette;
    }

    @Override
    public boolean supprimer(Integer id) throws Exception {
        String deleteSQL = "DELETE FROM Chaussette WHERE id=?";
        try (Connection conn = ConnectionPool.getConnection();
            PreparedStatement stmt = conn.prepareStatement(deleteSQL)){
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean existe(Integer id) throws SQLException {
        String selectSQL = "SELECT 1 FROM Chaussette WHERE id=?";
        try (Connection conn = ConnectionPool.getConnection();
           PreparedStatement stmt = conn.prepareStatement(selectSQL)){
            stmt.setInt(1, id);

            ResultSet rs = stmt.executeQuery();

            return rs.next();
        }
    }
    @Override
    public boolean estVendue(Integer id) throws SQLException {
        String selectSQL = "SELECT 1 FROM Chaussette WHERE id=? AND id_vente IS NOT NULL";
        try (Connection conn = ConnectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(selectSQL)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        }
    }
    @Override
    public List<Chaussette> trouverDisponibles(String couleur, String taille) throws SQLException {
        List<Chaussette> chaussettes = new ArrayList<>();

        String selectSQL = "SELECT * FROM Chaussette WHERE id_vente IS NULL";
        if (couleur != null)
            selectSQL += " AND LOWER(couleur) = LOWER(?)"; // LOWER : la recherche ne tient pas compte des majuscules
        if (taille != null)
            selectSQL += " AND taille = ?";
        selectSQL += " ORDER BY id";

        try (Connection conn = ConnectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(selectSQL)) {
            int position = 1;
            if (couleur != null)
                stmt.setString(position++, couleur);
            if (taille != null)
                stmt.setString(position, taille);

            ResultSet rs = stmt.executeQuery();
            while (rs.next())
                chaussettes.add(makeChaussette(rs));
        }
        return chaussettes;
    }
}