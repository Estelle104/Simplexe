package affichage;

import javax.swing.JFrame;
import java.awt.FlowLayout;

public class MainFrame extends JFrame {
    public MainFrame (){
        super("Simplexe - ETU004185");

        this.setSize(600,400);
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);

        this.setLayout(new FlowLayout());
        this.setVisible(true);
    }
}
