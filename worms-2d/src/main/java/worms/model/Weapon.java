
package worms.model;

import java.util.ArrayList;
import java.util.List;


public class Weapon {
    private final String nom;
    private final int degats;
    private final boolean retardement;
    private int munitionsDisponible;
    private final int rayon;

    private final float vitesseInitiale;
    private final float gravity;

    private static final float DEFAULT_VITESSE = 14.0f;
    private static final float DEFAULT_GRAVITY = 0.5f;

    public Weapon(String nom, int degats, boolean retardement, int munitions, int rayon, float vitesseInitiale, float gravity) {
        this.nom = nom;
        this.degats = degats;
        this.retardement = retardement;
        this.munitionsDisponible = Math.max(0, munitions);
        this.rayon = rayon;
        this.vitesseInitiale = vitesseInitiale;
        this.gravity = gravity;
    }

    public Weapon(String nom, int degats, boolean retardement, int munitions, int rayon) {
        this(nom, degats, retardement, munitions, rayon, DEFAULT_VITESSE, DEFAULT_GRAVITY);
    }

    /** 
     * @return int
     */
    public int getMunitions() {
        return this.munitionsDisponible;
    }

    /** 
     * @return String
     */
    public String getNom() {
        return this.nom;
    }

    /** 
     * @return int
     */
    public int getDegats() {
        return this.degats;
    }

    /** 
     * @return int
     */
    public int getRayon() {
        return this.rayon;
    }

    /** 
     * @return boolean
     */
    public boolean isRetardement() {
        return retardement;
    }

    /** 
     * @return float
     */
    public float getVitesseInitiale() {
        return vitesseInitiale;
    }

    /** 
     * @return float
     */
    public float getGravity() {
        return gravity;
    }

    /** 
     * @return boolean
     */
    public boolean peutTirer() {
        return munitionsDisponible > 0;
    }

    public void consommerMunition() {
        munitionsDisponible = Math.max(0, munitionsDisponible - 1);
    }

    /** 
     * @param depart
     * @param angleRad
     * @return ActiveShot
     */
    /*
     * Crée un projectile actif (en vol) à partir d'une position et d'un angle.
     * La consommation de munition fait partie du modèle.
     */

    public ActiveShot createShot(Position depart, float angleRad) {
        if (depart == null) return null;
        if (!peutTirer()) return null;

        float vx = (float) (Math.cos(angleRad) * vitesseInitiale);
        float vy = (float) (-Math.sin(angleRad) * vitesseInitiale);

        consommerMunition();
        return new ActiveShot(depart.getPositionX(), depart.getPositionY(), vx, vy, this);
    }

    /** 
     * @param depart
     * @param angleRad
     * @param world
     * @param panelW
     * @param panelH
     * @return List<Position>
     */
    /*
     * Calcule une trajectoire prévisionnelle (liste de positions) en utilisant :
     * - un angle en radians
     * - une vitesse initiale (pixels/tick)
     * - une gravité (pixels/tick^2)
     * - les collisions terrain/eau via CollisionWorld (GamePanel)
     */

    public List<Position> predictTrajectory (Position depart, float angleRad, CollisionWorld world, int panelW, int panelH) {

        List<Position> pts = new ArrayList<>();
        if (depart == null || world == null) return pts;

        float x = depart.getPositionX(); 
        float y = depart.getPositionY();

        float vx = (float) (Math.cos(angleRad) * vitesseInitiale);
        float vy = (float) (-Math.sin(angleRad) * vitesseInitiale);

        final int maxSteps = 220;

        for (int i = 0; i < maxSteps; i++) {
            vy += gravity;
            x += vx;
            y += vy;

            if (x < 0 || x >= panelW || y < 0 || y >= panelH) break;

            Rectangle probe = new Rectangle(new Position((int) x, (int) y), 2, 2);

            if (world.collideWithTerrain(probe) || world.collideWithWater(probe)) {
                pts.add(new Position((int) x, (int) y));
                break;
            }

            pts.add(new Position((int) x, (int) y));
        }

        return pts;
    }

    /** 
     * @return String
     */
    @Override
    public String toString() {
        return this.nom + "\n" + this.degats + "\n" + this.munitionsDisponible + "\n" + this.rayon ;
    }
}