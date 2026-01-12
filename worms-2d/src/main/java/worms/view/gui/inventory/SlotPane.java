package worms.view.gui.inventory;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import javax.swing.JPanel;

// panel qui dessine une case de l'inventaire

public class SlotPane extends JPanel {

        private final BufferedImage normal;
        private final BufferedImage select;

        private BufferedImage icone; // icone afficher dans la cases et qui peut etre null (donc rien/vide )
        private boolean selected; // si la cases est selectionnee

        // jai cree une cases
        public SlotPane(BufferedImage normal, BufferedImage select) {
            this.normal = normal;
            this.select = select;
            setOpaque(false); // rend le fond transparent
        }

        public void setSelected(boolean selected) { // si la case est selectionnee
            this.selected = selected;
            repaint();
        }

        public void setIcone(BufferedImage icone) { // icone afficher dans la cases et qui peut etre null (donc
                                                    // rien/vide )
            this.icone = icone;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) { // dessine la cases et icone
            super.paintComponent(g);

            BufferedImage fond = selected ? select : normal;
            if (fond != null) {
                g.drawImage(fond, 0, 0, getWidth(), getHeight(), this);
            }

            if (icone != null) { // centre pour l'icone et gg les proportions
                int slotW = getWidth();
                int slotH = getHeight();

                double scale = 0.8;
                int maxW = (int) (slotW * scale);
                int maxH = (int) (slotH * scale);

                double ratio = Math.min(
                        (double) maxW / icone.getWidth(),
                        (double) maxH / icone.getHeight());

                int iw = (int) (icone.getWidth() * ratio);
                int ih = (int) (icone.getHeight() * ratio);

                int x = (slotW - iw) / 2;
                int y = (slotH - ih) / 2;

                g.drawImage(icone, x, y, iw, ih, this);
            }
        }
    }
