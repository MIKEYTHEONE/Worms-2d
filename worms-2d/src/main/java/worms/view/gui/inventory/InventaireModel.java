package worms.view.gui.inventory;

import java.awt.image.BufferedImage;

/*
  Modèle de l'inventaire : slots + sélection + icônes.
  sa permet seulement de stocker les données de l'inventaire
 */
public class InventaireModel {

    private final BufferedImage[] icones; // tableau contenant les icônes pour chaque slot/case
    private int selectedIndex = -1; // index de la cases seletionne et -1 si auucune cases ne l'est 

    // nom d'arme associé à un slot
    private final String[] weaponNames;

    public InventaireModel(int nbSlots) { // constructeur
        if (nbSlots <= 0) throw new IllegalArgumentException("nbSlots doit être > 0");
        this.icones = new BufferedImage[nbSlots];
        this.weaponNames = new String[nbSlots];
    }

    public int getNbSlots() { // nb de cases dans l'inventaire
        return icones.length;
    }

    public void setIcone(int index, BufferedImage icone) { //place une icône dans un slot
        checkIndex(index);
        icones[index] = icone;
    }

    public BufferedImage getIcone(int index) { // retourne l'icône d'un slot
        checkIndex(index);
        return icones[index];
    }

    // associer un nom d'arme à un slot
    public void setWeaponName(int index, String name) {
        checkIndex(index);
        weaponNames[index] = name;
    }

    // récupérer le nom d'arme du slot
    public String getWeaponName(int index) {
        checkIndex(index);
        return weaponNames[index];
    }

    public void select(int index) { // selectionne une case de l'inventaire
        checkIndex(index);
        selectedIndex = index;
    }

    public int getSelectedIndex() { // l'index de la case sélectionnée
        return selectedIndex;
    }

    private void checkIndex(int index) { // vérifie si l'index est valide 
        if (index < 0 || index >= icones.length) {
            throw new IndexOutOfBoundsException("Index slot invalide : " + index);
        }
    }
}
