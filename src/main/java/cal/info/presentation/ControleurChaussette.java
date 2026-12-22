package cal.info.presentation;

import cal.info.metier.GestionChaussette;
import cal.info.modele.Chaussette;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class ControleurChaussette implements HttpHandler {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final GestionChaussette gestionChaussette;

    public ControleurChaussette(GestionChaussette gestionChaussette) {
        this.gestionChaussette = gestionChaussette;
    }

    @Override
    public void handle(HttpExchange echange) throws IOException {
            String[] path = echange.getRequestURI().getPath().split("/");
            Integer idChaussette = path.length > 2 ? Integer.parseInt(path[2]) : null;

            switch (echange.getRequestMethod()) { // On regarde le TYPE de requête pour savoir quoi faire
                case "GET":
                    listerChaussettes(echange);
                    break;
                case "POST":
                    ajouterChaussette(echange);
                    break;
                case "PUT":
                    modifierChaussette(echange, idChaussette);
                    break;
                case "DELETE":
                    supprimerChaussette(echange, idChaussette);
                    break;
                default:
                    envoyerErreur(echange, 405, "Méthode HTTP non supportée");
                    break;
            }
            echange.close();
    }

    public void listerChaussettes(HttpExchange echange) throws IOException, SQLException {
        String filtre = echange.getRequestURI().getQuery();
        String couleur = lireParametre(filtre, "couleur");
        String taille = lireParametre(filtre, "taille");

        System.out.println("Les chaussettes vont être listées (couleur=" + couleur + ", taille=" + taille + ")");
        List<Chaussette> chaussettes = gestionChaussette.lister(couleur, taille);
        envoyerJson(echange, 200, chaussettes);
    }
}
