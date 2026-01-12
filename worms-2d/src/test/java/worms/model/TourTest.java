package worms.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class TourTest {

    @Test
    public void testActionTirerRetireVieEtMunition() {
        Team rouges = new Team("Rouges");
        Team bleus = new Team("Bleus");

        Worm tireur = new Worm("Max", new Position(0, 0));
        Worm cible = new Worm("Leo", new Position(5, 0));

        rouges.addWorm(tireur);
        bleus.addWorm(cible);

        Weapon w = new Weapon("Bazooka", 40, false, 1, 5);
        rouges.addWeapon(w);

        
        assertTrue(w.peutTirer());
        w.consommerMunition();
        cible.subirDegats(w.getDegats());
        
        assertEquals(60, cible.getVie());
        assertEquals(0, w.getMunitions());
    }

    @Test
    public void testRetirerMortApresTir() {
        Team rouges = new Team("Rouges");
        Team bleus = new Team("Bleus");

        Worm tireur = new Worm("Max", new Position(0, 0));
        Worm cible = new Worm("Leo", new Position(5, 0));

        rouges.addWorm(tireur);
        bleus.addWorm(cible);

        Weapon w = new Weapon("Bazooka", 120, false, 1, 5);
        rouges.addWeapon(w);

        assertTrue(w.peutTirer());
        w.consommerMunition();
        cible.subirDegats(w.getDegats());
        
        bleus.retirerMorts();

        assertEquals(0, bleus.nombreDeMembres());
    }

    @Test
    public void ptsActionBienAuMaxAuDepart(){
        Worm worm = new Worm("Max", new Position(0, 0));
        assertEquals(10, worm.getPtsAction()); // Vérifie que le verre commence bien avec le max de point d'action qui est de 10

    }

    /** 
     * @param Worm("Max"
     * @param Position(0
     * @param 8));worm.consommerPtsAction(1);assertEquals(9
     * @param worm.getPtsAction()
     */
    @Test
    public void TestConsommationPtsAction(){ // ce test permet de voir si la fonction qui fait consommer un pts d'action fonctionne correctement 
        Worm worm = new Worm("Max", new Position(0, 8));

        worm.consommerPtsAction(1);
        assertEquals(9, worm.getPtsAction());
    }

    /*@Test
    public void testDeplacerVer(){
        Team equipeB = new Team("equipeB");
        Map map = new Map(2,2);
        Ground ground = new Ground(0,1,2,1);
        map.addSol(ground);
        Position p1 = new Position(0,0);
        Position arrivee = new Position(1,0);
        Worm noa = new Worm("noa", p1);
        map.addWormAvecLettre(noa);
        Tour tour = new Tour(noa, equipeB);
        tour.deplacerVer(1);

        assertTrue(map.isWorm(arrivee), "Le verre doit s'être dplacé d'une case en (1,0)");
        assertFalse(map.isWorm(p1), "il ne doit plus y avoir de verre après déplacement en (0,0");
    }*/
    
}
