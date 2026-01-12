package worms.view.console;

import worms.model.*;
import worms.model.maps.*;

import java.util.Scanner;

import javax.swing.JPanel;

import java.util.InputMismatchException;
import java.util.List;

public class TourConsole extends JPanel {
    /**
     * Cette classe implémente toutes les interactions utilisateurs pour jouer un
     * tour :
     * Elle permet à l'utilisateur de se déplacer dans la map, tirer sur une cible
     * ou de passer le tour.
     */
    private final Game game;
    private final Map map;
    private Scanner sc;

    public TourConsole(Game game, Map map) {
        this.game = game;
        this.map = map;
        this.sc = new Scanner(System.in);
    }

    public void jouerUnTour() { // joue littéralement un tour
        Worm verActif = game.getVerActif();
        if (verActif == null) {
            System.out.println("Aucun ver actif.");
            return;
        }

        verActif.debutTour(); // assure bien que les pts d'action du verre soient au max au début du tour

        Tour tour = new Tour(verActif, game.getEquipeEnnemie()); // crée le tour

        System.out.println("\n===== Tour " + tour.getNumeroTour() + " =====");
        System.out.println("Ver actif : " + verActif.getPseudo() + " (" + verActif.getVie() + " PV)");

        while (!tour.estTermine()) { // tant que le tour n'est pas terminé
            System.out.println("\nPoints D'action " + verActif.getPtsAction()); // affiche le nombre de pts d'action du
                                                                                // vers pendant son tour
            System.out.println("\nActions disponibles :");
            if (verActif.getPtsAction() >= 1)
                System.out.println("1 - Se déplacer"); // si pts Action sont supérieur a 0 alors ça affiche qu'on peut
                                                       // se d'éplacer
            if (verActif.getPtsAction() < 1)
                System.out.println(
                        "1 - vous n'avez plus de points vous pouvez uniquement voir vos vies ou passer votre tour");// sinon
                                                                                                                    // non
            if (verActif.getPtsAction() >= 5)
                System.out.println("2 - Tirer"); // pareil pour si on peut tirer
            if (verActif.getPtsAction() < 5)
                System.out.println("2 - vous n'avez plus assez de points pour tirer"); // ou si on ne peut plus tirer
            System.out.println("3 - Voir les vies");
            System.out.println("4 - Passer le tour");
            System.out.println("5 - Sauvegarder");

            String action = sc.nextLine(); // le choix de l'utilisateur

            Map currentMap = this.map;

            int ptsActionVerActif = verActif.getPtsAction();

            if (ptsActionVerActif < 5 && action.equals("2")) { // fait en sorte qu'on ne puisse tirer si les pts
                                                               // d'action sont insuffisants
                System.out.println("Pas assez de points pour tirer");
                continue;
            }
            if (ptsActionVerActif < 1 && action.equals("1")) { // fait en sorte que l'on ne puisse utiliser cette
                                                               // commande si les pts d'action sont insuffisants
                System.out.println(
                        "Vous n'avez plus de points vous pouvez soit regarder vos points de vie finir votre tour en le pasant");
                continue;
            }

            switch (action) {

                case "1" -> { // l'utilisateur veut se déplacer
                    System.out.println("Direction ? (gauche/droite)");
                    String dir = sc.nextLine().trim().toLowerCase();
                    if (dir.equals("gauche")) { // l'utilisateur veut aller à gauche
                        tour.getVerActif().deplacer(-1, currentMap);
                    } else if (dir.equals("droite")) { // l'utilisateur veut aller à droite
                        tour.getVerActif().deplacer(1, currentMap);
                    } else {
                        System.out.println("Direction inconnue."); // entrée utilisateur non compris
                        break;
                    }
                    verActif.consommerPtsAction(1); // consomme un pts par déplacement pendant le tour
                    this.afficherCarteAvecVers(); // affiche la carte après potentiel déplacement
                }
                case "2" -> { // l'utilisateur veut tirer
                    System.out.println("Inventaire :");
                    System.out.print(game.getEquipeActive().getInventaireString()); // affichage de l'inventaire de son
                                                                                    // équipe

                    System.out.println("Choisissez une arme :");
                    Weapon weaponChoisie = null;

                    while (weaponChoisie == null) {
                        String arme = sc.nextLine().trim(); // retirer les espaces/nuisibles

                        weaponChoisie = this.game.getEquipeActive()
                                .getInventaire() // on recupere l'inventaire
                                .stream() // on transfrome l'arraylist en stream (plus facile à manipuler)
                                .filter(p -> p.getNom().equalsIgnoreCase(arme)) // on récupere seulement les armes qui
                                                                                // ont le meme nom que l'entre user
                                .findFirst() // on récupere le premier (et le seul normalement)
                                .orElse(null); // si il y a rien, on laisse weaponChoisie à null

                        if (weaponChoisie == null) { // si rien trouvé
                            System.out.println("Arme inconnue. Réessayez :");
                        }
                    }

                    if (!weaponChoisie.peutTirer()) {
                        System.out.println("Plus de munitions pour cette arme.");
                        break;
                    }

                    double angle = 0; // initialise l'angle

                    System.out.println("L'angle du tir (doit être entre 0 et 90°) :");

                    while (true) {
                        try {
                            angle = sc.nextDouble();
                            break;
                        } catch (InputMismatchException i) {
                            System.out.println("Merci d'entrer un nombre. Réessayez :");
                            sc.nextLine();
                        }
                    }
                    sc.nextLine();

                    float angleRad = (float) Math.toRadians(angle);

                    CollisionWorld world = currentMap;

                    List<Position> trajectoire = weaponChoisie.predictTrajectory(verActif.getPosition(), angleRad,
                            world, currentMap.getLength(), currentMap.getHeight()); // renv la liste des positions
                                                                                    // representant la trajectoire du
                                                                                    // tir

                    if (trajectoire.isEmpty()) {
                        System.out.println("Tir impossible");
                        break;
                    }

                    weaponChoisie.consommerMunition();

                    Position dernierePosition = trajectoire.get(trajectoire.size() - 1); // recupere le point d'impact

                    List<Position> zoneImpact = dernierePosition.positionsDansRayon(weaponChoisie.getRayon(),
                            currentMap); // renv une liste de positions représentat la zone d'impact

                    boolean isSol = currentMap.isSol(dernierePosition); // point d'impact sur le sol ?
                    boolean isObs = currentMap.isObstacle(dernierePosition); // sur un obstacle ?
                    boolean isWat = currentMap.isWater(dernierePosition); // dans l'eau ?

                    for (Position p : trajectoire) { // cette boucle dessine la trajectoire
                        currentMap.addPointDeTrajectoire(p); // on ajoute chaque position à la map

                        System.out.print("\033[H\033[2J"); // commande ANSI \033 pour env des cmds au terminal
                                                           // \033[H -> déplace le curseur en haut à gauche
                                                           // \033[2J -> efface tout l'écran
                                                           // donc \033[H\033[2J -> efface tout et replace toi en haut à
                                                           // gauche
                                                           // c'est pour éviter que la console defile vers le bas
                        System.out.flush(); // force l'envoi immédiat de ce qui se trouve dans le buffer (mémoire tempo
                                            // de java)

                        System.out.println(currentMap.toAscii()); // affiche la map

                        try { // pause de 60 millisecondes
                            Thread.sleep(60);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                        currentMap.effacerTrajectoire(); // efface la position pour afficher la suivante
                    }

                    if (isObs) {
                        System.out.println("Le tir a buté sur un obstacle.");
                        try {
                            Thread.sleep(1500);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                        for (Position p : zoneImpact) {
                            if (currentMap.isObstacle(p)) {
                                currentMap.addAir(p); // change tous les points de la zone d'impact en air
                            }
                            for (Worm v : game.getEquipeActive().getMembres()) {
                                if (v.getPosition().equals(p)) { // si un ver est dans la zone d'impact
                                    System.out.println("Un de tes alliés se trouvait dans la zone d'impact.");
                                    try {
                                        Thread.sleep(1000);
                                    } catch (InterruptedException e) {
                                        Thread.currentThread().interrupt();
                                    }
                                    System.out.println(v.getPseudo() + " perd " + weaponChoisie.getDegats() + " PV.");
                                    v.subirDegats(weaponChoisie.getDegats()); // lui enlever la vie
                                }
                            }
                            for (Worm v : game.getEquipeEnnemie().getMembres()) {
                                if (v.getPosition().equals(p)) {
                                    System.out.println("Un ennemi se trouvait dans la zone d'impact.");
                                    try {
                                        Thread.sleep(1000);
                                    } catch (InterruptedException e) {
                                        Thread.currentThread().interrupt();
                                    }
                                    System.out.println(v.getPseudo() + " perd " + weaponChoisie.getDegats() + " PV.");
                                    v.subirDegats(weaponChoisie.getDegats());
                                }
                            }
                        }
                        try {
                            Thread.sleep(3000);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                        tour.passerTour(); // tour suivant
                        break;
                    }

                    if (isSol) {
                        System.out.println("Le tir a bien atteri !");
                        try {
                            Thread.sleep(1000);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                        for (Position p : zoneImpact) {
                            if (currentMap.isSol(p)) {
                                currentMap.addAir(p);
                            }
                            for (Worm v : game.getEquipeActive().getMembres()) {
                                if (v.getPosition().equals(p)) {
                                    System.out.println("Un de tes alliés se trouvait dans la zone d'impact.");
                                    try {
                                        Thread.sleep(1000);
                                    } catch (InterruptedException e) {
                                        Thread.currentThread().interrupt();
                                    }
                                    System.out.println(v.getPseudo() + " perd " + weaponChoisie.getDegats() + " PV.");
                                    v.subirDegats(weaponChoisie.getDegats());
                                }
                            }
                            for (Worm v : game.getEquipeEnnemie().getMembres()) {
                                if (v.getPosition().equals(p)) {
                                    System.out.println("Un ennemi se trouvait dans la zone d'impact.");
                                    try {
                                        Thread.sleep(1000);
                                    } catch (InterruptedException e) {
                                        Thread.currentThread().interrupt();
                                    }
                                    System.out.println(v.getPseudo() + " perd " + weaponChoisie.getDegats() + " PV.");
                                    v.subirDegats(weaponChoisie.getDegats());
                                }
                            }
                        }
                        try {
                            Thread.sleep(3000);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                        tour.passerTour();
                        break;
                    }

                    if (isWat) {
                        System.out.println("Le tir est tombé dans l'eau :/");
                        try {
                            Thread.sleep(3000);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                        tour.passerTour();
                        break;
                    }
                    try {
                        Thread.sleep(3000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    verActif.consommerPtsAction(5);
                    tour.passerTour();
                    break;
                }

                case "3" -> {
                    System.out.println("\n===== Equipe Active =====");

                    for (Worm w : this.game.getEquipeActive().getMembres()) { // parcourt toute l'équipe
                        if (w == verActif) { // si on tombe sur nous même
                            System.out.println("-> " + w.getPseudo() + " - " + w.getVie() + " PV"); // ajoute une fleche
                                                                                                    // au début
                        } else {
                            System.out.println(w.getPseudo() + " - " + w.getVie() + " PV");
                        }
                    }

                    System.out.println("\n===== Equipe Ennemi =====");

                    for (Worm w : this.game.getEquipeEnnemie().getMembres()) {
                        System.out.println(w.getPseudo() + " - " + w.getVie() + " PV");
                    }
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
                case "4" -> tour.passerTour(); // l'utilisateur veut passer le tour
                //case "5"-> new Save(game); 
                default -> System.out.println("Choix invalide.");
            }
        }

        game.tourSuivant(); // passer au tour suivant
    }

    public void afficherCarteAvecVers() { // ajoute tous les vers dans la map
        this.map.effacerWorms();

        for (Worm w : game.getEquipeActive().getMembres()) { // ajoute la premiere equipe
            map.addWormAvecLettre(w);
        }
        for (Worm w : game.getEquipeEnnemie().getMembres()) { // ajoute la 2eme equipe
            map.addWormAvecLettre(w);
        }

        System.out.println("\n" + map.toAscii()); // affiche la map finale
    }

}
