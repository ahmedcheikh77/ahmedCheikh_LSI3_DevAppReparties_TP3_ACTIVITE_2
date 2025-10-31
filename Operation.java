package tp3DAR.ACTIVITE_B;

import java.io.Serializable;

public class Operation implements Serializable {
    public double nombre1;
    public double nombre2;
    public char operateur;
    public double resultat;
    public int idClient;
    public int idOperation;
    
    public Operation(double n1, double n2, char op, int idClient) {
        this.nombre1 = n1;
        this.nombre2 = n2;
        this.operateur = op;
        this.idClient = idClient;
    }
    
    public String toString() {
        return nombre1 + " " + operateur + " " + nombre2 + " = " + resultat + " (Client " + idClient + ")";
    }
}