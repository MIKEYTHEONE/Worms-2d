package worms.model.experimental;

import java.util.Random;

public class SimpleProjectileFactory implements ProjectileFactory {
    @Override
    public ProjectileImpl createRandom(Random rnd) { // on rajtera surement d'autres amres elle est a revoir 
        double roll = rnd.nextDouble();
        if (roll < 0.10) {
            return ProjectileImpl.dropPreset("Explosive");
        } else if (roll < 0.35) {
            return ProjectileImpl.dropPreset("Rocket");
        } else if (roll < 0.90) {
            return ProjectileImpl.dropPreset("Bullet");
        } else {
            return ProjectileImpl.dropPreset("Plasma");
        }
    }
}
