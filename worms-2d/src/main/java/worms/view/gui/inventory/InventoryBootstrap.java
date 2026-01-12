package worms.view.gui.inventory;

import java.awt.image.BufferedImage;

/*
class qui sert a affichier l'inventaire 

Elle regroupe le modele , le coontroleur et la vue . 


*/
public class InventoryBootstrap {

    //cree l'inventaire et l'affiche a l'ecran 
    public static InventoryPanel createAndShow() {
        // 15 cases 
        InventaireModel model = new InventaireModel(15); 
        //creation du controleur (lie au model )
        InventaireController controller = new InventaireController(model);

        // charge l'image de fond
        ImageEditModel panelModel = new ImageEditModel("/ui/inventory/panel.png");


        //(tres repetitif faire une boucles)
        // chage les icones d'armes 
        BufferedImage grenade = new ImageEditModel("/ui/inventory/icons/grenade.png").getImage();
        BufferedImage dynamite = new ImageEditModel("/ui/inventory/icons/dynamite.png").getImage();
        BufferedImage fusil = new ImageEditModel("/ui/inventory/icons/fusil.png").getImage();

        
        BufferedImage bazooka = new ImageEditModel("/ui/inventory/icons/bazooka.png").getImage();
        BufferedImage marteau = new ImageEditModel("/ui/inventory/icons/marteau.png").getImage();
        BufferedImage drapeau = new ImageEditModel("/ui/inventory/icons/drapeau.png").getImage();
        BufferedImage munitionsFusil= new ImageEditModel("/ui/inventory/icons/munitionsFusil.png").getImage();
        BufferedImage munitionsBazooka= new ImageEditModel("/ui/inventory/icons/munitionsBazooka.png").getImage();
        // on les met dans une cases 
        model.setIcone(0, grenade);
        model.setIcone(1, dynamite);
        model.setIcone(2, fusil);
        
        model.setIcone(3, bazooka);
        model.setIcone(4, marteau);
        model.setIcone(14, drapeau);
        model.setIcone(13, munitionsBazooka);
        model.setIcone(12, munitionsFusil);

        // cree la fenetre de l'inventaire (vue)
        InventoryPanel panel = new InventoryPanel(panelModel, model, controller);
        controller.setView(panel); // lie le controleur a la vue

       
        return panel; // retourne la fenetre
    }
}
