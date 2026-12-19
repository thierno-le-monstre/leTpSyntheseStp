package cal.info.modele;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

public class Vente {

    private int id = 0; // L'id par défaut (temporaire) est `0`, la DB choisira le vrai id
    private LocalDate date;
    private String client;
    private Set<Chaussette> chaussettes = new LinkedHashSet<>(); // Une paire ne peut pas être 2 fois dans la même vente

    public Vente() {
    }

    public Vente(int id, LocalDate date, String client) {
        this.id = id;
        this.date = date;
        this.client = client;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getClient() {
        return client;
    }

    public void setClient(String client) {
        this.client = client;
    }

    public Set<Chaussette> getChaussettes() {
        return chaussettes;
    }

    public void setChaussettes(Set<Chaussette> chaussettes) {
        // La liste peut être vide, mais jamais null
        if (chaussettes == null)
            this.chaussettes = new LinkedHashSet<>();
        else
            this.chaussettes = chaussettes;
    }

    public void ajouterChaussette(Chaussette chaussette) {
        this.chaussettes.add(chaussette);
    }

    // Le total n'est pas un attribut : il est calculé à partir du prix des chaussettes.
    // Jackson va quand même l'ajouter dans le JSON grâce au getter.
    public double getTotal() {
        double total = 0;
        for (Chaussette chaussette : chaussettes)
            total += chaussette.getPrix();
        return Math.round(total * 100) / 100.0; // arrondi au cent près
    }

    @Override
    public String toString() {
        return '{' +
                "\"id\": " + id +
                ", \"date\": \"" + date + "\"" +
                ", \"client\": \"" + client + "\"" +
                ", \"total\": " + getTotal() +
                ", \"chaussettes\": " + chaussettes +
                '}';
    }
}

