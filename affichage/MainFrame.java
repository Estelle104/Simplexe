package affichage;

import javax.swing.JFrame;
import java.awt.BorderLayout;

public class MainFrame extends JFrame {
    private InsertPanel insertPanel;
    
    public MainFrame (){
        super("Simplexe - ETU004185");

        this.setSize(800,600);
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);

        this.setLayout(new BorderLayout());

        insertPanel = new InsertPanel();
        this.add(insertPanel, BorderLayout.CENTER);

        this.setVisible(true);
    }
}
