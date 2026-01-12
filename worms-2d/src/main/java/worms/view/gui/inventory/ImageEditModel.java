package worms.view.gui.inventory;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;

/**
 * Charge une image depuis le classpath (src/main/resources).

 */
public class ImageEditModel {

    private final BufferedImage image; // image chargée en memoire 

    public ImageEditModel(String chemin) { // charge une image a partir de sont chemain dans ressources 
        try {
            InputStream is = getClass().getResourceAsStream(chemin); // charge l'image
            if (is == null) { // vérifie si l'image a été trouvée
                throw new IllegalArgumentException("Image introuvable dans resources : " + chemin);
            }

            BufferedImage img = ImageIO.read(is); 
            if (img == null) { // vérifie si le fichier est une image
                throw new IllegalStateException("Fichier non reconnu comme image : " + chemin);
            }

            this.image = img;   // image chargée en mémoire

        } catch (Exception e) { // capture les exceptions
            throw new RuntimeException("Erreur lors du chargement de l'image : " + chemin, e); 
        }
    }

    // retourne l'image chargée
    public BufferedImage getImage() {
        return image;
    }
}

