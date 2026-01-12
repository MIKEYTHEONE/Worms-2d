package worms.view.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;

public class OutlinedLabel extends JLabel {

    private Color outlineColor = Color.BLACK;  // couleur du contour
    private int outlineThickness = 2;          // épaisseur du contour (en pixels)

    public OutlinedLabel(String text) {
        super(text);
        setOpaque(false);     // fond transparent
        setForeground(Color.WHITE);     // couleur du texte
        setHorizontalAlignment(LEFT);   // alignement par défaut
    }

    public void setOutlineThickness(int t) {
        outlineThickness = Math.max(1, t);  // évite un contour 0 ou négatif
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();

        // Rend le texte “pixel perfect”
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_OFF);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        String text = getText();
        if (text == null || text.isEmpty()) {
            g2.dispose();
            return;
        }

        // Convertit le texte en un objet Shape précis pour pouvoir tracer le contour
        FontRenderContext frc = g2.getFontRenderContext();
        GlyphVector gv = getFont().createGlyphVector(frc, text);
        Shape shape = gv.getOutline();

        // bounding box du texte
        Rectangle b = shape.getBounds();

        // décalage interne pour éviter que le contour touche les bords
        int x = outlineThickness + 4;
        int y = b.height + outlineThickness + 4;

        g2.translate(x, y);

        // --- DESSIN DU CONTOUR ---
        g2.setColor(outlineColor);
        for (int dx = -outlineThickness; dx <= outlineThickness; dx++) {
            for (int dy = -outlineThickness; dy <= outlineThickness; dy++) {
                if (dx == 0 && dy == 0) continue;  // on skip le centre (texte plein)
                g2.translate(dx, dy);
                g2.draw(shape);        // contour décalé
                g2.translate(-dx, -dy);
            }
        }

        // --- DESSIN DU TEXTE PLEIN ---
        g2.setColor(getForeground());
        g2.fill(shape);

        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        // Calcule la taille exacte que le label doit prendre en fonction du texte + contour
        String text = getText();
        if (text == null || text.isEmpty())
            return new Dimension(20, 20);

        FontRenderContext frc = new FontRenderContext(null, false, false);
        GlyphVector gv = getFont().createGlyphVector(frc, text);
        Rectangle b = gv.getOutline().getBounds();

        int pad = outlineThickness + 6;  // marge pour éviter que le contour soit coupé

        return new Dimension(
                b.width + pad * 2,
                b.height + pad * 2
        );
    }
}