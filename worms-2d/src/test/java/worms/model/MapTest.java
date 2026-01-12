package worms.model;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import worms.model.maps.Ground;
import worms.model.maps.Map;
import worms.model.maps.Water;
import worms.model.maps.Obstacles;

public class MapTest {
    @Test
    public void testAddworm() {
        Map map1 = new Map(20,50);
        Water water = new Water(0,0,1,map1.getLength());
        Ground ground = new Ground(0,15,20,50);
        map1.addSol(ground);

        map1.addWater(water);
        Worm worm=new Worm("Worm",new Position(0, 10));
        //assertTrue(map1.addWorm(worm));
    }

    @Test
    public void WormtouchWater() {
        Map map1 = new Map(20,50);
        Water water = new Water(0,0,1,map1.getLength());
        map1.addWater(water);
        Worm worm=new Worm("Worm",new Position(10, 19));
        map1.toAscii();
        //assertTrue(!map1.addWorm(worm));
        
    }

    @Test 
    public void testWormApparaitHorsLimites(){
        Map map1 = new Map(10,10);
        Water water = new Water(0,9,1,map1.getLength());
        Ground ground = new Ground(1,8,1,7);
        map1.addWater(water);
        map1.addSol(ground);
        Worm w = new Worm("Noa", new Position(-1, 9));
        map1.toAscii();
        try {
        map1.addWormAvecLettre(w);
        fail("Une exception aurait dû être levée !");
        } catch (IllegalStateException e) {
        assertTrue(e.getMessage().contains("le worm ne peut être placé hors limite"));
        }
    }

    @Test 
    public void testWormApparaitHorsLimites2(){
        Map map1 = new Map(10,10);
        Water water = new Water(0,9,1,map1.getLength());
        Ground ground = new Ground(1,8,1,7);
        map1.addWater(water);
        map1.addSol(ground);
        Worm w = new Worm("Noa", new Position(20, 9));
        map1.toAscii();
        try {
        map1.addWormAvecLettre(w);
        fail("Une exception aurait dû être levée !");
        } catch (IllegalStateException e) {
        assertTrue(e.getMessage().contains("le worm ne peut être placé hors limite"));
        }
    }

    @Test 
    public void testWormApparaitHorsLimites3(){
        Map map1 = new Map(10,10);
        Water water = new Water(0,9,1,map1.getLength());
        Ground ground = new Ground(1,8,1,7);
        map1.addWater(water);
        map1.addSol(ground);
        Worm w = new Worm("Noa", new Position(0, 11));
        map1.toAscii();
        try {
        map1.addWormAvecLettre(w);
        fail("Une exception aurait dû être levée !");
        } catch (IllegalStateException e) {
        assertTrue(e.getMessage().contains("le worm ne peut être placé hors limite"));
        }
    }

    @Test 
    public void testWormApparaitHorsLimites4(){
        Map map1 = new Map(10,10);
        Water water = new Water(0,9,1,map1.getLength());
        Ground ground = new Ground(1,8,1,7);
        map1.addWater(water);
        map1.addSol(ground);
        Worm w = new Worm("Noa", new Position(0, -1));
        map1.toAscii();
        try {
        map1.addWormAvecLettre(w);
        fail("Une exception aurait dû être levée !");
        } catch (IllegalStateException e) {
        assertTrue(e.getMessage().contains("le worm ne peut être placé hors limite"));
        }
    }

    @Test
    public void testWormApparaitDansLEauOuSurUneCasePrise(){
        Map map1 = new Map(10,10);
        Water water = new Water(0,9,1,map1.getLength());
        Ground ground = new Ground(1,8,1,7);
        map1.addWater(water);
        map1.addSol(ground);
        Worm w = new Worm("Noa", new Position(0, 9));
        map1.toAscii();
        try {
        map1.addWormAvecLettre(w);
        fail("Une exception aurait dû être levée !");
        } catch (IllegalStateException e) {
        assertTrue(e.getMessage().contains("Le worm ne peut être placé dans l'eau ou une case occupée"));
        }
    }

    @Test
    public void testWormApparaitSansSupport(){
        Map map1 = new Map(10,10);
        Water water = new Water(0,9,1,map1.getLength());
        Ground ground = new Ground(1,8,1,7);
        map1.addWater(water);
        map1.addSol(ground);
        Worm w = new Worm("Noa", new Position(5,5));
        map1.toAscii();
        try {
        map1.addWormAvecLettre(w);
        fail("Une exception aurait dû être levée !");
        } catch (IllegalStateException e) {
        assertTrue(e.getMessage().contains("Le verre doit se tenir sur un support pour apparaitre"));
        }
    }

    @Test 
    public void testIsObstacle(){
        Map map = new Map(5, 5);
        Obstacles a = new Obstacles(1,1,1,1);
        map.addObstacle(a);

        Position p1 = new Position(3, 2);
        Position p2 = new Position(1, 1); 

        assertTrue(map.isObstacle(p2), "Devrait détecter un obstacle à (3,2)");
        assertFalse(map.isObstacle(p1), "Pas d'obstacle à (1,1)");
    }

    @Test 
    public void testIsObstacle2(){
        Map map = new Map(5, 5);
        Ground ground = new Ground(2,1,1,1);
        map.addSol(ground);

        Position p1 = new Position(1, 2);
        Position p2 = new Position(2, 1); 

        assertTrue(map.isSol(p2), "Devrait détecter un obstacle à (2,1)");
        assertFalse(map.isSol(p1), "Pas d'obstacle à (1,2)");
    }

    @Test 
    public void testAddObstacle(){
        Map map = new Map(5, 5);
        Obstacles a = new Obstacles(2,1,2,3); // 2 de hauteur et 3 de longueur
        map.addObstacle(a);

        Position p0 = new Position(1, 2);
        Position p1 = new Position(1, 1);
        Position p2 = new Position(2, 1); 
        Position p3 = new Position(3, 1);
        Position p4 = new Position(2, 2);
        Position p5 = new Position(3, 2); 

        assertTrue(map.isObstacle(p2), "Devrait détecter un obstacle à (2,1)");
        assertTrue(map.isObstacle(p3), "Devrait détecter un obstacle à (3,1)");
        assertFalse(map.isObstacle(p1), "Pas d'obstacle à (1,1)");
        assertFalse(map.isObstacle(p0), "Pas d'obstacle à (1,2)");
        assertTrue(map.isObstacle(p4), "Devrait détecter un obstacle à (2,2)");
        assertTrue(map.isObstacle(p5), "Devrait détecter un obstacle à (3,2)");
    }

    @Test 
    public void testIsSol(){
        Map map = new Map(5, 5);
        Obstacles a = new Obstacles(2,1,1,1);
        map.addObstacle(a);

        Position p1 = new Position(1, 2);
        Position p2 = new Position(2, 1); 

        assertTrue(map.isObstacle(p2), "Devrait détecter un obstacle à (2,1)");
        assertFalse(map.isObstacle(p1), "Pas d'obstacle à (1,2)");
    }

    @Test 
    public void testAddSol(){
        Map map = new Map(5, 5);
        Ground ground = new Ground(2,1,2,3); // 2 de hauteur et 3 de longueur
        map.addSol(ground);

        Position p0 = new Position(1, 2);
        Position p1 = new Position(1, 1);
        Position p2 = new Position(2, 1); 
        Position p3 = new Position(3, 1);
        Position p4 = new Position(2, 2);
        Position p5 = new Position(3, 2); 

        assertTrue(map.isSol(p2), "Devrait détecter un sol à (2,1)");
        assertTrue(map.isSol(p3), "Devrait détecter un sol à (3,1)");
        assertFalse(map.isSol(p1), "Pas de sol à (1,1)");
        assertFalse(map.isSol(p0), "Pas de sol à (1,2)");
        assertTrue(map.isSol(p4), "Devrait détecter un sol à (2,2)");
        assertTrue(map.isSol(p5), "Devrait détecter un sol à (3,2)");
    }

    @Test 
    public void testIsWater(){
        Map map = new Map(5, 5);
        Water water = new Water(4,1,1,1);
        map.addWater(water);

        Position p1 = new Position(4, 2);
        Position p2 = new Position(4, 1); 

        assertTrue(map.isWater(p2), "Devrait détecter de l'eau à (4,1)");
        assertFalse(map.isWater(p1), "Pas d'eau à (4,2)");
    }

    @Test
    public void testAddWater(){
        Map map = new Map(5, 5);
        Water water = new Water(2,1,2,3); // 2 de hauteur et 3 de longueur
        map.addWater(water);

        Position p0 = new Position(1, 2);
        Position p1 = new Position(1, 1);
        Position p2 = new Position(2, 1); 
        Position p3 = new Position(3, 1);
        Position p4 = new Position(2, 2);
        Position p5 = new Position(3, 2); 

        assertTrue(map.isWater(p2), "Devrait détecter de l'eau à (2,1)");
        assertTrue(map.isWater(p3), "Devrait détecter de l'eau (3,1)");
        assertFalse(map.isWater(p1), "Pas d'eau à (1,1)");
        assertFalse(map.isWater(p0), "Pas d'eau à (1,2)");
        assertTrue(map.isWater(p4), "Devrait de l'eau à (2,2)");
        assertTrue(map.isWater(p5), "Devrait détecter de l'eau à (3,2)");
    }

    @Test 
    public void testIsInsideMap(){
        Map map = new Map(2,2);

        Position p1 = new Position(0,0);
        Position p2 = new Position(0,1);
        Position p3 = new Position(1,0);
        Position p4 = new Position(1,1);
        Position p5 = new Position(2,2);
        Position p6 = new Position(2,1);
        Position p7 = new Position(1,2);
        Position p8 = new Position(-1,0);

        assertTrue(map.isInsideMap(p1), "Devrait être dans la map à (0,0)");
        assertTrue(map.isInsideMap(p2), "Devrait être dans la map à (0,1)");
        assertTrue(map.isInsideMap(p3), "Devrait être dans la map à (1,0)");
        assertTrue(map.isInsideMap(p4), "Devrait être dans la map à (1,1)");
        assertFalse(map.isInsideMap(p5), "Pas dans la map à (2,2)");
        assertFalse(map.isInsideMap(p6), "Pas dans la map à (2,1)");
        assertFalse(map.isInsideMap(p7), "Pas dans la map à (1,2)");
        assertFalse(map.isInsideMap(p8), "Pas dans la map à (-1,0)");
    }

    @Test 
    public void testAddTrajectoire(){
        Map map = new Map(2,2);
        Position p1 = new Position(0,0);
        Position p2 = new Position(0,1);
        Position p3 = new Position(1,0);
        Position p4 = new Position(1,1);
        map.addPointDeTrajectoire(p1);
        map.addPointDeTrajectoire(p2);
        map.addPointDeTrajectoire(p3);
        map.addPointDeTrajectoire(p4);

        assertEquals('x',map.getMap()[p1.getPositionY()][p1.getPositionX()], " Le symbole doi être x en (0,0)");
        assertEquals('x',map.getMap()[p2.getPositionY()][p2.getPositionX()], " Le symbole doi être x en (0,1)");
        assertEquals('x',map.getMap()[p3.getPositionY()][p3.getPositionX()], " Le symbole doi être x en (1,0)");
        assertEquals('x',map.getMap()[p4.getPositionY()][p4.getPositionX()], " Le symbole doi être x en (1,1)");
    }

    @Test 
    public void testEffacerTrajectoire(){
        Map map = new Map(2,2);
        Position p1 = new Position(0,0);
        map.addPointDeTrajectoire(p1);
        Ground ground = new Ground(1,1,1,1);
        map.addSol(ground); 

        map.effacerTrajectoire();

        assertEquals('.', map.getMap()[p1.getPositionY()][p1.getPositionX()], "Le x doit s'effacer à (0,0)");
        assertEquals('=', map.getMap()[1][1], "Le sol ne doit pas bouger à (1,1)");
            
    }

    @Test
    public void testIsWorm(){
        Map map = new Map(2, 2); 
        Ground ground = new Ground(1, 1, 1, 1);
        map.addSol(ground);

        Position pworm = new Position(1, 0);
        Position p1 = new Position(1, 1);

        Worm noa = new Worm("noa", pworm);
        map.addWormAvecLettre(noa);

        assertTrue(map.isWorm(pworm), "Il y a un verre en position (1,0)");
        assertFalse(map.isWorm(p1), "Il n'y a pas de verre en (1,1)");

    }



}
