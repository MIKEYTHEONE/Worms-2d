package worms.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class WeaponTest {

    @Test
    public void testFaireDegatsFonctionne() {
        Worm cible = new Worm("Tom", new Position(0, 0));
        Weapon w = new Weapon("Bazooka", 40, false, 2, 2);

        /* Simulation d'un tir : on consomme une munition puis on applique les dégâts */
        assertTrue(w.peutTirer());
        w.consommerMunition();
        cible.subirDegats(w.getDegats());

        assertEquals(60, cible.getVie());
        assertEquals(1, w.getMunitions());
    }

    @Test
    public void testFaireDegatsEpuiseLesMunitions() {
        Worm cible = new Worm("Leo", new Position(0, 0));
        Weapon w = new Weapon("Grenade", 30, false, 1, 4);

        assertTrue(w.peutTirer());

        /* Premier tir */
        w.consommerMunition();
        cible.subirDegats(w.getDegats());

        assertEquals(0, w.getMunitions());
        assertFalse(w.peutTirer());

        /* Un "second tir" est impossible côté modèle car plus de munitions */
        if (w.peutTirer()) {
            w.consommerMunition();
            cible.subirDegats(w.getDegats());
        }
        assertEquals(0, w.getMunitions());
    }

    @Test
    public void testToStringContientNomEtDegats() {
        Weapon p = new Weapon("Missile", 50, true, 3, 3);
        String result = p.toString();
        assertTrue(result.contains("Missile"));
        assertTrue(result.contains("50"));
    }
}
