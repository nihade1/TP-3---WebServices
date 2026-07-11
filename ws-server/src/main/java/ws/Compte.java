package ws;

import java.util.Date;

/**
 * Représente un compte bancaire.
 * Il s'agit d'un simple JavaBean : JAXB se charge de le sérialiser
 * automatiquement en XML lorsqu'il est renvoyé par une opération du web service.
 */
public class Compte {
    private int code;
    private double solde;
    private Date dateCreation;

    public Compte() {
    }

    public Compte(int code, double solde, Date dateCreation) {
        this.code = code;
        this.solde = solde;
        this.dateCreation = dateCreation;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public double getSolde() {
        return solde;
    }

    public void setSolde(double solde) {
        this.solde = solde;
    }

    public Date getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(Date dateCreation) {
        this.dateCreation = dateCreation;
    }
}
