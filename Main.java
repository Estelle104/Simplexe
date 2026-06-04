import java.util.ArrayList;
import java.util.List;

import affichage.MainFrame;
import model.Contrainte;
import model.TableauSimplexe;
import service.Simplexe;

public class Main {
    public static void main(String[] args) {
        Simplexe s = new Simplexe();

        // String foncObjective = "5x+4y";

        // String[] contraintes = {
        //     "3x+2y<=12",
        //     "x+2y<=6",
        //     "0x+y<=1",
        //     "x+0y<=3"    
        // };

        // List<String> variable = s.trouverVariables(foncObjective, contraintes);

        // System.out.println("Variables : " + variable);

        // double[] coeffOjectif = s.parseFonctionObjectif(foncObjective, variable);

        // List<Contrainte> listContrainte = s.parseContraintes(contraintes, variable);

        // System.out.println("Fonction Objectif : " + coeffOjectif[1]);
        // System.out.println("----------------");
        // System.out.println("Coefficients de contraintes: ");
        // for (Contrainte c : listContrainte) {
        // System.out.println(c.getCoefficients()[1]);
        // }

        // TableauSimplexe ts = s.standardiser(variable, listContrainte);
        // System.out.println("----------------");
        // System.out.println("Tableau Simplexe : ");
        // for (int i = 0; i < ts.getMatrice().length; i++) {
        // for (int j = 0; j < ts.getMatrice()[0].length; j++) {
        // System.out.print(ts.getMatrice()[i][j] + " | ");
        // }
        // System.out.println();
        // }

        // s.ajouterLigneObjectif(ts, coeffOjectif);
        // System.out.println("----------------");
        // System.out.println("Tableau Simplexe avec la ligne objectif : ");
        // for (int i = 0; i < ts.getMatrice().length; i++) {
        // for (int j = 0; j < ts.getMatrice()[0].length; j++) {
        // System.out.print(ts.getMatrice()[i][j] + " | ");
        // }
        // System.out.println();
        // }

        // s.resoudreSimplexe(ts);

        // s.afficherSolution(ts);

        // --------- exemple 2 phase

        String foncObjectif2 = "5x+4y";

        String[] contraintes2 = {
            "3x+2y<=12",
            "x+2y<=6",
            "0x+y<=1"   
        };

        // String[] contraintes2 = {
        //     "3x+2y<=12",
        //     "x+2y<=6",
        //     "0x+y<=1",
        //     "x+0y<=3"    
        // };

        List<String> variables = s.trouverVariables(foncObjectif2, contraintes2);

        double[] objectif = s.parseFonctionObjectif(foncObjectif2, variables);

        List<Contrainte> listeContraintes = s.parseContraintes(contraintes2, variables);

        // Standardisation
        TableauSimplexe tableau = s.standardiser(variables, listeContraintes);

        // Vérification du type de simplexe (1 ou 2 phases)
        boolean deuxPhases = false;
        for (Contrainte c : listeContraintes) {
            if (c.getOperateur().equals(">=") || c.getOperateur().equals("=")) {
                deuxPhases = true;
                break;
            }
        }

        if (deuxPhases) {
            System.out.println("--- Méthode des Deux Phases ---");
            // PHASE 1
            s.construirePhase1(tableau);
            s.canoniserPhase1(tableau);
            s.resoudreSimplexe(tableau);

            if (!s.estRealisable(tableau)) {
                System.out.println("Pas de solution réalisable");
                return;
            }

            // PHASE 2
            s.supprimerLignePhase1(tableau);
            s.supprimerArtificielles(tableau);
            s.nettoyerBasePhase2(tableau);

            s.ajouterLigneObjectif(tableau, objectif);
            s.canoniserPhase2(tableau);
            s.resoudreSimplexe(tableau);
        } else {
            System.out.println("--- Méthode Simplexe Standard (1 Phase) ---");
            s.ajouterLigneObjectif(tableau, objectif);
            s.resoudreSimplexe(tableau);
        }

        s.afficherSolution(tableau);

        MainFrame mf = new MainFrame();
        

    }
}
