package worms.model.experimental;

import java.util.Random;

public interface ProjectileFactory {
    // role de cette interface : cree des projectiles 
    ProjectileImpl createRandom(Random rnd);
}