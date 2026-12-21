package cal.info.donnees;

import cal.info.modele.Chaussette;

import java.sql.SQLException;
import java.util.List;

public interface IChaussetteDAO extends DAOGenerique<Chaussette, Integer>{
    List<Chaussette> trouverDisponibles(String c, String t) throws SQLException;
    boolean estVendue(Integer id) throws SQLException;
}
