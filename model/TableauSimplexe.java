package model;

import java.util.List;

public class TableauSimplexe {

    private double[][] matrice;

    private List<String> variables;

    private List<String> base;

    public TableauSimplexe(double[][] matrice, List<String> variables, List<String> base) {
        this.matrice = matrice;
        this.variables = variables;
        this.base = base;
    }

    public double[][] getMatrice() {
        return matrice;
    }

    public void setMatrice(double[][] matrice) {
        this.matrice = matrice;
    }

    public List<String> getVariables() {
        return variables;
    }

    public void setVariables(List<String> variables) {
        this.variables = variables;
    }

    public List<String> getBase() {
        return base;
    }

    public void setBase(List<String> base) {
        this.base = base;
    }
}