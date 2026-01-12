package worms.view.gui.inventory;

/*
Cette interface defini la vue de linventaire 
elle met a jour l'affichage de l'inventaire lorsque le modele chg 
 */
public interface InventoryView {
    void refreshFromModel(); // maj a partir des données du modele
}