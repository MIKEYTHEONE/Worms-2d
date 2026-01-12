package worms.model;
import java.io.File;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import worms.model.SaveLoad.SaveLoad;
import worms.view.gui.GamePanel;
public class SaveLoadtest {
    @Test
    public void savetest(){//on verifie que savetest créer bien un fichier.txt
         GamePanel game=new GamePanel();
         game.setindexCurrentWorm(1);
         game.setIndexTeam(0);
         SaveLoad load=new SaveLoad();
         load.save(game, "savetest.txt");
         assertTrue(new File("savetest.txt").exists());
        
    }
    @Test
    public void loadtest(){//on verifie que le chargement d'une partie modifie bien GamePanel
        GamePanel game=new GamePanel();
         SaveLoad load=new SaveLoad();
         load.load(new File("savefiles/sauvegarde0.txt"), game);
        int nbverre=game.getTabTeam()[0].getTeam().length;
        System.out.println(nbverre);
        
        load.load(new File("savefiles/sauvegarde3.txt"), game);
        System.out.println(game.getTabTeam()[0].getTeam().length);
        assertFalse(nbverre!=game.getTabTeam()[0].getTeam().length);
       
    }

}
