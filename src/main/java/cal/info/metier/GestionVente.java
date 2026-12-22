package cal.info.metier;

import cal.info.donnees.ChaussetteDAO;
import cal.info.donnees.VenteDAO;
import cal.info.modele.Chaussette;
import cal.info.modele.Vente;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Set;

public class GestionVente {
    private final VenteDAO venteDAO;
    private final ChaussetteDAO chaussetteDAO;

    public GestionVente(VenteDAO venteDAO, ChaussetteDAO chaussetteDAO) {
        this.venteDAO = venteDAO;
        this.chaussetteDAO = chaussetteDAO;
    }

    public List<Vente> lister() throws Exception {
        return venteDAO.trouverTous();
    }


    public Vente trouver(int id) throws SQLException {
        return venteDAO.trouverParId(id);
    }


    public List<Vente> listerEntre(String dateDebut, String dateFin) throws SQLException {
        if (dateDebut == null || dateFin == null)
            throw new IllegalArgumentException("Les paramètres from et to sont obligatoires");

        LocalDate debut;
        LocalDate fin;
        try {
            debut = LocalDate.parse(dateDebut);
            fin = LocalDate.parse(dateFin);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Les dates doivent être au format AAAA-MM-JJ");
        }

        if (fin.isBefore(debut))
            throw new IllegalArgumentException("La date de fin doit être après ou égale à la date de début");

        return venteDAO.trouverEntre(debut, fin);
    }

    public Vente creer(Vente vente) throws Exception {
        if (vente == null)
            throw new IllegalArgumentException("La vente est obligatoire");
        if (vente.getClient() == null || vente.getClient().trim().isEmpty())
            throw new IllegalArgumentException("Le client ne peut pas être vide");

        Set<Chaussette> chaussettesRecues = vente.getChaussettes();
        verifierChaussettes(chaussettesRecues);

        Vente nouvelleVente = new Vente(0, LocalDate.now(), vente.getClient().trim());
        for (Chaussette chaussette : chaussettesRecues)
            nouvelleVente.ajouterChaussette(chaussetteDAO.trouverParId(chaussette.getId()));

        nouvelleVente = venteDAO.sauvegarder(nouvelleVente);
        return venteDAO.trouverParId(nouvelleVente.getId());
    }


    public Vente ajouterChaussettes(int idVente, Vente venteRecue) throws Exception {
        Vente vente = venteDAO.trouverParId(idVente);
        if (vente == null)
            return null;
        if (venteRecue == null)
            throw new IllegalArgumentException("La liste des chaussettes est obligatoire");

        Set<Chaussette> chaussettesRecues = venteRecue.getChaussettes();
        verifierChaussettes(chaussettesRecues);

        for (Chaussette chaussette : chaussettesRecues)
            vente.ajouterChaussette(chaussetteDAO.trouverParId(chaussette.getId()));

        venteDAO.sauvegarder(vente);
        return venteDAO.trouverParId(idVente);
    }


    public boolean annuler(int id) throws Exception {
        return venteDAO.supprimer(id);
    }


    private void verifierChaussettes(Set<Chaussette> chaussettes) throws SQLException {
        if (chaussettes.isEmpty())
            throw new IllegalArgumentException("Il faut au moins une chaussette");

        for (Chaussette chaussette : chaussettes) {
            int id = chaussette.getId();
            if (!chaussetteDAO.existe(id))
                throw new IllegalArgumentException("La chaussette " + id + " n'existe pas");
            if (chaussetteDAO.estVendue(id))
                throw new IllegalStateException("La chaussette " + id + " n'est plus disponible");
        }
    }
}

