package worms.view.gui;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

public class SplashScreenPanel extends JPanel {

    private int progress = 0;  // progression de 0 → 100 (affichée dans la barre)
    private BufferedImage logo;  // image du logo à afficher
    private final Runnable onDone;  // callback quand le loading est fini

    public SplashScreenPanel(Runnable onDone) {
        this.onDone = onDone;

        setLayout(new BorderLayout());
        setBackground(Color.BLACK);

        logo = loadLogo("/images/logo.png");  // on tente de charger le logo


        startLoadingWorker();  // lance la simulation de chargement
    }

    private BufferedImage loadLogo(String path) {
        try {
            return ImageIO.read(getClass().getResource(path));  // lit l’image depuis le classpath
        } catch (Exception e) {
            System.err.println("Logo introuvable : " + path + " (utilisation d’un placeholder)");
            return null;  // fallback neutre si le logo existe pas
        }
    }

    private void startLoadingWorker() {
        // SwingWorker = tâche en arrière-plan + mise à jour du progress
        SwingWorker<Void, Integer> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                // petite animation de progression "fake" de 0 à 100
                for (int i = 0; i <= 100; i++) {
                    Thread.sleep(50);
                    publish(i);  // envoie le pourcentage au thread UI
                }
                return null;
            }

            @Override
            protected void process(java.util.List<Integer> chunks) {
                progress = chunks.get(chunks.size() - 1); // récupère la dernière valeur publiée
                repaint(); // redessine la barre de chargement
            }

            @Override
            protected void done() {
                if (onDone != null) onDone.run(); // quand c’est fini → on passe à l’étape suivante du jeu
            }
        };
        worker.execute();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        final int pw = getWidth();
        final int ph = getHeight();

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if(logo != null){
            // affiche le logo en mode "cover" (s'adapte à la taille de l'écran)
            drawCover(g2, logo, 0, 0, pw, ph, 0.5, 0.5);

            // fade-out noir transparent (0% alpha ici, peut servir pour des effets)
            g2.setComposite(AlphaComposite.SrcOver.derive(0f));
            g2.setColor(Color.BLACK);
            g2.fillRect(0, 0, pw, ph);
            g2.setComposite(AlphaComposite.SrcOver);
        } else {
            // si logo absent → fond gris simple
            g2.setColor(new Color(40, 40, 40));
            g2.fillRect(0, 0, pw, ph);
        }
        drawLoadingBar((Graphics2D) g); // barre de chargement en bas
    }

    private void drawCover(Graphics2D g2, BufferedImage img, int x, int y, int w, int h, double fx, double fy){

        int iw = img.getWidth();
        int ih = img.getHeight();

        if(iw <= 0 || ih <= 0 || w <= 0 || h <= 0) return;

        // scale pour couvrir tout l'écran
        double scale = Math.max(w/(double) iw, h/(double) ih);

        double drawW = iw * scale;
        double drawH = ih * scale;

        // focal point : zone du logo centrée selon fx, fy
        double focalX = drawW * fx;
        double focalY = drawH * fy;

        double drawX = x + (w / 2.0) - focalX;
        double drawY = y + (h / 2.0) - focalY;

        // empêche que l’image déborde de trop
        if (drawX > x) drawX = x;
        if (drawY > y) drawY = y;
        if (drawX + drawW < x + w) drawX = x + w - drawW;
        if (drawY + drawH < y + h) drawY = y + h - drawH;

        // placement final + dessin
        AffineTransform at = new AffineTransform();
        at.translate(drawX, drawY);
        at.scale(scale, scale);
        g2.drawRenderedImage(img, at);
    }

    private void drawLoadingBar(Graphics2D g2) {
        // barre placée en bas de l’écran
        int barHeight = getHeight() / 12;
        int y = getHeight() - barHeight;

        // fond semi-transparent sous la barre
        g2.setColor(new Color(0, 0, 0, 160));
        g2.fillRect(0, y, getWidth(), barHeight);

        // progression blanche par-dessus
        int progressWidth = getWidth() * progress / 100;
        g2.setColor(new Color(255, 255, 255, 220));
        g2.fillRect(0, y, progressWidth, barHeight);
    }

}
