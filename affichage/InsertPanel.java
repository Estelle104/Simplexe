package affichage;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.TitledBorder;

import service.Simplexe;
import model.Contrainte;
import model.TableauSimplexe;

public class InsertPanel extends JPanel {
    private JTextField txtObjectif;
    private JTextField txtNbContraintes;
    private JButton btnGenerer;
    
    private JPanel panelContraintes;
    private List<JTextField> champsContraintes;
    
    private JButton btnValider;
    private JTextArea txtResultat;

    public InsertPanel() {
        this.setLayout(new BorderLayout(10, 10));
        this.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        champsContraintes = new ArrayList<>();

        // --- Panel Haut : Objectif et Nb contraintes ---
        JPanel panelHaut = new JPanel(new GridLayout(2, 1, 5, 5));
        
        JPanel pObj = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pObj.add(new JLabel("Fonction objectif (ex: 5x+4y) : "));
        txtObjectif = new JTextField(20);
        pObj.add(txtObjectif);

        JPanel pNb = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pNb.add(new JLabel("Nombre de contraintes : "));
        txtNbContraintes = new JTextField(5);
        pNb.add(txtNbContraintes);
        
        btnGenerer = new JButton("Générer les champs");
        btnGenerer.addActionListener(e -> genererChamps());
        pNb.add(btnGenerer);

        panelHaut.add(pObj);
        panelHaut.add(pNb);

        this.add(panelHaut, BorderLayout.NORTH);

        // --- Panel Centre : Contraintes ---
        panelContraintes = new JPanel();
        panelContraintes.setLayout(new BoxLayout(panelContraintes, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(panelContraintes);
        scroll.setBorder(new TitledBorder("Contraintes (ex: 3x+2y<=12)"));
        this.add(scroll, BorderLayout.CENTER);

        // --- Panel Bas : Validation et Résultat ---
        JPanel panelBas = new JPanel(new BorderLayout(5, 5));
        
        btnValider = new JButton("Valider & Résoudre");
        btnValider.addActionListener(e -> resoudre());
        panelBas.add(btnValider, BorderLayout.NORTH);

        txtResultat = new JTextArea(10, 50);
        txtResultat.setEditable(false);
        JScrollPane scrollRes = new JScrollPane(txtResultat);
        panelBas.add(scrollRes, BorderLayout.CENTER);

        this.add(panelBas, BorderLayout.SOUTH);
    }

    private void genererChamps() {
        panelContraintes.removeAll();
        champsContraintes.clear();
        
        try {
            int nb = Integer.parseInt(txtNbContraintes.getText().trim());
            for (int i = 0; i < nb; i++) {
                JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
                p.add(new JLabel("Contrainte " + (i + 1) + " : "));
                JTextField tf = new JTextField(20);
                champsContraintes.add(tf);
                p.add(tf);
                panelContraintes.add(p);
            }
            panelContraintes.revalidate();
            panelContraintes.repaint();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Veuillez entrer un nombre valide.");
        }
    }

    private void resoudre() {
        try {
            String objectif = txtObjectif.getText().trim();
            if (objectif.isEmpty()) {
                txtResultat.setText("Erreur : Fonction objectif vide.");
                return;
            }

            List<String> listStr = new ArrayList<>();
            for (JTextField tf : champsContraintes) {
                String c = tf.getText().trim();
                if (c.isEmpty()) {
                    txtResultat.setText("Erreur : Une contrainte est vide.");
                    return;
                }
                listStr.add(c);
            }
            String[] arrayContraintes = listStr.toArray(new String[0]);

            Simplexe s = new Simplexe();
            List<String> variables = s.trouverVariables(objectif, arrayContraintes);
            double[] obj = s.parseFonctionObjectif(objectif, variables);
            List<Contrainte> listeContraintes = s.parseContraintes(arrayContraintes, variables);
            TableauSimplexe tableau = s.standardiser(variables, listeContraintes);

            boolean deuxPhases = false;
            for (Contrainte c : listeContraintes) {
                if (c.getOperateur().equals(">=") || c.getOperateur().equals("=")) {
                    deuxPhases = true;
                    break;
                }
            }

            StringBuilder sb = new StringBuilder();

            if (deuxPhases) {
                sb.append(" Méthode des Deux Phases \n");
                s.construirePhase1(tableau);
                s.canoniserPhase1(tableau);
                s.resoudreSimplexe(tableau);

                if (!s.estRealisable(tableau)) {
                    sb.append("Pas de solution réalisable.\n");
                    txtResultat.setText(sb.toString());
                    return;
                }

                s.supprimerLignePhase1(tableau);
                s.supprimerArtificielles(tableau);
                s.nettoyerBasePhase2(tableau);

                s.ajouterLigneObjectif(tableau, obj);
                s.canoniserPhase2(tableau);
                s.resoudreSimplexe(tableau);
            } else {
                sb.append(" Méthode Simplexe Standard (1 Phase) \n");
                s.ajouterLigneObjectif(tableau, obj);
                s.resoudreSimplexe(tableau);
            }

            // Récupérer les résultats
            int colonneB = tableau.getMatrice()[0].length - 1;
            sb.append("\nSolution optimale :\n");
            for (String v : variables) {
                double valeur = 0;
                int ligne = tableau.getBase().indexOf(v);
                if (ligne != -1) {
                    valeur = tableau.getMatrice()[ligne][colonneB];
                }
                if (Math.abs(valeur) < 1e-9) valeur = 0;
                sb.append(v).append(" = ").append(valeur).append("\n");
            }
            double z = tableau.getMatrice()[tableau.getMatrice().length - 1][colonneB];
            if (Math.abs(z) < 1e-9) z = 0;
            sb.append("Z = ").append(-z).append("\n");

            txtResultat.setText(sb.toString());

        } catch (Exception ex) {
            txtResultat.setText("Erreur lors de la résolution :\n" + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
