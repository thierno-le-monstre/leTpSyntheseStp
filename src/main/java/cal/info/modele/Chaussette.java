package cal.info.modele;

public class Chaussette {

    private int id = 0; // L'id par défaut (temporaire) est `0`, la DB choisira le vrai id
    private String taille; // "petit", "medium" ou "grand"
    private String couleur;
    private String tissu;
    private double prix;

    public Chaussette() {
    }

    public Chaussette(String taille, String couleur, String tissu, double prix) {
        this.taille = taille;
        this.couleur = couleur;
        this.tissu = tissu;
        this.prix = prix;
    }

    public Chaussette(int id, String taille, String couleur, String tissu, double prix) {
        this(taille, couleur, tissu, prix);
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTaille() {
        return taille;
    }

    public void setTaille(String taille) {
        this.taille = taille;
    }

    public String getCouleur() {
        return couleur;
    }

    public void setCouleur(String couleur) {
        this.couleur = couleur;
    }

    public String getTissu() {
        return tissu;
    }

    public void setTissu(String tissu) {
        this.tissu = tissu;
    }

    public double getPrix() {
        return prix;
    }

    public void setPrix(double prix) {
        this.prix = prix;
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) return true;

        if (obj == null || getClass() != obj.getClass()) return false;


        Chaussette chaussette = (Chaussette) obj;


        return id == chaussette.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return '{' +
                "\"id\": " + id +
                ", \"taille\": \"" + taille + "\"" +
                ", \"couleur\": \"" + couleur + "\"" +
                ", \"tissu\": \"" + tissu + "\"" +
                ", \"prix\": " + prix +
                '}';
    }
}

