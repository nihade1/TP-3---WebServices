package ws;

import jakarta.xml.ws.Endpoint;

/**
 * Déploiement du web service avec le serveur JAX-WS intégré.
 *
 * Endpoint.publish démarre un petit serveur HTTP (fourni par la JVM) et
 * publie le web service à l'URL indiquée. Le WSDL devient alors consultable
 * dans un navigateur à l'adresse : http://localhost:8090/BanqueWS?wsdl
 */
public class ServerJWS {
    public static void main(String[] args) {
        String url = "http://0.0.0.0:8090/BanqueWS";
        Endpoint.publish(url, new BanqueService());
        System.out.println("Web service déployé sur : " + url);
        System.out.println("WSDL disponible sur      : " + url + "?wsdl");
    }
}
