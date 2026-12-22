package cal.info.presentation;

import cal.info.metier.GestionVente;
import cal.info.modele.Vente;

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

public class ControleurVente implements HttpHandler {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final GestionVente gestionVente;

    public ControleurVente(GestionVente gestionVente) {
        this.gestionVente = gestionVente;
    }

    @Override
    public void handle(HttpExchange echange) throws IOException {
        try {
            // "/ventes/3" -> ["", "ventes", "3"]
            String[] path = echange.getRequestURI().getPath().split("/");
            Integer idVente = path.length > 2 ? Integer.parseInt(path[2]) : null;

            switch (echange.getRequestMethod()) { // On regarde le TYPE de requête pour savoir quoi faire
                case "GET":
                    if (idVente == null)
                        listerVentes(echange);
                    else
                        trouverVente(echange, idVente);
                    break;
                case "POST":
                    creerVente(echange);
                    break;
                case "PATCH":
                    ajouterChaussettes(echange, idVente);
                    break;
                case "DELETE":
                    annulerVente(echange, idVente);
                    break;
                default:
                    envoyerErreur(echange, 405, "Méthode HTTP non supportée");
                    break;
            }
        } catch (JacksonException e) {
            // Erreur de lecture du JSON reçu
            envoyerErreur(echange, 400, "Format JSON invalide");
        } catch (IllegalArgumentException e) {
            // Erreur de validation (throw early !) ou id qui n'est pas un nombre
            envoyerErreur(echange, 400, e.getMessage());
        } catch (IllegalStateException e) {
            // Une chaussette n'est plus disponible
            envoyerErreur(echange, 409, e.getMessage());
        } catch (SQLException e) {
            // Erreur base de données
            e.getMessage();
        } catch (Exception e) {
            // Erreur inattendue
            System.err.println("Erreur inattendue: " + e.getMessage());
            e.printStackTrace();
            envoyerErreur(echange, 500, "Erreur interne du serveur");
        } finally {
            echange.close();
        }
    }

    // GET /ventes   ou   GET /ventes?from=2026-12-01&to=2026-12-31
    public void listerVentes(HttpExchange echange) throws Exception {
        String filtre = echange.getRequestURI().getQuery();
        List<Vente> ventes;

        if (filtre == null) {
            System.out.println("Les ventes vont être listées");
            ventes = gestionVente.lister();
        } else {
            String debut = lireParametre(filtre, "from");
            String fin = lireParametre(filtre, "to");
            System.out.println("Recherche des ventes entre " + debut + " et " + fin);
            ventes = gestionVente.listerEntre(debut, fin);
        }
        envoyerJson(echange, 200, ventes);
    }

    // GET /ventes/{id}
    public void trouverVente(HttpExchange echange, int id) throws IOException, SQLException {
        System.out.println("On cherche la vente " + id);
        Vente venteTrouvee = gestionVente.trouver(id);

        if (venteTrouvee != null)
            envoyerJson(echange, 200, venteTrouvee);
        else
            envoyerErreur(echange, 404, "Vente introuvable : " + id);
    }

    // POST /ventes
    public void creerVente(HttpExchange echange) throws Exception {
        Vente venteRecue = objectMapper.readValue(lireCorps(echange), Vente.class);

        System.out.println("La vente va être créée");
        Vente venteCreee = gestionVente.creer(venteRecue);
        envoyerJson(echange, 201, venteCreee);
    }

    // PATCH /ventes/{id}   avec le corps   { "chaussettes": [ {"id": 3} ] }
    public void ajouterChaussettes(HttpExchange echange, Integer id) throws Exception {
        if (id == null) {
            envoyerErreur(echange, 400, "Identifiant de la vente manquant");
            return;
        }
        Vente venteRecue = objectMapper.readValue(lireCorps(echange), Vente.class);

        System.out.println("Des chaussettes vont être ajoutées à la vente " + id);
        Vente venteModifiee = gestionVente.ajouterChaussettes(id, venteRecue);

        if (venteModifiee != null)
            envoyerJson(echange, 200, venteModifiee);
        else
            envoyerErreur(echange, 404, "Vente introuvable : " + id);
    }

    // DELETE /ventes/{id}
    public void annulerVente(HttpExchange echange, Integer id) throws Exception {
        if (id == null) {
            envoyerErreur(echange, 400, "Identifiant de la vente manquant");
            return;
        }

        System.out.println("La vente " + id + " va être annulée");
        if (gestionVente.annuler(id))
            echange.sendResponseHeaders(200, -1); // -1 = réponse sans corps
        else
            envoyerErreur(echange, 404, "Vente introuvable : " + id);
    }

    // ===== Méthodes utilitaires =====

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

    /**
     * Retourne la valeur d'un paramètre de l'URL (ex. "2026-12-01" pour from=2026-12-01), ou null s'il est absent.
     */
    private String lireParametre(String filtre, String nom) {
        if (filtre == null)
            return null;
        for (String parametre : filtre.split("&")) {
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
        System.out.println("erreur, une grosse erreur");
    }

}

