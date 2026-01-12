package worms.model;

import java.util.HashMap;

import worms.model.maps.Map;
import worms.model.maps.Obstacles;

public class Worm {
    /**
     * Cette classe représente le ver dans sa logique. Un ver a une position, un nom
     * (non-modifiable),
     * une équipe null par défaut, une vie et une hitbox de type Rectangle
     * 
     */
    private Position position;
    private final String pseudo;
    private Team equipe = null;
    private int vie;
    private Rectangle collision;
    private static final int max_ptsAction = 10;
    private int ptsAction;

    private int speed = 2;

    private int hitboxWidth = 2;
    private int hitboxHeight = 5;

    private float velocityY = 0f;
    private final float gravity = 0.5f;
    private float yReminder = 0f;

    private boolean grounded = false;
    private boolean facingRight = true;

    private boolean leftPressed = false;
    private boolean rightPressed = false;
    private boolean jumpRequested = false;
    private boolean isIa = false;

    private static final int MAX_STEP_HEIGHT = 8;

    // munitions par ver
    private final java.util.Map<String, Integer> ammoByWeapon = new HashMap<>();

    public Worm(String pseudo, Position position) {
        this.pseudo = pseudo;
        this.vie = 100;
        this.position = position;
        this.collision = new Rectangle(this.position, hitboxWidth, hitboxHeight);
        this.ptsAction = max_ptsAction; // nombre de pts d'action du verre
    }

    public Worm(String pseudo, Position position, int hitboxWidth, int hitboxHeight) {
        this.pseudo = pseudo; // pseudo du verre
        this.position = position; // position du verre
        this.vie = 100; // points de vie du verre

        this.hitboxWidth = hitboxWidth;
        this.hitboxHeight = hitboxHeight;

        this.collision = new Rectangle(this.position, hitboxWidth, hitboxHeight); // hitbox du verre
        this.ptsAction = max_ptsAction; // nombre de pts d'action du verre à chaque début de tour

    }

    public Worm(String pseudo, Position position, Team team, int vie, int ptsAction, int hitboxWidth,
            int hitboxHeight) {
        this.pseudo = pseudo; // pseudo du verre
        this.position = position; // position du verre
        this.equipe = team; // équipe dans laquelle est le verre
        this.vie = vie; // points de vie du verre
        this.hitboxWidth = hitboxWidth;
        this.hitboxHeight = hitboxHeight;
        this.collision = new Rectangle(this.position, hitboxWidth, hitboxHeight); // hitbox du verre
        this.ptsAction = max_ptsAction; // nombre de pts d'action du verre à chaque début de tour

    }

    public void resizeHitbox(int newW, int newH) {
        newW = Math.max(1, newW);
        newH = Math.max(1, newH);

        if (newW == hitboxWidth && newH == hitboxHeight)
            return;

        int oldW = hitboxWidth;
        int oldH = hitboxHeight;

        int x = getX();
        int y = getY();

      
        int bottom = y + oldH;
        y = bottom - newH;
        
        x = x + (oldW - newW) / 2;

        hitboxWidth = newW;
        hitboxHeight = newH;

        this.position = new Position(x, y);
        this.collision = new Rectangle(this.position, hitboxWidth, hitboxHeight);
    }

    // helpers munitions par ver
    private static String normWeaponKey(String nom) {
        return (nom == null) ? "" : nom.trim().toLowerCase();
    }

    public void setAmmo(String weaponName, int amount) {
        ammoByWeapon.put(normWeaponKey(weaponName), Math.max(0, amount));
    }

    public int getAmmo(String weaponName) {
        return ammoByWeapon.getOrDefault(normWeaponKey(weaponName), 0);
    }

    public boolean consumeAmmo(String weaponName, int amount) {
        String k = normWeaponKey(weaponName);
        int have = ammoByWeapon.getOrDefault(k, 0);
        if (have < amount)
            return false;
        ammoByWeapon.put(k, have - amount);
        return true;
    }

    /**
     * @param isIa
     */
    public void setIa(boolean isIa) {
        this.isIa = isIa;
    }

    /**
     * @return isIa
     */
    public boolean isIa() {
        return isIa;
    }

    /**
     * @param null
     *             remet les pts d'action du verre au début de son tour
     */
    public void debutTour() {
        this.ptsAction = max_ptsAction;
    }

    /**
     * @param null
     * @return les points d'action du verre
     */
    public int getPtsAction() {
        return this.ptsAction;
    }

    /**
     * @param null
     * @return points de vie du verre
     */
    public int getVie() {
        return this.vie;
    }

    /**
     * @param null
     * @return pseudo
     */
    public String getPseudo() {
        return this.pseudo;
    }

    /**
     * @param null
     * @return renvoie true si le verre n'a plus de vie
     */
    public boolean estMort() {
        return this.vie <= 0;
    }

    /**
     * @param null
     * @return Position
     */
    public Position getPosition() { // getteur qui retourne la position du verre
        return this.position;
    }

    /**
     * @param null
     */
    public void setPosition(Position p) { // change la position du ver et du rectangle en même temps
        this.position = p;
        if (this.collision != null) {
            this.collision.setPosition(p);
        }
    }

    /**
     * @param degats
     * @return Team
     */
    public Team getTeam() { // getteur qui retourne l'équipe du verre
        return this.equipe;
    }

    /**
     * @param degats
     */
    public void setTeam(Team t) { // setteur qui met le verre dans l'équipe désignée
        this.equipe = t;
    }

    /**
     * @param degats
     */
    public void subirDegats(int degats) {
        this.vie = Math.max(0, this.vie - degats);
    }

    /**
     * @param cout
     */
    public void consommerPtsAction(int cout) {
        this.ptsAction = this.ptsAction - cout;
    }

    /**
     * @param dx
     * @param map
     */
    public void deplacer(int dx, Map map) {
        int newX = this.position.getPositionX() + dx;
        if (newX < 0 || newX >= map.getLength()) { // Si la position souhaitée est en dehors des limites de la map
            System.out.println("Déplacement impossible : en dehors des limites !");
            return;
        }
        this.position.deplacer(dx, 0); // Déplacement de la position du ver
        if (this.collision != null) {
            this.collision.translate(dx, 0); // Déplacement de la hitbox
        }
    }

    /**
     * @param dx
     */
    public void deplacer(int dx) {
        this.position.deplacer(dx, 0); // Déplacement de la position du ver
        if (this.collision != null) {
            this.collision.translate(dx, 0); // Déplacement de la hitbox
        }
        printworm();
    }

    public void printworm() {
        for (int i = 0; i < position.getPositionX(); i++) {
            System.out.print(" ");
        }
        for (int j = 0; j < position.getPositionY(); j++) {
            System.out.print("\n");
        }
        System.out.print(pseudo);

    }

    /**
     * @return collision
     */
    public Rectangle getCollision() {
        return this.collision;
    }

    /**
     * @param collision
     * 
     */
    public void setCollision(Rectangle collision) {
        this.collision = collision;
        if (this.collision != null && this.position != null) {
            this.collision.setPosition(this.position);
        }
    }

    /**
     * @param o
     * @return boolean
     */
    public boolean collide(Obstacles o) {
        return this.collision != null && this.collision.overlap(o.getCollide()); // renvoie True si le worm touche un
                                                                                 // obstacle
    }

    /**
     * @param worm
     * @return boolean
     */
    public boolean collide(Worm worm) {
        return this.collision != null
                && worm != null
                && worm.collision != null
                && this.collision.overlap(worm.collision); // renvoie True si un ver touche un autre ver
    }

    public void pressLeft() {
        leftPressed = true;
        rightPressed = false;
        facingRight = false;
    }

    public void pressRight() {
        rightPressed = true;
        leftPressed = false;
        facingRight = true;
    }

    public void releaseLeft() {
        leftPressed = false;
    }

    public void releaseRight() {
        rightPressed = false;
    }

    public void requestJump() {
        jumpRequested = true;
    }

    // reset des entrées (utile fin de tour pour éviter le "glissement")
    public void resetInput() {
        leftPressed = false;
        rightPressed = false;
        jumpRequested = false;
    }

    /**
     * @param world
     */
    public void update(CollisionWorld world) {
        if (world == null || collision == null)
            return;

        if (jumpRequested && grounded) {
            velocityY = -10f;
            grounded = false;
        }
        jumpRequested = false;

        int dx = 0;
        if (leftPressed)
            dx -= speed;
        if (rightPressed)
            dx += speed;

        int oldX = getX();
        int oldY = getY();

        if (dx != 0) {
            setPosition(new Position(oldX + dx, oldY));

            Rectangle upperProbe = buildUpperProbe(dx);

            if (upperProbe != null && world.collideWithTerrain(upperProbe)) {
                setPosition(new Position(oldX, oldY));
            } else {

                if (world.collideWithTerrain(collision)) {
                    boolean stepped = false;

                    for (int i = 0; i < MAX_STEP_HEIGHT; i++) {
                        setPosition(new Position(getX(), getY() - 1));
                        if (!world.collideWithTerrain(collision)) {
                            stepped = true;
                            break;
                        }
                    }

                    if (!stepped) {
                        setPosition(new Position(oldX, oldY));
                    }
                }
            }
        }

        if (grounded) {

            velocityY = 0f;
            yReminder = 0f;

            if (!checkGround(world)) {
                grounded = false;
            }
        } else {
            velocityY += gravity;
            yReminder += velocityY;

            int dy = (int) yReminder;
            yReminder -= dy;

            moveVertical(dy, world);

            if (!grounded && velocityY >= 0f && checkGround(world)) {
                grounded = true;
                velocityY = 0f;
                yReminder = 0f;
            }
        }

        if (world.collideWithWater(collision)) {
            if (!estMort()) {
                subirDegats(getVie()); // Le ver meurt instantanément en touchant l'eau
                resetInput();
            }
            return;
        }
    }

    /**
     * @param world
     * @return int
     */
    private int getGroundYFeet(CollisionWorld world) {
        int footInset = Math.max(0, hitboxWidth / 4);
        int footWidth = Math.max(1, hitboxWidth - footInset * 2);
        return world.getGroundY(getX() + footInset, footWidth, getY() + hitboxHeight);
    }

    /**
     * @param dx
     * @return Rectangle
     */
    private Rectangle buildUpperProbe(int dx) {
        int sliceWidth = 4;
        int upperHeight = Math.max(8, hitboxHeight / 2);

        int probeX = (dx > 0) ? collision.getRight() - sliceWidth / 2 : collision.getLeft() - sliceWidth / 2;

        int probeY = collision.getTop();

        return new Rectangle(new Position(probeX, probeY), sliceWidth, upperHeight);
    }

    /**
     * @param dy
     * @param world
     */
    private void moveVertical(int dy, CollisionWorld world) {
        if (dy == 0)
            return;

        int step = (dy > 0) ? 1 : -1;
        int amount = Math.abs(dy);

        for (int i = 0; i < amount; i++) {
            setPosition(new Position(getX(), getY() + step));

            if (world.collideWithTerrain(collision)) {
                setPosition(new Position(getX(), getY() - step));

                if (step > 0)
                    grounded = true;

                velocityY = 0f;
                yReminder = 0f;
                return;
            }
        }
    }

    /**
     * @param world
     * @return boolean
     */
    private boolean checkGround(CollisionWorld world) {

        Rectangle feetProbe = new Rectangle(
                new Position(getX(), getY() + hitboxHeight - 1),
                hitboxWidth,
                2);
        return world.collideWithTerrain(feetProbe);
    }

    /**
     * @return la position horizontale du verre
     */
    public int getX() {
        return position.getPositionX();
    }

    /**
     * @return la position verticale du verre
     */
    public int getY() {
        return position.getPositionY();
    }

    /**
     * @return grounded
     */
    public boolean isGrounded() {
        return grounded;
    }

    /**
     * @return facingRight
     */
    public boolean isFacingRight() {
        return facingRight;
    }

    /**
     * @return leftPressed
     */
    public boolean isMovingLeft() {
        return leftPressed;
    }

    /**
     * @return rightPressed
     */
    public boolean isMovingRight() {
        return rightPressed;
    }

    /**
     * @return hitboxWidth
     */
    public int getHitboxWidth() {
        return hitboxWidth;
    }

    /**
     * @return hitboxHeight
     */
    public int getHitboxHeight() {
        return hitboxHeight;
    }

    /**
     * @return String du verre
     */
    @Override
    public String toString() {
        return pseudo + "\n"
                + position.toString() + "\n" + vie + "\n" + ptsAction;
    }
}