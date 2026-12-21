package cal.info.metier;

import cal.info.donnees.ChaussetteDAO;
import cal.info.modele.Chaussette;

import java.sql.SQLException;
import java.util.List;

public class GestionChaussette {
    private final ChaussetteDAO dao;

    public GestionChaussette(ChaussetteDAO dao){
        this.dao = dao;
    }

    private boolean estVide(String texte) {
        return texte == null || texte.trim().isEmpty();
    }

    private boolean estTailleValide(String taille) {
        return taille.equals("petit") || taille.equals("medium") || taille.equals("grand");
    }

    public List<Chaussette> lister(String couleur, String taille) throws SQLException {
        if (estVide(couleur))
            couleur = null;
        if (estVide(taille))
            taille = null;

        else {
            taille = taille.trim().toLowerCase();
            if (!estTailleValide(taille))
                throw new IllegalArgumentException("La taille n'est pas valide");
        }
        return dao.trouverDisponibles(couleur, taille);
    }

    public Chaussette ajouter(Chaussette chaussette) throws Exception {
        valider(chaussette);
        chaussette.setId(0); // C'est la DB qui choisit l'id
        return dao.sauvegarder(chaussette);
    }

    public Chaussette modifier(int id, Chaussette chaussette) throws Exception {
        valider(chaussette);
        if (!dao.existe(id))
            return null;
        if (dao.estVendue(id))
            throw new IllegalStateException("La chaussette " + id + " est déjà vendue");

        chaussette.setId(id); // L'id ne peut pas être changé : on garde celui de l'URL
        return dao.sauvegarder(chaussette);
    }

    public boolean supprimer(int id) throws Exception {
        if (!dao.existe(id))
            return false;
        if (dao.estVendue(id))
            throw new IllegalStateException("La chaussette " + id + " est déjà vendue");
        return dao.supprimer(id);
    }

    private void valider(Chaussette chaussette) {
        if (chaussette == null)
            throw new IllegalArgumentException("La chaussette est obligatoire");
        if (chaussette.getTaille() == null || !estTailleValide(chaussette.getTaille().trim().toLowerCase()))
            throw new IllegalArgumentException("La taille doit être petit, medium ou grand");
        if (estVide(chaussette.getCouleur()))
            throw new IllegalArgumentException("La couleur ne peut pas être vide");
        if (estVide(chaussette.getTissu()))
            throw new IllegalArgumentException("Le tissu ne peut pas être vide");
        if (chaussette.getPrix() <= 0)
            throw new IllegalArgumentException("Le prix doit être positif : " + chaussette.getPrix());

        // On nettoie les données avant de les enregistrer
        chaussette.setTaille(chaussette.getTaille().trim().toLowerCase());
        chaussette.setCouleur(chaussette.getCouleur().trim());
        chaussette.setTissu(chaussette.getTissu().trim());
    }

}
