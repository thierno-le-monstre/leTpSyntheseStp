package cal.info.presentation;

import cal.info.metier.GestionChaussette;
import cal.info.modele.Chaussette;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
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
                    try {
                        listerChaussettes(echange);
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                    break;
                case "POST":
                    try {
                        ajouterChaussette(echange);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    break;
                case "PUT":
                    try {
                        modifierChaussette(echange, idChaussette);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    break;
                case "DELETE":
                    try {
                        supprimerChaussette(echange, idChaussette);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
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

    public void ajouterChaussette(HttpExchange echange) throws Exception {
        Chaussette chaussetteRecue = objectMapper.readValue(lireCorps(echange), Chaussette.class);

        System.out.println("La chaussette va être ajoutée");
        Chaussette chaussetteAjoutee = gestionChaussette.ajouter(chaussetteRecue);
        envoyerJson(echange, 201, chaussetteAjoutee);
    }

    public void modifierChaussette(HttpExchange echange, Integer id) throws Exception {
        if (id == null) {
            envoyerErreur(echange, 400, "Identifiant de la chaussette manquant");
            return;
        }
        Chaussette chaussetteRecue = objectMapper.readValue(lireCorps(echange), Chaussette.class);

        System.out.println("La chaussette " + id + " va être modifiée");
        Chaussette chaussetteModifiee = gestionChaussette.modifier(id, chaussetteRecue);

        if (chaussetteModifiee != null)
            envoyerJson(echange, 200, chaussetteModifiee);
        else
            envoyerErreur(echange, 404, "Chaussette introuvable : " + id);
    }

    public void supprimerChaussette(HttpExchange echange, Integer id) throws Exception {
        if (id == null) {
            envoyerErreur(echange, 400, "Identifiant de la chaussette manquant");
            return;
        }

        System.out.println("La chaussette " + id + " va être supprimée");
        if (gestionChaussette.supprimer(id))
            echange.sendResponseHeaders(200, -1); // -1 = réponse sans corps
        else
            envoyerErreur(echange, 404, "Chaussette introuvable : " + id);
    }

    private String lireCorps(HttpExchange echange) throws IOException {
        // 1. On récupère le tuyau d'entrée (les données du client)
        InputStream fluxEntree = echange.getRequestBody();

        // 2. On lit TOUT le contenu du tuyau et on le transforme en texte
        String corpsRecu = new String(fluxEntree.readAllBytes(), StandardCharsets.UTF_8);

        // 3. On ferme le tuyau (bonne pratique)
        fluxEntree.close();

        System.out.println("Données reçues du client : " + corpsRecu);
        return corpsRecu;
    }

    private String lireParametre(String filtre, String nom) {
        if (filtre == null)
            return null;
        for (String parametre : filtre.split("&")) { // "couleur=rose&taille=medium" -> ["couleur=rose", "taille=medium"]
            String[] cleValeur = parametre.split("=");
            if (cleValeur.length == 2 && cleValeur[0].equals(nom))
                return cleValeur[1];
        }
        return null;
    }

    private void envoyerJson(HttpExchange echange, int codeHTTP, Object objet) throws IOException {
        // ÉTAPE 1 : préparer le texte de la réponse
        byte[] octetsReponse = objectMapper.writeValueAsBytes(objet);

        // ÉTAPE 2 : envoyer les en-têtes (code HTTP + la longueur du corps)
        echange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        echange.sendResponseHeaders(codeHTTP, octetsReponse.length);

        // ÉTAPE 3 : écrire le corps dans le tuyau de sortie, puis le fermer
        OutputStream fluxSortie = echange.getResponseBody();
        fluxSortie.write(octetsReponse);
        fluxSortie.close();
    }

    private void envoyerErreur(HttpExchange echange, int codeHTTP, String message) throws IOException {
        System.out.println("erreur");
    }




}
