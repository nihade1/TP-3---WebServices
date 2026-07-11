package client;

import client.stub.BanqueService;
import client.stub.BanqueWS;
import client.stub.Compte;

/**
 * Client SOAP Java qui consomme le web service de la banque.
 *
 * Le Stub (classes du package client.stub) est genere automatiquement a
 * partir du WSDL par le plugin jaxws-maven-plugin (equivalent de wsimport).
 *
 * On instancie la fabrique de service (BanqueWS), on recupere le proxy
 * (BanqueService), puis on appelle ses methodes comme s'il s'agissait
 * d'objets locaux : la communication SOAP est totalement transparente.
 */
public class ClientSOAP {
    public static void main(String[] args) {
        // Fabrique de service : par defaut elle lit le WSDL embarque et
        // pointe vers l'adresse declaree dans celui-ci (http://localhost:8090/BanqueWS).
        BanqueWS service = new BanqueWS();
        BanqueService proxy = service.getBanqueServicePort();

        // 1) Conversion Euro -> DH
        double montantEuro = 900;
        double montantDH = proxy.conversionEuroToDH(montantEuro);
        System.out.println("== Conversion Euro -> DH ==");
        System.out.println(montantEuro + " EUR = " + montantDH + " DH");

        // 2) Consulter un compte
        System.out.println();
        System.out.println("== Consultation du compte 4 ==");
        Compte compte = proxy.getCompte(4);
        System.out.println("Code         : " + compte.getCode());
        System.out.println("Solde        : " + compte.getSolde());
        System.out.println("Date creation: " + compte.getDateCreation());

        // 3) Consulter la liste des comptes
        System.out.println();
        System.out.println("== Liste des comptes ==");
        for (Compte c : proxy.listComptes()) {
            System.out.println("Compte " + c.getCode()
                    + " | solde = " + c.getSolde()
                    + " | cree le " + c.getDateCreation());
        }
    }
}
