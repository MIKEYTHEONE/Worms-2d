package worms.view.gui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.util.List;

import worms.model.Position;

public class AimArcRenderer {

    /**
     * Rendu de trajectoire :
     * - début : ligne continue
     * - milieu : points
     * - fin : invisible pour rendre la visée plus difficile
     */

    private static final int MAX_POINTS_USED = 95;

    private static final float LINE_WIDTH = 4.0f;

    private static final int DOT_DIAMETER = 5;
    
    public static void draw(Graphics2D g2, List<Position> pts) {
        if (g2 == null || pts == null || pts.size() < 2)
            return;

        int n = Math.min(pts.size(), MAX_POINTS_USED);

        int solidEnd = Math.max(2, (int) (n * 0.08));
        int dottedEnd = Math.max(solidEnd + 1, (int) (n * 0.55));

        if (solidEnd > n) solidEnd = n;
        if (dottedEnd > n) dottedEnd = n;
        if (dottedEnd < solidEnd) dottedEnd = solidEnd;

        Composite oldComposite = g2.getComposite();
        Stroke oldStroke = g2.getStroke();
        Color oldColor = g2.getColor();

        /* Couleur blanche pour la visée */
        g2.setColor(Color.WHITE);

        /* Partie continue */
        g2.setStroke(new BasicStroke(LINE_WIDTH, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.90f));

        for (int i = 1; i < solidEnd; i++) {
            Position a = pts.get(i - 1);
            Position b = pts.get(i);
            g2.drawLine(a.getPositionX(), a.getPositionY(), b.getPositionX(), b.getPositionY());
        }

        /* Partie en points + alpha décroissant */
        for (int i = solidEnd; i < dottedEnd; i += 2) {
            if (i >= n) break;

            float t = (float) (i - solidEnd) / Math.max(1, (dottedEnd - solidEnd));
            float alpha = 0.85f - 0.70f * t;

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, clamp(alpha)));

            Position p = pts.get(i);
            int r = DOT_DIAMETER / 2;
            g2.fillOval(p.getPositionX() - r, p.getPositionY() - r, DOT_DIAMETER, DOT_DIAMETER);
        }

        g2.setComposite(oldComposite);
        g2.setStroke(oldStroke);
        g2.setColor(oldColor);
    }

    private static float clamp(float a) {
        if (a < 0f)
            return 0f;
        if (a > 1f)
            return 1f;
        return a;
    }
}