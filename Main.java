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
        // String foncObjectif2 = "2x+3y";

        // String[] contraintes2 = {
        //         "x+y>=4",
        //         "x+2y<=6"
        // };

        String foncObjectif2 = "5x+4y";

        // String[] contraintes2 = {
        //     "3x+2y<=12",
        //     "x+2y<=6"
        // };

        String[] contraintes2 = {
            "3x+2y<=12",
            "x+2y<=6",
            "0x+y>=1"   
        };

        // String foncObjectif2 = "2x+y";

        // String[] contraintes2 = {
        // "x+y>=5",
        // "2x+y>=8"
        // };

        // String foncObjectif2 = "x+y";

        // String[] contraintes2 = {
        // "x+y>=10",
        // "2x+y<=5"
        // };

        List<String> variables = s.trouverVariables(foncObjectif2, contraintes2);

        double[] objectif = s.parseFonctionObjectif(foncObjectif2, variables);

        List<Contrainte> listeContraintes = s.parseContraintes(contraintes2, variables);

        // Standardisation
        TableauSimplexe tableau = s.standardiser(variables, listeContraintes);

        // PHASE 1
        s.construirePhase1(tableau);
        // s.afficherTableau(tableau);

        s.canoniserPhase1(tableau);
        // s.afficherTableau(tableau);

        s.resoudreSimplexe(tableau);
        // s.afficherTableau(tableau);

        if (!s.estRealisable(tableau)) {
            System.out.println("Pas de solution réalisable");
            return;
        }

        // PHASE 2
        s.supprimerLignePhase1(tableau);
        s.supprimerArtificielles(tableau);
        s.nettoyerBasePhase2(tableau);
        // s.afficherTableau(tableau);

        // double[] objectifInverse = s.inverserObjectif(objectif);
        s.ajouterLigneObjectif(tableau, objectif);
        // s.afficherTableau(tableau);

        s.canoniserPhase2(tableau);
        // s.afficherTableau(tableau);

        s.resoudreSimplexe(tableau);
        s.afficherSolution(tableau);

        MainFrame mf = new MainFrame();
        

    }
}
