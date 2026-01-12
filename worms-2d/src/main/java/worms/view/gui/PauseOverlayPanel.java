package worms.view.gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.GridBagLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;

// Overlay de pause affiché lors de pression sur Echap.
public class PauseOverlayPanel extends JPanel{

    public PauseOverlayPanel(Runnable onResume, Runnable onMainMenu) {

        setOpaque(false);  // le panneau est transparent (overlay)
        setLayout(new GridBagLayout());  // permet de centrer la boîte au milieu

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));  // éléments empilés verticalement
        box.setBackground(new Color(0, 0, 0, 180));  // fond noir semi-transparent
        box.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));  // marges internes

        // Boutons simples du menu pause
        JButton resume = new JButton("Reprendre");
        JButton menu = new JButton("Menu Principal");
        
        // Actions appelées quand on clique
        resume.addActionListener(e -> onResume.run());
        menu.addActionListener(e -> onMainMenu.run());
        
        // Centre les boutons dans la box
        resume.setAlignmentX(Component.CENTER_ALIGNMENT);
        menu.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Ajout des boutons + petits espaces verticaux
        box.add(resume);
        box.add(Box.createVerticalStrut(10));
        box.add(menu);
        
        
        add(box);  // la box est centrée grâce au GridBagLayout
        setVisible(false);  // panel masqué par défaut, affiché seulement quand le jeu est en pause
        
    }
    
}
