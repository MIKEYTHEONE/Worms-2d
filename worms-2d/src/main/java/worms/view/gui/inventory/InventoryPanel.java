package worms.view.gui.inventory;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.image.BufferedImage;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;


import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import java.util.function.Consumer;

/*
fenetre graphique de l'inventaire
cette classe affchiche le fond , la grille de cases ,les icones ds les cases  

cette classe permet seulement d'afficher ce que le modele lui fournit
quand on clic sur une cases elle previent le controleur 
*/

public class InventoryPanel extends JPanel implements InventoryView {

    private final ImageEditModel panelModel; // image de fond
    private final InventaireModel invModel; // modele qui contient les icones et la case selectionnee
    private final InventaireController controller; // gere les clics de l'utilisateur

    private final InventairePane inventairePane; // panel principale qui contient la grille de slots/cases

    // cree la fenetre de l'inventaire
    public InventoryPanel(ImageEditModel panelModel, InventaireModel invModel, InventaireController controller) {

        this.panelModel = panelModel;
        this.invModel = invModel;
        this.controller = controller;

        inventairePane = new InventairePane();
        setLayout(null);
        inventairePane.setBounds(0, 0, panelModel.getImage().getWidth(), panelModel.getImage().getHeight());
        add(inventairePane);

        setOpaque(false);

        // taille fixe pour éviter que OverlayLayout étire le panel en plein écran
        Dimension d = new Dimension(panelModel.getImage().getWidth(), panelModel.getImage().getHeight());
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(d);

        refreshFromModel(); // affiche l'etat du modele de depart
    }

    // permet à GamePanel d'écouter la sélection d'arme
    public void setOnWeaponSelected(Consumer<String> cb) {
        controller.setOnWeaponSelected(cb);
    }

    @Override
    public void refreshFromModel() { // maj l'affichage a partir du model (icone +cases select )
        inventairePane.applyModelState();
        repaint();
    }

    // panel qui dessine le fond de l'inventaire et contient tt les slots

    class InventairePane extends JPanel {

        private final SlotPane[] slots; // liste des cases affiché

        private final BufferedImage slotNormalImg; // mage de la cases normal
        private final BufferedImage slotSelectImg; // image de la cases selectionne

        // cree un panel pour charger l'image et cree la grille
        public InventairePane() {

            // Images chargées depuis src/main/resources
            slotNormalImg = new ImageEditModel("/ui/inventory/slot_normal.png").getImage();
            slotSelectImg = new ImageEditModel("/ui/inventory/slot_select.png").getImage();

            // fond transparent pour éviter le gris Swing
            setOpaque(false);

            // taille de la fenetre-->l'image de fond
            setLayout(new GridLayout(3, 5, 10, 10));
            setBorder(new EmptyBorder(120, 80, 60, 80));

            // creation des slots/cases et gestion clic
            int w = panelModel.getImage().getWidth();
            int h = panelModel.getImage().getHeight();
            setPreferredSize(new Dimension(w, h));

            slots = new SlotPane[invModel.getNbSlots()];
            for (int i = 0; i < slots.length; i++) {
                final int idx = i;

                SlotPane slot = new SlotPane(slotNormalImg, slotSelectImg);

                // quand on clic on informe de controlleur
                slot.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        controller.onSlotClicked(idx);
                    }
                });

                slots[i] = slot;
                add(slot);
            }
        }

        // applique l'état du modèle aux slots
        // met la selection et les icones
        public void applyModelState() {
            int selected = invModel.getSelectedIndex();

            for (int i = 0; i < slots.length; i++) {
                slots[i].setSelected(i == selected);
                slots[i].setIcone(invModel.getIcone(i));
            }
        }

        @Override
        protected void paintComponent(Graphics g) { // dessine le fond de l'inventaire
            super.paintComponent(g);
            g.drawImage(panelModel.getImage(), 0, 0, this);
        }
    }

    
}
