package worms.view.gui;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import worms.model.Position;
import worms.model.Worm;

public class WormViewTest {

    @Test
    public void testRenderSizeMatchesModelHitbox() {
        // Vérifie que la taille d'affichage de la View correspond bien à la hitbox du Model.
        Worm model = new Worm("worm", new Position(0, 0), 45, 45);
        WormView view = new WormView(model,null);

        assertTrue(view.getRenderWidth() > 0);
        assertTrue(view.getRenderHeight() > 0);

        assertTrue(view.getRenderWidth() <= model.getHitboxWidth());
        assertTrue(view.getRenderHeight() <= model.getHitboxHeight());
    }

    @Test
    public void testViewReferencesSameModel() {
        // Vérifie que la View référence exactement le même objet Model passé au constructeur.
        Worm model = new Worm("worm", new Position(10, 20), 45, 45);
        WormView view = new WormView(model,null);
        assertSame(model, view.getmodel());
    }

    @Test
    public void testUpdateAnimationDoesNotThrow() {
        // Vérifie que la mise à jour de l'animation ne provoque pas d'erreur en contexte unitaire.
        Worm model = new Worm("worm", new Position(0, 0), 45, 45);
        WormView view = new WormView(model,null);
        assertDoesNotThrow(() -> view.updateAnimation());
    }
}

