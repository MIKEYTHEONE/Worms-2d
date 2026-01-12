/**
 * Classe représent une Sauvegarde du jeu
 */
package worms.controller;

import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.HierarchyEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import worms.model.Worm;
import worms.view.gui.GamePanel;

public class WormController implements KeyListener , FocusListener{

    GamePanel panel;
    private Worm lastWorm = null; // permet de détecter un changement de ver actif

    public WormController(GamePanel panel) {
        this.panel = panel;

        panel.setFocusable(true);
        panel.addKeyListener(this);

        panel.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                if (panel.isShowing()) {
                    panel.requestFocusInWindow();
                }
            }
        });

        panel.addFocusListener(this); // reset input quand le panel perd le focus
        panel.update();

    }

    private Worm currentWorm() {
        Worm w = null;

        if (panel == null || panel.getCurrentTour() == null || panel.getCurrentTour().getCurrentWorm() == null)
            return null;

        w = panel.getCurrentTour().getCurrentWorm().getmodel();

        // si le ver actif change, on coupe les inputs de l'ancien (évite mouvement après fin de tour)
        if (lastWorm != null && lastWorm != w) {
            lastWorm.resetInput();
        }
        lastWorm = w;

        return w;
    }

    @Override
    public void keyPressed(KeyEvent e) {

        if (panel.isPaused())
            return;

        Worm worm = currentWorm();
        if (worm == null)
            return;

        switch (e.getKeyCode()) {

            case KeyEvent.VK_LEFT:
                worm.pressLeft();
                break;

            case KeyEvent.VK_RIGHT:
                worm.pressRight();
                break;

            case KeyEvent.VK_UP:
                worm.requestJump();
                break;

            default:
                break;

        }
        panel.update();
    }

    @Override
    public void keyReleased(KeyEvent e) {

        Worm worm = currentWorm();
        if (worm == null)
            return;

        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT:
                worm.releaseLeft();
                if (!panel.isPaused()) worm.consommerPtsAction(1); // consommer seulement si pas en pause
                break;

            case KeyEvent.VK_RIGHT:
                worm.releaseRight();
                if (!panel.isPaused()) worm.consommerPtsAction(1); // consommer seulement si pas en pause
                break;
        }
        panel.update(); // permet de bien avoir le bon verre quand on change de verre actif
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void focusGained(FocusEvent e) {
    }

    @Override
    public void focusLost(FocusEvent e) {
        // quand le panel perd le focus (inventaire ouvert), on coupe TOUS les inputs
        Worm worm = currentWorm();
        if (worm != null) {
            worm.resetInput();
        }
        if (lastWorm != null) {
            lastWorm.resetInput();
        }
        panel.update();
    }
}