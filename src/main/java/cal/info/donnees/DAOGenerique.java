package cal.info.donnees;

import java.util.List;

public interface DAOGenerique <T, Tid> {
    List<T> trouverTous() throws Exception;
    T trouverParId(Tid id) throws Exception;
    T sauvegarder(T entite) throws Exception;
    boolean supprimer(Tid id) throws Exception;
    boolean existe (Tid id) throws Exception;
}
