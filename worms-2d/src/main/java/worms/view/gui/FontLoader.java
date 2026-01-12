package worms.view.gui;

import java.awt.*;
import java.io.InputStream;

public class FontLoader {

    public static Font loadPixelFont(float size) {
        try {
            // On récupère le fichier de police dans le dossier des ressources
            InputStream is = FontLoader.class.getResourceAsStream("/ui/fonts/PressStart2P-Regular.ttf");
            // On crée une police Java à partir du fichier TTF
            Font base = Font.createFont(Font.TRUETYPE_FONT, is);
            // On renvoie la police avec la taille voulue
            return base.deriveFont(size);
        } catch (Exception e) {
            // Si la police custom échoue à charger, on affiche l’erreur...
            System.err.println("[FontLoader] Failed to load pixel font: " + e);
            // ...et on retourne une police par défaut pour éviter un crash
            return new Font("Monospaced", Font.BOLD, (int) size);
        }
    }
}
