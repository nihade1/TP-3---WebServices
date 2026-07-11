# Activité pratique N°1 — Web services SOAP / WSDL (JAX-WS)

Projet complet d'un web service SOAP « Banque » développé avec **JAX-WS**,
déployé avec un **serveur JaxWS simple**, puis consommé par un **client SOAP Java**
dont le *stub* est généré à partir du WSDL.

Le web service expose trois opérations :

| Opération | Rôle |
|-----------|------|
| `ConversionEuroToDH(montant)` | Convertit un montant de l'euro en dirhams (DH) |
| `getCompte(code)`             | Consulte un compte à partir de son code |
| `listComptes()`               | Consulte la liste des comptes |

## Prérequis

- **JDK 17+** (le projet a été testé sur JDK 21)
- **Maven 3.6+**

> ℹ️ JAX-WS a été retiré du JDK à partir de Java 11. Ce projet utilise donc
> l'implémentation autonome **Metro / Jakarta XML Web Services** (`jaxws-rt` 4.0.2),
> ajoutée comme dépendance Maven. Les annotations utilisent l'espace de noms
> moderne `jakarta.jws.*` / `jakarta.xml.ws.*` (équivalent des anciennes
> `javax.jws.*` / `javax.xml.ws.*`).

## Structure du projet

```
webservices/
├── pom.xml                         → POM parent (multi-modules)
├── ws-server/                      → Le web service + serveur JaxWS
│   ├── pom.xml
│   └── src/main/java/ws/
│       ├── Compte.java             → JavaBean (code, solde, dateCreation)
│       ├── BanqueService.java      → @WebService : les 3 opérations
│       └── ServerJWS.java          → Endpoint.publish(...) : déploiement
└── ws-client/                      → Le client SOAP
    ├── pom.xml                     → génère le Stub via jaxws-maven-plugin
    ├── src/main/resources/wsdl/
    │   ├── BanqueWS.wsdl            → WSDL sauvegardé depuis le serveur
    │   └── BanqueWS.xsd             → schéma XSD associé
    └── src/main/java/client/
        └── ClientSOAP.java         → consomme le web service
```

---

## 1. Créer le Web service

Le web service est une simple classe Java annotée `@WebService`
(`ws-server/src/main/java/ws/BanqueService.java`). Chaque méthode annotée
`@WebMethod` devient une opération SOAP :

```java
@WebService(serviceName = "BanqueWS")
public class BanqueService {

    @WebMethod(operationName = "ConversionEuroToDH")
    public double conversion(@WebParam(name = "montant") double montant) {
        return montant * 11;            // 1 euro = 11 DH
    }

    @WebMethod(operationName = "getCompte")
    public Compte getCompte(@WebParam(name = "code") int code) { ... }

    @WebMethod(operationName = "listComptes")
    public List<Compte> listComptes() { ... }
}
```

## 2. Déployer le Web service avec un serveur JaxWS simple

Le déploiement se fait avec `Endpoint.publish(...)`
(`ws-server/src/main/java/ws/ServerJWS.java`), qui démarre un petit serveur
HTTP intégré à la JVM :

```java
Endpoint.publish("http://0.0.0.0:8090/BanqueWS", new BanqueService());
```

Pour lancer le serveur :

```bash
cd ws-server
mvn compile
mvn exec:java
```

Sortie attendue :

```
Web service déployé sur : http://0.0.0.0:8090/BanqueWS
WSDL disponible sur      : http://0.0.0.0:8090/BanqueWS?wsdl
```

> Laissez ce terminal ouvert : le serveur doit rester actif pour les
> étapes 3, 4 et 5.

## 3. Consulter et analyser le WSDL dans un navigateur

Ouvrez dans un navigateur :

```
http://localhost:8090/BanqueWS?wsdl
```

Points à observer dans le WSDL :

- `<types>` → importe le schéma XSD (`http://localhost:8090/BanqueWS?xsd=1`)
  qui décrit les types échangés (`compte`, paramètres, réponses).
- `<message>` → les messages d'entrée/sortie de chaque opération.
- `<portType name="BanqueService">` → l'**interface** abstraite : les trois
  opérations `ConversionEuroToDH`, `getCompte`, `listComptes`.
- `<binding>` → le protocole concret : **SOAP over HTTP**, style `document/literal`.
- `<service name="BanqueWS">` → l'adresse concrète du service
  (`<soap:address location="http://localhost:8090/BanqueWS"/>`).

## 4. Tester les opérations avec SoapUI (ou Oxygen)

1. Ouvrez **SoapUI** → *File → New SOAP Project*.
2. **Initial WSDL** : `http://localhost:8090/BanqueWS?wsdl` → *OK*.
3. SoapUI génère une requête d'exemple pour chaque opération. Renseignez les
   paramètres puis cliquez sur ▶ (*Submit*).

Exemple de requête pour `ConversionEuroToDH` :

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:ws="http://ws/">
   <soapenv:Body>
      <ws:ConversionEuroToDH>
         <montant>900</montant>
      </ws:ConversionEuroToDH>
   </soapenv:Body>
</soapenv:Envelope>
```

Réponse :

```xml
<S:Envelope xmlns:S="http://schemas.xmlsoap.org/soap/envelope/">
   <S:Body>
      <ns2:ConversionEuroToDHResponse xmlns:ns2="http://ws/">
         <return>9900.0</return>
      </ns2:ConversionEuroToDHResponse>
   </S:Body>
</S:Envelope>
```

> Astuce (sans SoapUI) : on peut tester en ligne de commande avec `curl` :
>
> ```bash
> curl -X POST "http://localhost:8090/BanqueWS" \
>   -H 'Content-Type: text/xml; charset=utf-8' -H 'SOAPAction: ""' \
>   --data '<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ws="http://ws/"><soapenv:Body><ws:ConversionEuroToDH><montant>900</montant></ws:ConversionEuroToDH></soapenv:Body></soapenv:Envelope>'
> ```

## 5. Créer un client SOAP Java

### a) Générer le Stub à partir du WSDL

Le module `ws-client` génère automatiquement le *stub* (classes proxy) à
partir du WSDL grâce au plugin **`jaxws-maven-plugin`** (équivalent de l'outil
`wsimport`). Les classes sont produites dans
`ws-client/target/generated-sources/wsimport/client/stub/`.

```bash
cd ws-client
mvn generate-sources        # génère le stub à partir de src/main/resources/wsdl/BanqueWS.wsdl
```

> Équivalent en ligne de commande avec l'outil `wsimport` directement sur le
> service en cours d'exécution :
>
> ```bash
> wsimport -keep -p client.stub http://localhost:8090/BanqueWS?wsdl
> ```

### b) Créer le client SOAP

Le client (`ws-client/src/main/java/client/ClientSOAP.java`) utilise le stub
comme s'il s'agissait d'objets locaux :

```java
BanqueWS service = new BanqueWS();                 // fabrique de service
BanqueService proxy = service.getBanqueServicePort();

System.out.println(proxy.conversionEuroToDH(900)); // 9900.0
Compte c = proxy.getCompte(4);
List<Compte> comptes = proxy.listComptes();
```

Pour exécuter le client (le serveur de l'étape 2 doit tourner) :

```bash
cd ws-client
mvn compile
mvn exec:java
```

Sortie attendue :

```
== Conversion Euro -> DH ==
900.0 EUR = 9900.0 DH

== Consultation du compte 4 ==
Code         : 4
Solde        : 11807.14...
Date creation: 2026-07-08T14:49:28.800Z

== Liste des comptes ==
Compte 1 | solde = ... | cree le ...
Compte 2 | solde = ... | cree le ...
Compte 3 | solde = ... | cree le ...
```

---

## Récapitulatif des commandes

```bash
# Terminal 1 — déployer le web service
cd ws-server && mvn compile exec:java

# Navigateur — analyser le WSDL
#   http://localhost:8090/BanqueWS?wsdl

# Terminal 2 — générer le stub puis lancer le client
cd ws-client && mvn compile exec:java
```
