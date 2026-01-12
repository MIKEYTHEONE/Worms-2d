package worms.view.gui;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;

public class SpriteLoader {
    
    public static BufferedImage[] loadAnimation(String path) {
        ArrayList<BufferedImage> frames = new ArrayList<>();  // stocke chaque frame trouvée

        int index = 0;
        while (true) {
            try {
                // tente de charger : path/0.png, path/1.png, path/2.png, etc.
                BufferedImage img = ImageIO.read(SpriteLoader.class.getResource(path + "/" + index + ".png"));
                frames.add(img);
                index++;  // on passe à l’image suivante
            } catch (IOException | IllegalArgumentException e) {
                // dès qu’un fichier n’existe plus → fin de l’animation
                break;
            }
        }
        // retourne toutes les frames sous forme de tableau
        return frames.toArray(new BufferedImage[0]);
    }
}
