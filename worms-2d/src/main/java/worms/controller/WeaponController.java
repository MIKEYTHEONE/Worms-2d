/**
 * Classe représent une Sauvegarde du jeu
 */
package worms.controller;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;
import java.util.List;

import worms.model.ShootingModel;
import worms.model.Team;
import worms.model.Weapon;
import worms.model.Worm;
import worms.view.gui.GamePanel;
/**
 * Classe représent une Sauvegarde du jeu
 */
public class WeaponController extends MouseAdapter implements MouseMotionListener, KeyListener {

    private final GamePanel panel;
    private final ShootingModel shootingModel;

    private int weaponIndex = 0;

    public WeaponController(GamePanel panel, ShootingModel shootingModel) {
        this.panel = panel;
        this.shootingModel = shootingModel;
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        if (panel == null || shootingModel == null)
            return;
        if (panel.isPaused())
            return;

        Worm active = panel.getCurrentTour().getCurrentWorm().getmodel();
        if (active == null)
            return;

        shootingModel.cmdAim(active, e.getX(), e.getY());
        panel.repaint();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        mouseMoved(e);
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (panel == null || shootingModel == null)
            return;
        if (panel.isPaused())
            return;

        if (e.getButton() != MouseEvent.BUTTON1)
            return;

        Worm active = panel.getCurrentTour().getCurrentWorm().getmodel();
        if (active == null)
            return;

        // recalculer l'aim au moment du clic (évite un angle périmé)
        shootingModel.cmdAim(active, e.getX(), e.getY());

        /* Le tir réel dépend de l'arme sélectionnée dans le modèle */
        shootingModel.cmdFire(active);
        panel.repaint();
    }

    @Override
    public void mouseExited(MouseEvent e) {
        if (panel == null || shootingModel == null)
            return;

        shootingModel.cmdStopAim();
        panel.repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (panel == null || shootingModel == null)
            return;

        Worm active = panel.getCurrentTour().getCurrentWorm().getmodel();
        if (active == null)
            return;

        Team team = active.getTeam();
        if (team == null)
            return;

        List<Weapon> inv = team.getInventaire();
        if (inv == null || inv.isEmpty())
            return;

        int code = e.getKeyCode();

        /* Sélection directe 1..9 */
        if (code == KeyEvent.VK_1 && code <= KeyEvent.VK_9) {
            int idx = code - KeyEvent.VK_1;
            if (idx >= 0 && idx < inv.size()) {
                weaponIndex = idx;
                shootingModel.cmdSelectWeapon(inv.get(weaponIndex));
                panel.repaint();
            }
            return;
        }

        /* Cycle Q/E */
        if (code == KeyEvent.VK_Q) {
            weaponIndex = (weaponIndex - 1 + inv.size()) % inv.size();
            shootingModel.cmdSelectWeapon(inv.get(weaponIndex));
            panel.repaint();
            return;
        }

        if (code == KeyEvent.VK_E) {
            weaponIndex = (weaponIndex + 1) % inv.size();
            shootingModel.cmdSelectWeapon(inv.get(weaponIndex));
            panel.repaint();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }
}
