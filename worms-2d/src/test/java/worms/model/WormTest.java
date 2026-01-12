package worms.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class WormTest {

    // ============================
    // Simple test CollisionWorld
    // ============================

    private static class TestWorld implements CollisionWorld {
        private final int groundY;

        public TestWorld(int groundY) {
            this.groundY = groundY;
        }

        @Override
        public int getGroundY(int x, int width, int startY) {
            return groundY;
        }

        @Override
        public boolean collideWithTerrain(Rectangle hitbox) {
            return hitbox.getBottom() >= groundY;
        }

        @Override
        public boolean collideWithWater(Rectangle hitbox) {
            return false;
        }
    }

    // ============================
    // Vie / Degats
    // ============================

    @Test
    public void testSubirDegatsReduitLaVie() {
        Worm w = new Worm("Maxime", new Position(0, 0));
        w.subirDegats(40);
        assertEquals(60, w.getVie());
    }

    @Test
    public void testVieNeDevientPasNegative() {
        Worm w = new Worm("Noa", new Position(0, 0));
        w.subirDegats(150);
        assertEquals(0, w.getVie());
    }

    @Test
    public void testEstMortRetourneVraiSiVieZero() {
        Worm w = new Worm("Sana", new Position(0, 0));
        w.subirDegats(120);
        assertTrue(w.estMort());
    }

    // ============================
    // Position / Hitbox sync
    // ============================

    @Test
    public void testPositionModifiable() {
        Worm w = new Worm("Rawoa", new Position(0, 0));
        w.setPosition(new Position(10, 5));
        assertEquals(10, w.getPosition().getPositionX());
        assertEquals(5, w.getPosition().getPositionY());
    }

    @Test
    public void testSetPositionMetAJourCollision() {
        Worm w = new Worm("Noa", new Position(0, 0));
        w.setPosition(new Position(7, 9));
        Rectangle r = w.getCollision();
        assertNotNull(r);
        assertEquals(7, r.getLeft());
        assertEquals(9, r.getTop());
    }

    @Test
    public void testConstructeurGuiSetHitboxCorrecte() {
        Worm w = new Worm("Abderrahman", new Position(0, 0), 45, 45);
        assertEquals(45, w.getHitboxWidth());
        assertEquals(45, w.getHitboxHeight());
    }

    // ============================
    // Equipe
    // ============================

    @Test
    public void testAssignationEquipe() {
        Team rouges = new Team("Red");
        Worm w = new Worm("Abderrahman", new Position(0, 0));
        w.setTeam(rouges);
        assertEquals(rouges, w.getTeam());
    }

    // ============================
    // Points d'action
    // ============================

    @Test
    public void testPtsActionInitialisesAuMax() {
        Worm w = new Worm("Sana", new Position(0, 0));
        assertEquals(10, w.getPtsAction());
    }

    @Test
    public void testConsommerPtsActionReduitLeCompteur() {
        Worm w = new Worm("Rawoa", new Position(0, 0));
        w.consommerPtsAction(3);
        assertEquals(7, w.getPtsAction());
    }

    @Test
    public void testDebutTourResetPtsAction() {
        Worm w = new Worm("Noa", new Position(0, 0));
        w.consommerPtsAction(6);
        assertEquals(4, w.getPtsAction());

        w.debutTour();
        assertEquals(10, w.getPtsAction());
    }

    // =================
    // Deplacement
    // =================

    @Test
    public void testDeplacerModifiePositionX() {
        Worm worm = new Worm("Worm", new Position(0, 0));
        worm.deplacer(4);
        assertEquals(4, worm.getPosition().getPositionX());
    }

    @Test
    public void MoveTestFalse() {
        Worm worm = new Worm("Worm", new Position(0, 0));
        // worm.move("dksof");
        assertTrue(worm.getPosition().getPositionY() == 0 && worm.getPosition().getPositionX() == 0);
    }

    // =========
    // Input
    // =========

    @Test
    public void testPressLeftActiveEtatMovingLeft() {
        Worm w = new Worm("Input", new Position(0, 0));
        w.pressLeft();

        assertTrue(w.isMovingLeft());
        assertFalse(w.isMovingRight());
        assertFalse(w.isFacingRight());
    }

    @Test
    public void testPressRightActiveEtatMovingRight() {
        Worm w = new Worm("Input2", new Position(0, 0));
        w.pressRight();

        assertTrue(w.isMovingRight());
        assertFalse(w.isMovingLeft());
        assertTrue(w.isFacingRight());
    }

    // ====================
    // update phisique
    // ====================

    @Test
    public void testUpdateFinitParGroundedSurSolPlat() {
        Worm w = new Worm("Phys", new Position(0, 0), 45, 45);
        TestWorld world = new TestWorld(200);
        for (int i = 0; i < 500 && !w.isGrounded(); i++) {
            w.update(world);
        }
        assertTrue(w.isGrounded());
        // Tolérance de 1px pour éviter les erreurs dues aux arrondis / snap collision
        assertTrue(Math.abs(w.getY() - (200 - 45)) <= 1);
    }

    @Test
    public void testRequestJumpFaitQuitterLeSol() {
        Worm w = new Worm("Jump", new Position(0, 0), 45, 45);
        TestWorld world = new TestWorld(200);
        for (int i = 0; i < 500 && !w.isGrounded(); i++) {
            w.update(world);
        }
        int groundedY = w.getY();
        assertTrue(w.isGrounded());
        w.requestJump();
        w.update(world);
        assertFalse(w.isGrounded());
        assertTrue(w.getY() < groundedY);
    }

}