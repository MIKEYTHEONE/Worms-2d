/**
 * Classe représent une Sauvegarde du jeu
 */
package worms.controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import worms.view.gui.GamePanel;
//permet de passer tour

/**
 * Classe représent une Sauvegarde du jeu
 */
public class TourController implements ActionListener {
    private GamePanel game;
    public TourController(GamePanel game){
        this.game=game;
    }
    public void actionPerformed(ActionEvent e){
        game.setFocusable(true);
        game.endTurn();
        
    }
    
}
