package worms.model;

import java.util.List;

/*
 * Projectile "en vol" (instance active).
*/

public class ActiveShot {

    private float x, y;
    private float vx, vy;
    private boolean alive = true;

    private final Weapon weapon;

    public ActiveShot(float startX, float startY, float vx, float vy, Weapon weapon) {
        this.x = startX;
        this.y = startY;
        this.vx = vx;
        this.vy = vy;
        this.weapon = weapon;
    }

    /** 
     * @param world
     * @param enemyWorms
     */
    public void update(CollisionWorld world, List<Worm> enemyWorms) {
        if (!alive || world == null)
            return;

        /* Intégration simple par tick */
        vy += weapon.getGravity();
        x += vx;
        y += vy;

        /* Collision via un petit rectangle */
        Rectangle probe = getProbeRect();

        if (world.collideWithTerrain(probe) || world.collideWithWater(probe)) {
            alive = false;
            return;
        }

        if (enemyWorms != null) {
            for (Worm w : enemyWorms) {
                if (w == null || w.getCollision() == null)
                    continue;
                if (probe.overlap(w.getCollision())) {
                    /* Appliquer dégâts + explosion plus tard */
                    alive = false;
                    return;
                }
            }
        }
    }

    /** 
     * @return Rectangle
     */
    /*
     * Petite hitbox centrée sur le projectile.
     */

    public Rectangle getProbeRect() {
        return new Rectangle(new Position((int) x - 2, (int) y - 2), 4, 4);
    }

    /** 
     * @return boolean
     */
    public boolean isAlive() {
        return alive;
    }

    public void kill() {
        alive = false;
    }

    /** 
     * @return int
     */
    public int getX() {
        return (int) x;
    }

    /** 
     * @return int
     */
    public int getY() {
        return (int) y;
    }

    /** 
     * @return Weapon
     */
    public Weapon getWeapon() {
        return weapon;
    }

    public float getVx() {
        return vx;
    }

    public float getVy() {
        return vy;
    }
}