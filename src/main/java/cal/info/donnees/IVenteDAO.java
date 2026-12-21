package cal.info.donnees;

import cal.info.modele.Chaussette;
import cal.info.modele.Vente;


import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface IVenteDAO extends DAOGenerique<Vente, Integer> {
    List<Chaussette> chargerChaussettes (Connection conn, int idVente) throws SQLException;
    List<Vente> trouverEntre(LocalDate debut, LocalDate fin) throws SQLException;
}
