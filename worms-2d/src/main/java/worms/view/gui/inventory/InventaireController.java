package worms.view.gui.inventory;

import java.util.function.Consumer;

/* 
Contrôleur de l'inventaire
Cette classe gère les actions de l'utilisateur
par exemple le clic sur une case

Elle modifie le modèle et demande ensuite
à la vue de se mettre à jour.
*/

public class InventaireController {

    private final InventaireModel model; // modele contenant les données de l'inventaire
    private InventoryView view; // vue de l'inventaire

    // callback pour notifier le jeu du slot sélectionné / arme
    private Consumer<String> onWeaponSelected;

    public InventaireController(InventaireModel model) { //cree un controleur d'inventaire
        this.model = model;
    }

    public void setView(InventoryView view) { // associe la vue à ce contrôleur
        this.view = view;
    }

    // permet à GamePanel de s'abonner
    public void setOnWeaponSelected(Consumer<String> cb) {
        this.onWeaponSelected = cb;
    }

    public void onSlotClicked(int index) {// gère le clic sur une case de l'inventaire
        if (index < 0 || index >= model.getNbSlots()) return;

        model.select(index);

        if (view != null) {
            view.refreshFromModel();
        }

        // mapping simple index -> nom d'arme (fallback si pas défini ailleurs)
        String weaponName = model.getWeaponName(index);
        if (weaponName == null) {
            switch (index) {
                case 0: weaponName = "Grenade"; break;
                case 1: weaponName = "Dynamite"; break;
                case 2: weaponName = "Rifle"; break;
                case 3: weaponName = "Bazooka"; break;
                case 4: weaponName = "Marteau"; break;
                default: weaponName = null; break;
            }
        }

        if (onWeaponSelected != null && weaponName != null) {
            onWeaponSelected.accept(weaponName);
        }
    }
}
