package model;

public class Contrainte {

    private double[] coefficients;
    private String operateur;
    private double secondMembre;

    public Contrainte(double[] coefficients,
                      String operateur,
                      double secondMembre) {

        this.coefficients = coefficients;
        this.operateur = operateur;
        this.secondMembre = secondMembre;
    }

    public double[] getCoefficients() {
        return coefficients;
    }

    public void setCoefficients(double[] coefficients) {
        this.coefficients = coefficients;
    }

    public String getOperateur() {
        return operateur;
    }

    public void setOperateur(String operateur) {
        this.operateur = operateur;
    }

    public double getSecondMembre() {
        return secondMembre;
    }

    public void setSecondMembre(double secondMembre) {
        this.secondMembre = secondMembre;
    }

}