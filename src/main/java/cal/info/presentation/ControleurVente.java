package cal.info.presentation;

import cal.info.metier.GestionVente;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class ControleurVente implements HttpHandler {
    private final GestionVente gestionVente;

    public ControleurVente(GestionVente gestionVente){
        this.gestionVente = gestionVente;
    }

    @Override
    public void handle(HttpExchange echange){

    }
}
