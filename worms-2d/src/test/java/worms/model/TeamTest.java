package worms.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

public class TeamTest {

    @Test
    public void testAddWormEtVieTotale() {
        Team rouges = new Team("Rouges");
        rouges.addWorm(new Worm("Maxime", new Position(0, 0)));
        rouges.addWorm(new Worm("Noa", new Position(5, 0)));

        assertEquals(2, rouges.nombreDeMembres());
        assertEquals(200, rouges.getVieTotale());
    }

    @Test
    public void testRetirerMortsFonctionne() {
        Team bleus = new Team("Bleus");
        Worm w1 = new Worm("A", new Position(0, 0));
        Worm w2 = new Worm("B", new Position(0, 0));
        bleus.addWorm(w1);
        bleus.addWorm(w2);

        w1.subirDegats(150);
        bleus.retirerMorts();

        List<Worm> membres = bleus.getMembres();
        assertEquals(1, membres.size());
        assertEquals("B", membres.get(0).getPseudo());
    }

    @Test
    public void testAddProjectileSansDoublon() {
        Team rouges = new Team("Rouges");
        Weapon bazooka = new Weapon("Bazooka", 40, false, 2, 5);
        assertTrue(rouges.addWeapon(bazooka));
        assertFalse(rouges.addWeapon(new Weapon("Bazooka", 30, false, 1, 5)));
    }

    @Test
    public void testInventaireAfficheSeulementArmesDisponibles() {
        Team rouges = new Team("Rouges");
        rouges.addWeapon(new Weapon("Grenade", 30, false, 0, 10));
        rouges.addWeapon(new Weapon("Missile", 40, false, 2, 8));

        assertEquals(2, rouges.getInventaire().size());
    }

}