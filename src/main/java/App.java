import cal.info.donnees.*;
import cal.info.metier.*;
import cal.info.presentation.*;

import com.sun.net.httpserver.HttpServer;

import java.net.InetSocketAddress;
public class App {
    public static void main (String[] args) throws Exception{
        ConnectionPool.initialiserPool();

        ConnectionPool.initialiserTables();

        ChaussetteDAO chaussetteDAO = new ChaussetteDAO();
        VenteDAO venteDAO = new VenteDAO();

        GestionChaussette gestionChaussette = new GestionChaussette(chaussetteDAO);
        GestionVente gestionVente = new GestionVente(venteDAO, chaussetteDAO);

        ControleurChaussette controleurChaussette = new ControleurChaussette(gestionChaussette);
        ControleurVente controleurVente = new ControleurVente(gestionVente);

        HttpServer serveur = HttpServer.create(new InetSocketAddress(8000),0);
         serveur.createContext("/chaussettes", controleurChaussette);
         serveur.createContext("/ventes", controleurVente);

         serveur.setExecutor(null);
         serveur.start();

        System.out.println("siuuuuu");

    }
}
