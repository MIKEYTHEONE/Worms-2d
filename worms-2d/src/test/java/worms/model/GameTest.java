package worms.model;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import worms.model.*;
import worms.model.maps.*;

public class GameTest {
    @Test
    public void testVictoireQuandEquipeVide() {
        Team rouges = new Team("Rouges");
        Team bleus = new Team("Bleus");
        rouges.addWorm(new Worm("Maxime", new Position(0, 0)));
        Worm w = new Worm("Noa", new Position(0, 0));
        w.subirDegats(200);
        bleus.addWorm(w);
        bleus.retirerMorts();
        assertTrue(bleus.getMembres().isEmpty());
    }
    @Test
    public void testAlternanceDesTours() {
        Team rouges = new Team("Rouges");
        Team bleus = new Team("Bleus");
        rouges.addWorm(new Worm("Sana", new Position(0, 0)));
        bleus.addWorm(new Worm("Rawoa", new Position(0, 0)));
        Game g = new Game(rouges, bleus);
        assertNotNull(g);
    }

    //
    // Test sur le changement des points au cour d'une partie
    //
    @Test
    public void calculScoreAjoutePtsScoreManche(){
        Map map = new Map(2,4);

        Ground ground = new Ground(0,1,1,4);

        map.addSol(ground);

        ArrayList<Worm> A = new ArrayList<>();
        ArrayList<Worm> B = new ArrayList<>();

        Team equipeA = new Team("equipe A", A);
        Team equipeB = new Team("equipe B", B);

        Worm a1 = new Worm("a1",new Position(0,0));
        Worm a2 = new Worm("a2",new Position(1,0));
        Worm b1 = new Worm("b1",new Position(2,0));
        Worm b2 = new Worm("b2",new Position(3,0));

        map.addWormAvecLettre(a1);
        map.addWormAvecLettre(a2);
        map.addWormAvecLettre(b1);
        map.addWormAvecLettre(b2);

        equipeA.addWorm(a1);
        equipeA.addWorm(a2);
        equipeB.addWorm(b1);
        equipeB.addWorm(b2);

        a1.subirDegats(100);

        Game game = new Game(equipeA,equipeB);

        game.calculScore();

        assertEquals(0, equipeA.getScore().getTeamScoreManche());
        assertEquals(1, equipeB.getScore().getTeamScoreManche());

        b1.subirDegats(100);

        game.calculScore();

        assertEquals(1, equipeA.getScore().getTeamScoreManche());
        assertEquals(1, equipeB.getScore().getTeamScoreManche());
    }

    @Test
    public void calculScoreAjoutePtsScoreManche2(){
        Map map = new Map(2,4);

        Ground ground = new Ground(0,1,1,4);

        map.addSol(ground);

        ArrayList<Worm> A = new ArrayList<>();
        ArrayList<Worm> B = new ArrayList<>();

        Team equipeA = new Team("equipe A", A);
        Team equipeB = new Team("equipe B", B);

        Worm a1 = new Worm("a1",new Position(0,0));
        Worm a2 = new Worm("a2",new Position(1,0));
        Worm b1 = new Worm("b1",new Position(2,0));
        Worm b2 = new Worm("b2",new Position(3,0));

        map.addWormAvecLettre(a1);
        map.addWormAvecLettre(a2);
        map.addWormAvecLettre(b1);
        map.addWormAvecLettre(b2);

        equipeA.addWorm(a1);
        equipeA.addWorm(a2);
        equipeB.addWorm(b1);
        equipeB.addWorm(b2);

        a1.subirDegats(100);
        a2.subirDegats(100);

        Game game = new Game(equipeA,equipeB);

        game.calculScore();

        assertEquals(0, equipeA.getScore().getTeamScoreManche());
        assertEquals(2, equipeB.getScore().getTeamScoreManche());
    }

    @Test
    public void calculScoreAjoutePtsScoreGlobal(){
        Map map = new Map(2,4);

        Ground ground = new Ground(0,1,1,4);

        map.addSol(ground);

        ArrayList<Worm> A = new ArrayList<>();
        ArrayList<Worm> B = new ArrayList<>();

        Team equipeA = new Team("equipe A", A);
        Team equipeB = new Team("equipe B", B);

        Worm a1 = new Worm("a1",new Position(0,0));
        Worm a2 = new Worm("a2",new Position(1,0));
        Worm b1 = new Worm("b1",new Position(2,0));
        Worm b2 = new Worm("b2",new Position(3,0));

        map.addWormAvecLettre(a1);
        map.addWormAvecLettre(a2);
        map.addWormAvecLettre(b1);
        map.addWormAvecLettre(b2);

        equipeA.addWorm(a1);
        equipeA.addWorm(a2);
        equipeB.addWorm(b1);
        equipeB.addWorm(b2);

        a1.subirDegats(100);

        Game game = new Game(equipeA,equipeB);

        game.calculScore();

        assertEquals(0, equipeA.getScore().getTeamScoreManche());
        assertEquals(1, equipeB.getScore().getTeamScoreManche());

        a2.subirDegats(100);

        game.calculScore();

        assertEquals(0, equipeA.getScore().getTeamScoreManche());
        assertEquals(2, equipeB.getScore().getTeamScoreManche());
        assertEquals(1, equipeB.getScore().getTeamScoreGlobal());
    }

    @Test
    public void testScoreMancheChangeAvecTourSuivant(){
        Map map = new Map(2,4);

        Ground ground = new Ground(0,1,1,4);

        map.addSol(ground);

        ArrayList<Worm> A = new ArrayList<>();
        ArrayList<Worm> B = new ArrayList<>();

        Team equipeA = new Team("equipe A", A);
        Team equipeB = new Team("equipe B", B);

        Worm a1 = new Worm("a1",new Position(0,0));
        Worm a2 = new Worm("a2",new Position(1,0));
        Worm b1 = new Worm("b1",new Position(2,0));
        Worm b2 = new Worm("b2",new Position(3,0));

        map.addWormAvecLettre(a1);
        map.addWormAvecLettre(a2);
        map.addWormAvecLettre(b1);
        map.addWormAvecLettre(b2);

        equipeA.addWorm(a1);
        equipeA.addWorm(a2);
        equipeB.addWorm(b1);
        equipeB.addWorm(b2);

        a1.subirDegats(100);

        Game game = new Game(equipeA,equipeB);

        game.tourSuivant();

        assertEquals(0, equipeA.getScore().getTeamScoreManche());
        assertEquals(1, equipeB.getScore().getTeamScoreManche());
    }

    @Test
    public void testScoreGlobalChangeAvecTourSuivant(){
        Map map = new Map(2,4);

        Ground ground = new Ground(0,1,1,4);

        map.addSol(ground);

        ArrayList<Worm> A = new ArrayList<>();
        ArrayList<Worm> B = new ArrayList<>();

        Team equipeA = new Team("equipe A", A);
        Team equipeB = new Team("equipe B", B);

        Worm a1 = new Worm("a1",new Position(0,0));
        Worm a2 = new Worm("a2",new Position(1,0));
        Worm b1 = new Worm("b1",new Position(2,0));
        Worm b2 = new Worm("b2",new Position(3,0));

        map.addWormAvecLettre(a1);
        map.addWormAvecLettre(a2);
        map.addWormAvecLettre(b1);
        map.addWormAvecLettre(b2);

        equipeA.addWorm(a1);
        equipeA.addWorm(a2);
        equipeB.addWorm(b1);
        equipeB.addWorm(b2);

        a1.subirDegats(100);
        a2.subirDegats(100);

        Game game = new Game(equipeA,equipeB);

        game.tourSuivant();
        
        assertEquals(0, equipeA.getScore().getTeamScoreManche());
        assertEquals(2, equipeB.getScore().getTeamScoreManche());
        assertEquals(1, equipeB.getScore().getTeamScoreGlobal());
    }

    //
    // Test get Equipe gagnante
    //

    @Test 
    public void testGetEquipeGagnante(){
        ArrayList<Worm> A = new ArrayList<>();
        ArrayList<Worm> B = new ArrayList<>();

        Team equipeA = new Team("equipe A", A);
        Team equipeB = new Team("equipe B", B);

        Worm a1 = new Worm("a1",new Position(0,0));
        Worm a2 = new Worm("a2",new Position(1,0));
        Worm b1 = new Worm("b1",new Position(2,0));
        Worm b2 = new Worm("b2",new Position(3,0));

        equipeA.addWorm(a1);
        equipeA.addWorm(a2);
        equipeB.addWorm(b1);
        equipeB.addWorm(b2);

        a1.subirDegats(100);
        a2.subirDegats(100);
        b1.subirDegats(100);

        Game game = new Game(equipeA,equipeB);

        game.retirerVersMorts();

        game.tourSuivant();

        assertEquals(equipeB, game.getEquipeGagnante());

    }


    
}