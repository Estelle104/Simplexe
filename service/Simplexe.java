package service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import model.Contrainte;
import model.TableauSimplexe;

public class Simplexe {
    public List<String> trouverVariables(String fonctionObjectif,
            String[] contraintes) {

        Set<String> variables = new LinkedHashSet<>();

        extraireVariables(fonctionObjectif, variables);

        for (String contrainte : contraintes) {
            extraireVariables(contrainte, variables);
        }

        return new ArrayList<>(variables);
    }

    private void extraireVariables(String expression,
            Set<String> variables) {

        Pattern p = Pattern.compile("[a-zA-Z]+");
        Matcher m = p.matcher(expression);

        while (m.find()) {
            String var = m.group();

            if (!var.equalsIgnoreCase("Z")) {
                variables.add(var);
            }
        }
    }

    public double[] parseExpression(String expression,
            List<String> variables) {

        double[] coeffs = new double[variables.size()];

        expression = expression.replace(" ", "");
        expression = expression.replace("-", "+-");

        String[] termes = expression.split("\\+");

        for (String terme : termes) {

            if (terme.isBlank()) {
                continue;
            }

            Matcher m = Pattern.compile("([+-]?\\d*\\.?\\d*)([a-zA-Z]+)")
                    .matcher(terme);

            if (!m.matches()) {
                continue;
            }

            String coeffStr = m.group(1);
            String variable = m.group(2);

            double coeff;

            if (coeffStr.isEmpty() || coeffStr.equals("+")) {
                coeff = 1;
            } else if (coeffStr.equals("-")) {
                coeff = -1;
            } else {
                coeff = Double.parseDouble(coeffStr);
            }

            int index = variables.indexOf(variable);

            coeffs[index] = coeff;
        }

        return coeffs;
    }

    public double[] parseFonctionObjectif(String fonctionObjectif,
            List<String> variables) {

        return parseExpression(fonctionObjectif, variables);
    }

    public List<Contrainte> parseContraintes(
            String[] contraintes,
            List<String> variables) {

        List<Contrainte> resultat = new ArrayList<>();

        for (String c : contraintes) {

            String operateur;

            if (c.contains("<="))
                operateur = "<=";
            else if (c.contains(">="))
                operateur = ">=";
            else
                operateur = "=";

            String[] parties = c.split("<=|>=|=");

            String gauche = parties[0];
            String droite = parties[1];

            double[] coeffs = parseExpression(gauche, variables);

            double b = Double.parseDouble(droite.trim());

            resultat.add(
                    new Contrainte(
                            coeffs,
                            operateur,
                            b));
        }

        return resultat;
    }

    public TableauSimplexe standardiser(List<String> variablesDecision, List<Contrainte> contraintes) {
        int nbSlack = 0;
        int nbArtificielle = 0;

        // Comptage
        for (Contrainte c : contraintes) {
            switch (c.getOperateur()) {
                case "<=":
                    nbSlack++;
                    break;

                case ">=":
                    nbSlack++;
                    nbArtificielle++;
                    break;

                case "=":
                    nbArtificielle++;
                    break;
            }
        }

        // Variables finales
        List<String> variables = new ArrayList<>(variablesDecision);

        for (int i = 1; i <= nbSlack; i++) {
            variables.add("s" + i);
        }

        for (int i = 1; i <= nbArtificielle; i++) {
            variables.add("a" + i);
        }

        int nbLignes = contraintes.size();
        int nbColonnes = variables.size() + 1; // + 2e membre

        double[][] tableau = new double[nbLignes][nbColonnes];
        List<String> base = new ArrayList<>();

        int slackCourant = 1;
        int artificielleCourante = 1;

        for (int i = 0; i < contraintes.size(); i++) {
            Contrainte c = contraintes.get(i);

            // Variables de décision
            for (int j = 0; j < variablesDecision.size(); j++) {
                tableau[i][j] = c.getCoefficients()[j];
            }

            // Variable d'écart / excès / artificielle
            switch (c.getOperateur()) {
                case "<=":
                    int colS = variables.indexOf("s" + slackCourant);

                    tableau[i][colS] = 1;
                    base.add("s" + slackCourant);
                    slackCourant++;

                    break;

                case ">=":
                    int colExc = variables.indexOf("s" + slackCourant);

                    tableau[i][colExc] = -1;

                    int colArt = variables.indexOf("a" + artificielleCourante);

                    tableau[i][colArt] = 1;
                    base.add("a" + artificielleCourante);
                    slackCourant++;
                    artificielleCourante++;

                    break;

                case "=":
                    int colA = variables.indexOf("a" + artificielleCourante);

                    tableau[i][colA] = 1;
                    base.add("a" + artificielleCourante);
                    artificielleCourante++;

                    break;
            }
            // Second membre
            tableau[i][nbColonnes - 1] = c.getSecondMembre();
        }

        return new TableauSimplexe(tableau, variables, base);
    }

    // public void ajouterLigneObjectif(TableauSimplexe t, double[] objectif) {

    // double[][] ancienne = t.getMatrice();

    // int lignes = ancienne.length;
    // int colonnes = ancienne[0].length;

    // double[][] nouvelle = new double[lignes + 1][colonnes];

    // for (int i = 0; i < lignes; i++) {
    // System.arraycopy(ancienne[i], 0, nouvelle[i], 0, colonnes);
    // }

    // for (int j = 0; j < objectif.length; j++) {
    // nouvelle[lignes][j] = objectif[j];
    // }

    // t.setMatrice(nouvelle);
    // }

    public void ajouterLigneObjectif(TableauSimplexe t, double[] objectif) {
        double[][] ancienne = t.getMatrice();
        int lignes = ancienne.length;
        int colonnes = ancienne[0].length;

        double[][] nouvelle = new double[lignes + 1][];
        System.arraycopy(ancienne, 0, nouvelle, 0, lignes);

        nouvelle[lignes] = new double[colonnes];

        int tailleCopie = Math.min(objectif.length, colonnes);
        System.arraycopy(objectif, 0, nouvelle[lignes], 0, tailleCopie);

        t.setMatrice(nouvelle);
    }

    public boolean estOptimal(TableauSimplexe t) {
        double[][] m = t.getMatrice();

        int ligneZ = m.length - 1;
        int derniereColonne = m[0].length - 1;

        for (int j = 0; j < derniereColonne; j++) {
            if (m[ligneZ][j] > 0) {
                return false;
            }
        }
        return true;
    }

    // public int trouverColonneEntrante(TableauSimplexe t) {
    // double[][] m = t.getMatrice();

    // int ligneZ = m.length - 1;
    // int lastCol = m[0].length - 1;

    // double max = 0;
    // int colonne = -1;

    // for (int j = 0; j < lastCol; j++) {
    // if (m[ligneZ][j] > max) {
    // max = m[ligneZ][j];
    // colonne = j;
    // }
    // }
    // return colonne;
    // }

    public int trouverColonneEntrante(TableauSimplexe t) {

        double[][] m = t.getMatrice();
        int ligneZ = m.length - 1;
        int lastCol = m[0].length - 1;

        int colonne = -1;
        double max = 0;

        for (int j = 0; j < lastCol; j++) {

            double val = m[ligneZ][j];

            if (val > max + 1e-9) { // tolérance numérique
                max = val;
                colonne = j;
            }
        }

        return (max > 1e-9) ? colonne : -1;
    }

    public int trouverLigneSortante(TableauSimplexe t, int col) {

        double[][] m = t.getMatrice();
        int lastCol = m[0].length - 1;

        double minRatio = Double.POSITIVE_INFINITY;
        int ligne = -1;

        boolean possible = false;

        for (int i = 0; i < m.length - 1; i++) {

            double coeff = m[i][col];

            if (coeff > 1e-9) {
                possible = true;

                double ratio = m[i][lastCol] / coeff;

                if (ratio < minRatio) {
                    minRatio = ratio;
                    ligne = i;
                }
            }
        }

        return possible ? ligne : -1;
    }

    public void pivoter(TableauSimplexe t, int lignePivot, int colonnePivot) {
        double[][] m = t.getMatrice();
        int colonnes = m[0].length;
        double pivot = m[lignePivot][colonnePivot];

        // pivot = 1
        for (int j = 0; j < colonnes; j++) {
            m[lignePivot][j] /= pivot;
        }

        // annuler la colonne p
        for (int i = 0; i < m.length; i++) {
            if (i == lignePivot) {
                continue;
            }

            double facteur = m[i][colonnePivot];

            for (int j = 0; j < colonnes; j++) {
                m[i][j] = m[i][j] - facteur * m[lignePivot][j];
            }
        }
    }

    public void remplacerVariableBase(TableauSimplexe t, int lignePivot, int colonneEntrante) {
        t.getBase().set(lignePivot, t.getVariables().get(colonneEntrante));
    }

    // public void resoudreSimplexe(TableauSimplexe t) {

    // while (!estOptimal(t)) {

    // int colonneEntrante = trouverColonneEntrante(t);

    // if (colonneEntrante == -1) {
    // return; // STOP PROPRE
    // }

    // int ligneSortante = trouverLigneSortante(t, colonneEntrante);

    // if (ligneSortante == -1) {
    // throw new RuntimeException("Probleme illimite");
    // }

    // System.out.println("Colonne entrante : "
    // + t.getVariables().get(colonneEntrante));

    // System.out.println("Ligne sortante : "
    // + t.getBase().get(ligneSortante));

    // pivoter(t, ligneSortante, colonneEntrante);

    // afficherTableau(t);

    // remplacerVariableBase(t, ligneSortante, colonneEntrante);
    // }
    // }

    public void nettoyerBasePhase2(TableauSimplexe t) {

        List<String> nouvelleBase = new ArrayList<>();

        for (String v : t.getBase()) {

            if (!v.startsWith("a")) {
                nouvelleBase.add(v);
            } else {
                nouvelleBase.add(null);
            }
        }
        t.setBase(nouvelleBase);
    }

    public boolean estNonBorne(TableauSimplexe t, int col) {
        double[][] m = t.getMatrice();

        for (int i = 0; i < m.length - 1; i++) {
            if (m[i][col] > 0) {
                return false; // pivot possible
            }
        }

        return true; // aucune ligne possible => non borné
    }

    public double[] inverserObjectif(double[] objectif) {
        double[] inverse = new double[objectif.length];
        for (int i = 0; i < objectif.length; i++) {
            inverse[i] = -objectif[i];
        }
        return inverse;
    }

    public void supprimerLignePhase1(TableauSimplexe t) {
        double[][] ancienne = t.getMatrice();
        int nbLignes = ancienne.length - 1; // retire la dernière ligne (ligne W)
        double[][] nouvelle = new double[nbLignes][];
        System.arraycopy(ancienne, 0, nouvelle, 0, nbLignes);
        t.setMatrice(nouvelle);
    }

    public void resoudreSimplexe(TableauSimplexe t) {

        while (true) {

            int colonneEntrante = trouverColonneEntrante(t);

            if (colonneEntrante == -1) {
                System.out.println("OPTIMUM ATTEINT");
                return; // STOP TOTAL
            }

            if (estNonBorne(t, colonneEntrante)) {
                System.out.println("!! PROBLÈME NON BORNÉ !!");
                return;
            }
            int ligneSortante = trouverLigneSortante(t, colonneEntrante);

            if (ligneSortante == -1) {
                System.out.println("CAS DÉGÉNÉRÉ (pas non borné)");
                return;
            }

            System.out.println("Colonne entrante : " + t.getVariables().get(colonneEntrante));
            System.out.println("Ligne sortante : " + t.getBase().get(ligneSortante));

            pivoter(t, ligneSortante, colonneEntrante);
            remplacerVariableBase(t, ligneSortante, colonneEntrante);
        }
    }

    public void afficherSolution(TableauSimplexe t) {

        int colonneB = t.getMatrice()[0].length - 1;

        for (String variable : t.getVariables()) {
            double valeur = 0;

            int ligne = t.getBase().indexOf(variable);

            if (ligne != -1) {
                valeur = t.getMatrice()[ligne][colonneB];
            }

            System.out.println(variable + " = " + valeur);
        }
        double z = t.getMatrice()[t.getMatrice().length - 1][colonneB];
        System.out.println("Z = " + (-z));
    }

    // --------------------------------
    // 2 phase

    public int trouverColonneEntrante2(TableauSimplexe t) {

        double[][] m = t.getMatrice();

        int ligneZ = m.length - 1;
        int lastCol = m[0].length - 1;

        double max = 0;
        int colonne = -1;

        for (int j = 0; j < lastCol; j++) {

            String variable = t.getVariables().get(j);

            if (variable.startsWith("a")) {
                continue;
            }

            if (m[ligneZ][j] > max) {
                max = m[ligneZ][j];
                colonne = j;
            }
        }

        return colonne;
    }

    public void construirePhase1(TableauSimplexe t) {

        double[][] ancienne = t.getMatrice();

        int lignes = ancienne.length;
        int colonnes = ancienne[0].length;

        double[][] nouvelle = new double[lignes + 1][colonnes];

        for (int i = 0; i < lignes; i++) {
            System.arraycopy(ancienne[i], 0, nouvelle[i], 0, colonnes);
        }

        int ligneW = lignes;

        for (int j = 0; j < t.getVariables().size(); j++) {
            String variable = t.getVariables().get(j);

            if (variable.startsWith("a")) {
                nouvelle[ligneW][j] = -1;
            }
        }
        t.setMatrice(nouvelle);
    }

    public void canoniserPhase1(TableauSimplexe t) {
        double[][] m = t.getMatrice();
        int ligneW = m.length - 1;

        for (int i = 0; i < t.getBase().size(); i++) {
            String base = t.getBase().get(i);

            if (base.startsWith("a")) {
                for (int j = 0; j < m[0].length; j++) {
                    m[ligneW][j] += m[i][j];
                }
            }
        }
    }

    public boolean estRealisable(TableauSimplexe t) {
        double[][] m = t.getMatrice();

        double w = m[m.length - 1][m[0].length - 1];

        return Math.abs(w) < 0.00001;
    }

    public void supprimerArtificielles(TableauSimplexe t) {
        List<Integer> colonnes = new ArrayList<>();

        for (int j = 0; j < t.getVariables().size(); j++) {
            if (!t.getVariables().get(j).startsWith("a")) {
                colonnes.add(j);
            }
        }

        double[][] ancienne = t.getMatrice();
        int nbContraintes = t.getBase().size();

        double[][] nouvelle = new double[nbContraintes][colonnes.size() + 1];

        for (int i = 0; i < nbContraintes; i++) {
            int k = 0;

            for (Integer col : colonnes) {
                nouvelle[i][k++] = ancienne[i][col];
            }
            nouvelle[i][k] = ancienne[i][ancienne[0].length - 1];
        }

        List<String> vars = new ArrayList<>();

        for (String v : t.getVariables()) {
            if (!v.startsWith("a")) {
                vars.add(v);
            }
        }

        t.setVariables(vars);
        t.setMatrice(nouvelle);
    }

    // public void construirePhase2(TableauSimplexe t, double[] objectif) {
    // double[][] m = t.getMatrice();

    // int ligneZ = m.length - 1;

    // for (int j = 0; j < m[0].length; j++) {
    // m[ligneZ][j] = 0;
    // }

    // for (int j = 0; j < objectif.length; j++) {
    // m[ligneZ][j] = objectif[j];
    // }
    // }

    public void canoniserPhase2(TableauSimplexe t) {
        double[][] m = t.getMatrice();
        int ligneZ = m.length - 1;

        for (int i = 0; i < t.getBase().size(); i++) {
            String variable = t.getBase().get(i);
            int colonne = t.getVariables().indexOf(variable);

            if (colonne >= 0) {
                double coeff = m[ligneZ][colonne];

                for (int j = 0; j < m[0].length; j++) {
                    m[ligneZ][j] -= coeff * m[i][j];
                }
            }
        }
    }

    public void afficherTableau(TableauSimplexe t) {
        System.out.println();

        for (String v : t.getVariables()) {
            System.out.printf("%10s", v);
        }

        System.out.printf("%10s", "B");
        System.out.println();

        for (double[] ligne : t.getMatrice()) {
            for (double valeur : ligne) {
                System.out.printf("%10.2f", valeur);
            }
            System.out.println();
        }
        System.out.println();
    }

}