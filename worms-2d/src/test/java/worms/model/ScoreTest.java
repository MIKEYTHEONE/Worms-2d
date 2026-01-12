package worms.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import worms.model.Score;

public class ScoreTest{

    @Test 
    public void testAddPointScoreGlobal(){
        Score score = new Score();

        assertEquals(0, score.getTeamScoreGlobal(), "Le score doit être par défaut initialisé à 0");
        assertEquals(0, score.getTeamScoreManche(), "Le score doit être par défaut initialisé à 0");

        score.addPointScoreGlobal();

        assertEquals(1, score.getTeamScoreGlobal(), "Le score doit augmenter de 1");
        assertEquals(0, score.getTeamScoreManche(), "Le score doit être par défaut initialisé à 0");

        score.addPointScoreGlobal();

        assertEquals(2, score.getTeamScoreGlobal(), "Le score doit augmenter de 1");
        assertEquals(0, score.getTeamScoreManche(), "Le score doit être par défaut initialisé à 0");

    }

    @Test 
    public void testAddPointScoreManche(){
        Score score = new Score();

        assertEquals(0, score.getTeamScoreGlobal(), "Le score doit être par défaut initialisé à 0");
        assertEquals(0, score.getTeamScoreManche(), "Le score doit être par défaut initialisé à 0");

        score.addPointScoreManche(1);

        assertEquals(0, score.getTeamScoreGlobal(), "Le score doit être par défaut initialisé à 0");
        assertEquals(1, score.getTeamScoreManche(), "Le score doit augmenter de 1");

        score.addPointScoreManche(3);

        assertEquals(0, score.getTeamScoreGlobal(), "Le score doit être par défaut initialisé à 0");
        assertEquals(4, score.getTeamScoreManche(), "Le score doit augmenter de 3");

    }

    @Test 
    public void testResetScoreManche(){
        Score score = new Score();

        assertEquals(0, score.getTeamScoreGlobal(), "Le score doit être par défaut initialisé à 0");
        assertEquals(0, score.getTeamScoreManche(), "Le score doit être par défaut initialisé à 0");

        score.addPointScoreManche(1);

        assertEquals(0, score.getTeamScoreGlobal(), "Le score doit être par défaut initialisé à 0");
        assertEquals(1, score.getTeamScoreManche(), "Le score doit augmenter de 1");

        score.addPointScoreManche(3);

        assertEquals(0, score.getTeamScoreGlobal(), "Le score doit être par défaut initialisé à 0");
        assertEquals(4, score.getTeamScoreManche(), "Le score doit augmenter de 3");

        score.addPointScoreGlobal();

        assertEquals(1, score.getTeamScoreGlobal(), "Le score doit augmenter de 1");
        assertEquals(4, score.getTeamScoreManche(), "Le score doit rester à 4");

        score.resetScoreManche();

        assertEquals(1, score.getTeamScoreGlobal(), "Le score doit rester à 1");
        assertEquals(0, score.getTeamScoreManche(), "Le score doit revenir à 0");

    }

}
    