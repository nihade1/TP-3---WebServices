package ws;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Web service SOAP (JAX-WS) de la banque.
 *
 * L'annotation @WebService transforme cette classe Java ordinaire en
 * endpoint SOAP : chaque méthode publique annotée @WebMethod devient une
 * opération décrite dans le WSDL.
 */
@WebService(serviceName = "BanqueWS")
public class BanqueService {

    /**
     * Convertit un montant exprimé en euros en dirhams marocains (DH).
     * Le taux de change est fixé ici à 11 DH pour 1 euro.
     */
    @WebMethod(operationName = "ConversionEuroToDH")
    public double conversion(@WebParam(name = "montant") double montant) {
        return montant * 11;
    }

    /**
     * Consulte un compte à partir de son code.
     */
    @WebMethod(operationName = "getCompte")
    public Compte getCompte(@WebParam(name = "code") int code) {
        return new Compte(code, Math.random() * 90000, new Date());
    }

    /**
     * Consulte la liste de tous les comptes.
     */
    @WebMethod(operationName = "listComptes")
    public List<Compte> listComptes() {
        List<Compte> comptes = new ArrayList<>();
        comptes.add(new Compte(1, Math.random() * 90000, new Date()));
        comptes.add(new Compte(2, Math.random() * 90000, new Date()));
        comptes.add(new Compte(3, Math.random() * 90000, new Date()));
        return comptes;
    }
}
