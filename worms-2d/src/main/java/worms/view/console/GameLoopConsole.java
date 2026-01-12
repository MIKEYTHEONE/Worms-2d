package worms.view.console;

import worms.model.*;
import worms.model.maps.*;

public class GameLoopConsole{
    /**
     * Cette classe instancie tous les objets de la map, crée les vers, les projectiles et joue des tours jusqu'à
     * qu'une équipe gagne.
     */
    public static void main(String[] args) {
        Weapon bazooka = new Weapon("Bazooka", 30, false, 5, 2); // crée une arme
        Weapon grenade = new Weapon("Grenade", 50, true, 3, 4);

        Team equipe1 = new Team("Rouge");
        Team equipe2 = new Team("Bleu");

        Worm w1 = new Worm("Sana", new Position(5, 14)); // crée un ver
        Worm w2 = new Worm("Maxime", new Position(7, 14));
        Worm w3 = new Worm("Rawoa", new Position(40, 14));
        Worm w4 = new Worm("Noa", new Position(42, 14));
        
        equipe1.addWorm(w1); // ajoute le ver dans une équipe
        equipe1.addWorm(w2);
        equipe2.addWorm(w3);
        equipe2.addWorm(w4);

        equipe1.addWeapon(bazooka); // ajoute l'arme à l'équipe
        equipe1.addWeapon(grenade);
        equipe2.addWeapon(new Weapon("Bazooka", 30, false, 5, 2));
        equipe2.addWeapon(new Weapon("Grenade", 50, true, 3, 4));

        Map map = new Map(17, 60); // création de la map
        map.addSol(new Ground(0, 15, 1, 60)); // ajout du sol
        map.addObstacle(new Obstacles(10, 12, 2, 4)); // ajout du premier obstacle
        map.addObstacle(new Obstacles(30, 10, 3, 3)); // ajout du 2eme obstacle
        map.addWater(new Water(0, 16, 1, 60)); // ajout de l'eau

        Game jeu = new Game(equipe1, equipe2); // création d'un jeu
        TourConsole tourConsole = new TourConsole(jeu, map); // création des tours

        while (!jeu.isPartieTerminee()) { // tant que le jeu n'est pas fini
            tourConsole.afficherCarteAvecVers();
            tourConsole.jouerUnTour();
        }

        Team gagnant = jeu.getEquipeGagnante();
        System.out.println("\nL'équipe gagnante est : " + (gagnant != null ? gagnant.getNom() : "aucune (égalité)") + " !");
    }
}
