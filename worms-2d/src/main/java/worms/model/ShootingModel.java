package worms.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class ShootingModel {

    private boolean aiming = false;
    private float aimAngleRad = 0f;

    private List<Position> aimPreview = Collections.emptyList();

    // le Rifle peut avoir plusieurs tirs actifs en même temps
    private final List<ShotState> activeShots = new ArrayList<>();

    // cadence Rifle (anti-lag / anti-spam)
    private int rifleCooldownTicks = 0;
    private static final int RIFLE_COOLDOWN_TICKS = 2;

    private ShotState activeShot = null;

    private static final float DEFAULT_PROJECTILE_GRAVITY = 0.5f;
    private static final float DEFAULT_PROJECTILE_SPEED = 14.0f;
    private static final int PREVIEW_MAX_STEPS = 140;

    private Weapon selectedWeapon = null;

    /* ----- Animation arme (sprites 0..10) ----- */
    private static final int WEAPON_ANIM_MAX_FRAME = 10;
    private static final int WEAPON_ANIM_TICKS_PER_FRAME = 2;

    private boolean weaponFiring = false;
    private int weaponFrame = 0;
    private int weaponTickCounter = 0;

    /* ---- Géométrie (main + canon) ---- */
    // Position de la main sur le worm (ratios basés sur hitbox)
    private static final float HAND_X_RIGHT_RATIO = 0.60f;
    private static final float HAND_X_LEFT_RATIO = 0.40f;
    private static final float HAND_Y_RATIO = 0.62f;

    // Longueur du canon en pixels (basée sur la largeur du worm)
    private static final float BARREL_LEN_RATIO = 0.62f;

    private static final int DEFAULT_EXPLOSION_RADIUS = 18;

    // --- Knockback tuning (px) ---

    private static final float KB_MIN_PUSH = 12f;
    private static final float KB_MIN_LIFT = 20f;

    // Grenade = faible
    private static final float KB_GRENADE_PUSH = 55f;
    private static final float KB_GRENADE_LIFT = 90f;

    // Bazooka = fort
    private static final float KB_BAZOOKA_PUSH = 85f;
    private static final float KB_BAZOOKA_LIFT = 140f;

    // Dynamite = très fort
    private static final float KB_DYNAMITE_PUSH = 120f;
    private static final float KB_DYNAMITE_LIFT = 190f;

    private int aimTargetX = 0;
    private int aimTargetY = 0;

    private static final int DYNAMITE_FUSE_MIN_TICKS = 60;
    private static final int DYNAMITE_FUSE_MAX_TICKS = 120;
    private static final Random DYNAMITE_RNG = new Random();

    /**
     * @return int
     */
    public int getAimTargetX() {
        return aimTargetX;
    }

    /**
     * @return int
     */
    public int getAimTargetY() {
        return aimTargetY;
    }

    /**
     * @return boolean
     */
    public boolean isAiming() {
        return aiming;
    }

    /**
     * @return boolean
     */
    private boolean isRifleWeaponSelected() {
        if (selectedWeapon == null)
            return false;
        String n = selectedWeapon.getNom();
        if (n == null)
            return false;
        n = n.toLowerCase();
        return n.contains("rifle") || n.contains("fusil");
    }

    /**
     * @return boolean
     */
    private boolean isGrenadeWeaponSelected() {
        if (selectedWeapon == null)
            return false;
        String n = selectedWeapon.getNom();
        if (n == null)
            return false;
        n = n.toLowerCase();
        return n.contains("grenade");
    }

    /**
     * @return boolean
     */
    private boolean isDynamiteWeaponSelected() {
        if (selectedWeapon == null)
            return false;
        String n = selectedWeapon.getNom();
        if (n == null)
            return false;
        n = n.toLowerCase();
        return n.contains("dynamite");
    }

    /**
     * @return boolean
     */
    private boolean isBazookaWeaponSelected() {
        if (selectedWeapon == null)
            return false;
        String n = selectedWeapon.getNom();
        if (n == null)
            return false;
        n = n.toLowerCase();
        return n.contains("bazooka");
    }

    /**
     * @return boolean
     */
    public boolean isCursorAimWeaponSelected() {
        return isRifleWeaponSelected() || isBazookaWeaponSelected();
    }

    /**
     * @param v
     * @param lo
     * @param hi
     * @return float
     */
    private static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private void clampRifleAngle() {
        float min = (float) (Math.PI / 4.0);
        float max = (float) (3.0 * Math.PI / 4.0);
        aimAngleRad = clamp(aimAngleRad, min, max);
    }

    /**
     * @param weapon
     */
    public void cmdSelectWeapon(Weapon weapon) {
        /* Permet de choisir l'arme active sans tirer */
        this.selectedWeapon = weapon;
    }

    /**
     * @return Weapon
     */
    public Weapon getSelectedWeapon() {
        return selectedWeapon;
    }

    /**
     * @return float
     */
    public float getAimAngleRad() {
        return aimAngleRad;
    }

    /**
     * @return int
     */
    public int getWeaponAnimFrame() {
        return weaponFrame;
    }

    /**
     * @param worm
     * @return Position
     */
    public Position getMuzzlePosition(Worm worm) {
        if (worm == null)
            return new Position(0, 0);

        Position hand = getHandPosition(worm);

        float barrelLen = Math.max(8f, worm.getHitboxWidth() * BARREL_LEN_RATIO);

        float dirX = (float) Math.cos(aimAngleRad);
        float dirY = (float) -Math.sin(aimAngleRad);

        int mx = (int) (hand.getPositionX() + dirX * barrelLen);
        int my = (int) (hand.getPositionY() + dirY * barrelLen);

        return new Position(mx, my);
    }

    /**
     * @param worm
     * @param mouseX
     * @param mouseY
     */
    public void cmdAim(Worm worm, int mouseX, int mouseY) {
        if (worm == null)
            return;

        boolean rifle = isRifleWeaponSelected();
        boolean bazooka = isBazookaWeaponSelected();
        boolean cursorAim = (rifle || bazooka);

        // on autorise l'aim en continu pour le Rifle même si des balles sont encore en
        // vol
        if (hasActiveShot() && !cursorAim)
            return;

        aiming = true;

        aimTargetX = mouseX;
        aimTargetY = mouseY;

        Position muzzle = getMuzzlePosition(worm);

        float dx = mouseX - muzzle.getPositionX();
        float dy = mouseY - muzzle.getPositionY();

        if (!cursorAim) {
            // grenades etc (arc aim)
            if (worm.isFacingRight()) {
                if (dx < 0f)
                    dx = 0.001f;
            } else {
                if (dx > 0f)
                    dx = -0.001f;
            }

            aimAngleRad = (float) Math.atan2(-dy, dx);
            return;
        }

        // ===== Rifle + Bazooka (cursor aim) =====
        // évite une direction nulle si le curseur est exactement sur l'arme
        if (Math.abs(dx) < 0.0001f && Math.abs(dy) < 0.0001f)
            dx = 0.001f;

        float localDx = dx;
        if (!worm.isFacingRight()) {
            localDx = -localDx;
        }

        float angleFromVertical = (float) Math.atan2(localDx, -dy); // 0=haut, PI/2=droite
        float min = (float) (Math.PI / 4.0); // 45°
        float max = (float) (3.0 * Math.PI / 4.0); // 135°
        angleFromVertical = clamp(angleFromVertical, min, max);

        // conversion vers ton système (0=droite, PI/2=haut)
        aimAngleRad = (float) (Math.PI / 2.0 - angleFromVertical);

        if (!worm.isFacingRight()) {
            aimAngleRad = (float) (Math.PI - aimAngleRad);
        }
    }

    public void cmdStopAim() {
        aiming = false;
        aimPreview = Collections.emptyList();
    }

    /**
     * @param worm
     */
    public void cmdFire(Worm worm) {
        if (worm == null)
            return;

        boolean rifle = isRifleWeaponSelected();
        boolean grenade = isGrenadeWeaponSelected();
        boolean bazooka = isBazookaWeaponSelected();
        boolean dynamite = isDynamiteWeaponSelected();

        // armes normales = 1 tir à la fois ; Rifle = multi-tirs + cooldown
        if (!rifle && hasActiveShot())
            return;

        // autres armes non-rifle: 1 tir à la fois
        if (!rifle && !bazooka && hasActiveShot())
            return;

        if (rifle) {
            if (rifleCooldownTicks > 0)
                return;
            rifleCooldownTicks = RIFLE_COOLDOWN_TICKS;
        }

        if (!rifle && !bazooka) {
            clampAngleToFacing(worm);
        }

        Position muzzle = getMuzzlePosition(worm);

        /* Utilise les paramètres de l'arme si disponible */
        float speed = (selectedWeapon != null) ? selectedWeapon.getVitesseInitiale() : DEFAULT_PROJECTILE_SPEED;

        float vx = (float) (Math.cos(aimAngleRad) * speed);
        float vy = (float) (-Math.sin(aimAngleRad) * speed);

        if (rifle) {
            if (!worm.consumeAmmo("Rifle", 1)) {
                return;
            }
        } else if (grenade) {
            if (!worm.consumeAmmo("Grenade", 1)) {
                return;
            }
        } else if (dynamite) {
            if (!worm.consumeAmmo("Dynamite", 1)) {
                return;
            }
        } else if (bazooka) {
            if (!worm.consumeAmmo("Bazooka", 1)) {
                return;
            }
        } else {
            if (selectedWeapon != null && !selectedWeapon.peutTirer()) {
                return;
            }
        }

        boolean rifleLike = (rifle || bazooka);

        boolean useGravity = !rifleLike;
        boolean destroyTerrain = !rifle;
        int damage = (selectedWeapon != null) ? selectedWeapon.getDegats() : 0;

        // on stocke la gravité/rayon dans le tir pour ne pas dépendre d'un
        // éventuel changement d'arme
        float shotGravity = useGravity
                ? ((selectedWeapon != null) ? selectedWeapon.getGravity() : DEFAULT_PROJECTILE_GRAVITY)
                : 0f;
        int shotRadius = (selectedWeapon != null) ? selectedWeapon.getRayon() : DEFAULT_EXPLOSION_RADIUS;

        String weaponKey = (selectedWeapon != null && selectedWeapon.getNom() != null)
                ? selectedWeapon.getNom().trim().toLowerCase()
                : "";

        ShotState newShot = new ShotState(
                muzzle.getPositionX(),
                muzzle.getPositionY(),
                vx, vy,
                useGravity,
                destroyTerrain,
                damage,
                shotGravity,
                shotRadius,
                weaponKey);

        // multi-tirs Rifle / sinon on remplace le tir courant
        if (rifle) {
            activeShots.add(newShot);
        } else {
            activeShots.clear();
            activeShots.add(newShot);
        }

        // consommation munition
        if (selectedWeapon != null && !grenade && !bazooka && !dynamite) {
            selectedWeapon.consommerMunition();
        }

        weaponFiring = true;
        weaponFrame = 0;
        weaponTickCounter = 0;

        aiming = false;
        aimPreview = Collections.emptyList();
    }

    public void resetShot() {
        // reset de tous les tirs
        activeShots.clear();
    }

    private static int takeWholePixels(float v) {
        return (v >= 0f) ? (int) Math.floor(v) : (int) Math.ceil(v);
    }

    private void tickKnockbacks(CollisionWorld world) {
        for (int i = knockbacks.size() - 1; i >= 0; i--) {
            KnockbackState st = knockbacks.get(i);
            if (st == null || st.worm == null || st.ticksLeft <= 0) {
                knockbacks.remove(i);
                continue;
            }

            Worm w = st.worm;

            st.vy += st.gravity;

            st.remX += st.vx;
            st.remY += st.vy;

            int moveX = takeWholePixels(st.remX);
            int moveY = takeWholePixels(st.remY);

            st.remX -= moveX;
            st.remY -= moveY;

            int ww = Math.max(1, w.getHitboxWidth());
            int wh = Math.max(1, w.getHitboxHeight());

            int sx = Integer.signum(moveX);
            for (int px = 0; px < Math.abs(moveX); px++) {
                int nx = w.getX() + sx;
                int ny = w.getY();
                Rectangle hb = new Rectangle(new Position(nx, ny), ww, wh);
                if (world.collideWithTerrain(hb) || world.collideWithWater(hb)) {
                    st.vx = 0f;
                    st.remX = 0f;
                    break;
                }
                w.setPosition(new Position(nx, ny));
            }

            int sy = Integer.signum(moveY);
            for (int py = 0; py < Math.abs(moveY); py++) {
                int nx = w.getX();
                int ny = w.getY() + sy;
                Rectangle hb = new Rectangle(new Position(nx, ny), ww, wh);
                if (world.collideWithTerrain(hb) || world.collideWithWater(hb)) {
                    st.vy = 0f;
                    st.remY = 0f;
                    break;
                }
                w.setPosition(new Position(nx, ny));
            }

            st.vx *= st.damping;
            st.vy *= st.damping;

            st.ticksLeft--;

            if (Math.abs(st.vx) < 0.08f && Math.abs(st.vy) < 0.08f) {
                knockbacks.remove(i);
            }
        }
    }

    /**
     * @param world
     * @param boundsW
     * @param boundsH
     * @param activeWorm
     * @param enemyTeam
     */
    public void tick(CollisionWorld world, int boundsW, int boundsH, Worm activeWorm, Team enemyTeam) {
        if (world == null)
            return;

        // décrémente le cooldown Rifle à chaque tick
        if (rifleCooldownTicks > 0)
            rifleCooldownTicks--;

        if (activeWorm != null && !aiming && !hasActiveShot()) {
            clampAngleToFacing(activeWorm);
        }

        if (aiming && !hasActiveShot() && activeWorm != null) {
            if (isRifleWeaponSelected() || isBazookaWeaponSelected()) {
                aimPreview = Collections.emptyList();
            } else {
                recomputePreview(world, boundsW, boundsH, activeWorm, enemyTeam);
            }
        } else if (!aiming) {
            aimPreview = Collections.emptyList();
        }

        // update de tous les tirs actifs
        if (hasActiveShot()) {
            for (int i = activeShots.size() - 1; i >= 0; i--) {
                ShotState s = activeShots.get(i);
                if (s == null || !s.alive) {
                    activeShots.remove(i);
                    continue;
                }
                updateShot(world, boundsW, boundsH, enemyTeam, s);
                if (!s.alive) {
                    activeShots.remove(i);
                }
            }
        }

        tickKnockbacks(world);

        if (weaponFiring) {
            weaponTickCounter++;
            if (weaponTickCounter >= WEAPON_ANIM_TICKS_PER_FRAME) {
                weaponTickCounter = 0;
                weaponFrame++;
                if (weaponFrame >= WEAPON_ANIM_MAX_FRAME) {
                    weaponFrame = WEAPON_ANIM_MAX_FRAME;
                    weaponFiring = false;
                }
            }
        } else {
            weaponFrame = 0;
        }
    }

    /**
     * @return List<Position>
     */
    public List<Position> getAimPreview() {
        return aimPreview;
    }

    /**
     * @return boolean
     */
    public boolean hasActiveShot() {
        // au moins un tir vivant
        for (ShotState s : activeShots) {
            if (s != null && s.alive)
                return true;
        }
        return false;
    }

    /**
     * @return int
     */
    public int getShotX() {
        // compat — renvoie le premier tir vivant
        for (ShotState s : activeShots) {
            if (s != null && s.alive)
                return (int) s.x;
        }
        return 0;
    }

    /**
     * @return int
     */
    public int getShotY() {
        // compat — renvoie le premier tir vivant
        for (ShotState s : activeShots) {
            if (s != null && s.alive)
                return (int) s.y;
        }
        return 0;
    }

    public List<String> getAllShotTypes() {
        List<String> types = new ArrayList<>();
        for (ShotState s : activeShots) {
            if (s != null && s.alive) {
                types.add(s.weaponKey);
            }
        }
        return types;
    }

    /**
     * @return List<List<Position>>
     */
    // trails de tous les tirs (pour afficher toutes les balles du Rifle)
    public List<List<Position>> getAllShotTrails() {
        List<List<Position>> all = new ArrayList<>();
        for (ShotState s : activeShots) {
            if (s != null && s.alive && s.trail != null && !s.trail.isEmpty()) {
                all.add(s.trail);
            }
        }
        return all;
    }

    /**
     * @return List<Position>
     */
    // positions de toutes les balles (pour dessiner toutes les balles)
    public List<Position> getAllShotPoints() {
        List<Position> pts = new ArrayList<>();
        for (ShotState s : activeShots) {
            if (s != null && s.alive) {
                pts.add(new Position((int) s.x, (int) s.y));
            }
        }
        return pts;
    }

    /**
     * @param world
     * @param boundsW
     * @param boundsH
     * @param worm
     * @param enemyTeam
     */
    private void recomputePreview(CollisionWorld world, int boundsW, int boundsH, Worm worm, Team enemyTeam) {
        Position muzzle = getMuzzlePosition(worm);

        float speed = (selectedWeapon != null) ? selectedWeapon.getVitesseInitiale() : DEFAULT_PROJECTILE_SPEED;
        float gravity = (selectedWeapon != null) ? selectedWeapon.getGravity() : DEFAULT_PROJECTILE_GRAVITY;

        float vx = (float) (Math.cos(aimAngleRad) * speed);
        float vy = (float) (-Math.sin(aimAngleRad) * speed);

        float x = muzzle.getPositionX();
        float y = muzzle.getPositionY();

        List<Position> pts = new ArrayList<>();

        for (int i = 0; i < PREVIEW_MAX_STEPS; i++) {
            x += vx;
            y += vy;
            vy += gravity;

            int ix = (int) x;
            int iy = (int) y;

            if (ix < 0 || iy < 0 || ix >= boundsW || iy >= boundsH)
                break;

            Rectangle probe = new Rectangle(new Position(ix - 2, iy - 2), 4, 4);

            if (world.collideWithTerrain(probe) || world.collideWithWater(probe)) {
                pts.add(new Position(ix, iy));
                break;
            }

            if (enemyTeam != null) {
                for (Worm target : enemyTeam.getMembres()) {
                    if (target == null)
                        continue;
                    Rectangle hitBox = target.getCollision();
                    if (hitBox == null)
                        continue;

                    if (probe.overlap(hitBox)) {
                        pts.add(new Position(ix, iy));
                        i = PREVIEW_MAX_STEPS;
                        break;
                    }
                }
            }

            pts.add(new Position(ix, iy));
        }

        aimPreview = pts;
    }

    private float[] getKnockbackFor(String weaponKey) {
        String k = (weaponKey == null) ? "" : weaponKey;

        if (k.contains("dynamite")) {
            return new float[] { KB_DYNAMITE_PUSH, KB_DYNAMITE_LIFT };
        }
        if (k.contains("bazooka")) {
            return new float[] { KB_BAZOOKA_PUSH, KB_BAZOOKA_LIFT };
        }
        if (k.contains("grenade")) {
            return new float[] { KB_GRENADE_PUSH, KB_GRENADE_LIFT };
        }

        // fallback
        return new float[] { KB_GRENADE_PUSH, KB_GRENADE_LIFT };
    }

    private void applyExplosionKnockback(CollisionWorld world, Worm target, int ex, int ey, int radius,
            String weaponKey) {
        if (world == null || target == null || radius <= 0)
            return;

        int cx = target.getX() + target.getHitboxWidth() / 2;
        int cy = target.getY() + target.getHitboxHeight() / 2;

        float dx = (cx - ex);
        float dy = (cy - ey);

        float dist = (float) Math.sqrt(dx * dx + dy * dy);
        if (dist > radius)
            return;

        float k = 1.0f - (dist / Math.max(1f, (float) radius));
        k = Math.max(0f, Math.min(1f, k));

        float nx, ny;
        if (dist > 0.0001f) {
            nx = dx / dist;
            ny = dy / dist;
        } else {
            nx = 1f;
            ny = 0f;
        }

        if (Math.abs(nx) < 0.15f) {
            nx = (dx >= 0f) ? 1f : -1f;
        }

        float[] kb = getKnockbackFor(weaponKey);
        float maxPush = kb[0];
        float maxLift = kb[1];

        float force = k * k;

        float pushVel = (maxPush / 3.2f) * force;
        float liftVel = (maxLift / 3.0f) * force;

        float vx = nx * pushVel;

        float vy = -(liftVel) + (ny * pushVel * 0.35f);

        float minVx = 1.8f * (0.25f + 0.75f * force);
        if (Math.abs(vx) < minVx)
            vx = Math.signum(nx) * minVx;

        float minVy = -2.2f * (0.25f + 0.75f * force);
        if (vy > minVy)
            vy = minVy;

        int ticks = getKnockbackTicks(weaponKey);
        float damping = getKnockbackDamping(weaponKey);

        float g = 0.65f;
        String kk = (weaponKey == null) ? "" : weaponKey;
        if (kk.contains("dynamite"))
            g = 0.55f;
        else if (kk.contains("bazooka"))
            g = 0.60f;
        else if (kk.contains("grenade"))
            g = 0.70f;

        for (KnockbackState st : knockbacks) {
            if (st.worm == target) {
                st.vx += vx;
                st.vy += vy;
                st.ticksLeft = Math.max(st.ticksLeft, ticks);
                st.damping = Math.max(st.damping, damping);
                st.gravity = Math.min(st.gravity, g);
                return;
            }
        }

        knockbacks.add(new KnockbackState(target, vx, vy, ticks, damping, g));

    }

    private void explodeAt(CollisionWorld world, int x, int y, Team enemyTeam, ShotState shot) {
        if (shot == null)
            return;

        boolean isBazooka = shot.weaponKey != null && shot.weaponKey.contains("bazooka");
        boolean isGrenade = shot.weaponKey != null && shot.weaponKey.contains("grenade");
        boolean isDynamite = shot.weaponKey != null && shot.weaponKey.contains("dynamite");

        int baseR = Math.max(1, shot.terrainRadius);
        int r = baseR;

        if (isBazooka) {
            r = (int) Math.round(baseR * 1.35);
            r = Math.max(r, baseR + 3);
        }

        if (shot.destroyTerrain) {
            world.damageTerrainCircle(x, y, r);

            if (isBazooka) {
                int miniCount = 6; // manipuler comptage pour bazooka
                int miniR = Math.max(2, r / 5); // manipuler taille pour bazooka

                long seed = ((long) x * 73856093L) ^ ((long) y * 19349663L) ^ 0x9E3779B97F4A7C15L;
                Random rng = new Random(seed);

                for (int i = 0; i < miniCount; i++) {
                    double a = rng.nextDouble() * Math.PI * 2.0;
                    double dist = (0.35 + rng.nextDouble() * 0.65) * (r * 0.85);
                    int ox = (int) Math.round(Math.cos(a) * dist);
                    int oy = (int) Math.round(Math.sin(a) * dist);
                    int rr = Math.max(2, (int) Math.round(miniR * (0.6 + rng.nextDouble() * 0.7)));
                    world.damageTerrainCircle(x + ox, y + oy, rr);
                }
            }
        }

        String fxType = isBazooka ? "bazooka" : (isGrenade ? "grenade" : (isDynamite ? "dynamite" : "explosion"));
        explosionEvents.add(new ExplosionEvent(x, y, r, fxType));

        if (enemyTeam != null && shot.damage > 0) {
            int rr = r * r;

            for (Worm target : enemyTeam.getMembres()) {
                if (target == null)
                    continue;

                int cx = target.getX() + target.getHitboxWidth() / 2;
                int cy = target.getY() + target.getHitboxHeight() / 2;

                int dx = cx - x;
                int dy = cy - y;

                if (dx * dx + dy * dy <= rr) {
                    target.subirDegats(shot.damage);

                    applyExplosionKnockback(world, target, x, y, r, shot.weaponKey);

                }
            }
        }
    }

    private void damageTerrainUnderWorm(CollisionWorld world, Worm target, int radius) {
        if (world == null || target == null)
            return;
        int cx = target.getX() + target.getHitboxWidth() / 2;
        int footY = target.getY() + target.getHitboxHeight() + 1;
        world.damageTerrainCircle(cx, footY, Math.max(1, radius));
    }

    /**
     * @param world
     * @param boundsW
     * @param boundsH
     * @param enemyTeam
     * @param shot
     */
    // update d'un tir donné (multi-shot)
    private void updateShot(CollisionWorld world, int boundsW, int boundsH, Team enemyTeam, ShotState shot) {
        if (shot == null || !shot.alive)
            return;

        if (shot.stuckDynamite) {

            if (shot.stuckToWorm != null) {
                shot.x = shot.stuckToWorm.getX() + shot.stuckOffX;
                shot.y = shot.stuckToWorm.getY() + shot.stuckOffY;
            }

            shot.pushTrail((int) shot.x, (int) shot.y);

            shot.dynamiteFuseTicks--;
            if (shot.dynamiteFuseTicks <= 0) {
                explodeAt(world, (int) shot.x, (int) shot.y, enemyTeam, shot);
                shot.alive = false;
            }
            return;
        }

        float gravity = 0f;
        if (shot.useGravity) {
            gravity = shot.gravityValue;
        }

        shot.x += shot.vx;
        shot.y += shot.vy;
        shot.vy += gravity;

        int ix = (int) shot.x;
        int iy = (int) shot.y;

        shot.pushTrail(ix, iy);

        if (ix < 0 || iy < 0 || ix >= boundsW || iy >= boundsH) {
            shot.alive = false;
            return;
        }

        Rectangle probe = new Rectangle(new Position(ix, iy), 2, 2);

        // collision ennemis AVANT terrain/eau (sinon le sol bloque le hit)
        if (enemyTeam != null) {
            for (Worm target : enemyTeam.getMembres()) {
                if (target == null)
                    continue;
                Rectangle hitBox = target.getCollision();
                if (hitBox == null)
                    continue;

                if (probe.overlap(hitBox)) {

                    boolean isDynamite = (shot.weaponKey != null && shot.weaponKey.contains("dynamite"));

                    
                    if (isDynamite) {
                        shot.stuckDynamite = true;
                        shot.stuckToWorm = target;

                        shot.stuckOffX = ix - target.getX();
                        shot.stuckOffY = iy - target.getY();

                        shot.vx = 0f;
                        shot.vy = 0f;
                        shot.x = ix;
                        shot.y = iy;

                        armDynamiteFuse(shot);
                        return;
                    }

                    if (shot.destroyTerrain) {
                        explodeAt(world, ix, iy, enemyTeam, shot);
                    } else {
                        if (shot.damage > 0) {
                            target.subirDegats(shot.damage);
                        }
                    }

                    if (shot.weaponKey != null && shot.weaponKey.contains("bazooka")) {
                        damageTerrainUnderWorm(world, target, Math.max(4, shot.terrainRadius / 3));
                    }

                    shot.alive = false;
                    return;
                }

            }
        }

        if (world.collideWithTerrain(probe)) {

            if (shot.weaponKey != null && shot.weaponKey.contains("dynamite")) {
                shot.stuckDynamite = true;
                shot.vx = 0f;
                shot.vy = 0f;
                shot.x = ix;
                shot.y = iy;
                int span = Math.max(0, DYNAMITE_FUSE_MAX_TICKS - DYNAMITE_FUSE_MIN_TICKS);
                shot.dynamiteFuseTicks = DYNAMITE_FUSE_MIN_TICKS + (span == 0 ? 0 : DYNAMITE_RNG.nextInt(span + 1));
                return;
            }

            if (shot.destroyTerrain) {
                // explosion au contact du terrain
                explodeAt(world, ix, iy, enemyTeam, shot);
            }
            shot.alive = false;
            return;
        }

        if (world.collideWithWater(probe)) {
            shot.alive = false;
            return;
        }
    }

    /**
     * @param worm
     * @return Position
     */
    private Position getHandPosition(Worm worm) {
        int w = worm.getHitboxWidth();
        int h = worm.getHitboxHeight();

        float rx = worm.isFacingRight() ? HAND_X_RIGHT_RATIO : HAND_X_LEFT_RATIO;

        int hx = (int) (worm.getX() + w * rx);
        int hy = (int) (worm.getY() + h * HAND_Y_RATIO);

        return new Position(hx, hy);
    }

    /**
     * @param worm
     */
    private void clampAngleToFacing(Worm worm) {
        if (worm == null)
            return;

        float cos = (float) Math.cos(aimAngleRad);

        if (worm.isFacingRight()) {
            if (cos < 0f)
                aimAngleRad = 0f;
        } else {
            if (cos > 0f)
                aimAngleRad = (float) Math.PI;
        }
    }

    private void armDynamiteFuse(ShotState shot) {
        if (shot == null)
            return;

        int span = Math.max(0, DYNAMITE_FUSE_MAX_TICKS - DYNAMITE_FUSE_MIN_TICKS);
        shot.dynamiteFuseTicks = DYNAMITE_FUSE_MIN_TICKS + (span == 0 ? 0 : DYNAMITE_RNG.nextInt(span + 1));
    }

    private static class ShotState {
        float x, y;
        float vx, vy;
        boolean alive = true;

        Worm stuckToWorm = null;
        int stuckOffX = 0;
        int stuckOffY = 0;

        final boolean useGravity;
        final boolean destroyTerrain;
        final int damage;

        final String weaponKey;

        // valeurs figées par tir (ne dépend plus d'un changement d'arme plus tard)
        final float gravityValue;
        final int terrainRadius;

        boolean stuckDynamite = false;
        int dynamiteFuseTicks = 0;

        final List<Position> trail = new ArrayList<>();
        private static final int TRAIL_MAX = 18;

        ShotState(float x, float y, float vx, float vy, boolean useGravity, boolean destroyTerrain, int damage,
                float gravityValue, int terrainRadius, String weaponKey) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.useGravity = useGravity;
            this.destroyTerrain = destroyTerrain;
            this.damage = damage;
            this.gravityValue = gravityValue;
            this.terrainRadius = terrainRadius;
            this.weaponKey = (weaponKey == null) ? "" : weaponKey;

            // petit point initial dans la traînée
            pushTrail((int) x, (int) y);
        }

        void pushTrail(int px, int py) {
            trail.add(0, new Position(px, py));
            if (trail.size() > TRAIL_MAX) {
                trail.remove(trail.size() - 1);
            }
        }
    }

    public static class ExplosionEvent {
        public final int x;
        public final int y;
        public final int radius;
        public final String type; // "bazooka", "grenade", etc.

        public ExplosionEvent(int x, int y, int radius, String type) {
            this.x = x;
            this.y = y;
            this.radius = radius;
            this.type = (type == null) ? "" : type;
        }
    }

    private final List<ExplosionEvent> explosionEvents = new ArrayList<>();

    public List<ExplosionEvent> drainExplosionEvents() {
        if (explosionEvents.isEmpty())
            return Collections.emptyList();
        List<ExplosionEvent> out = new ArrayList<>(explosionEvents);
        explosionEvents.clear();
        return out;
    }

    private static class KnockbackState {
        Worm worm;
        float vx, vy;
        float remX, remY;
        int ticksLeft;
        float damping;
        float gravity;

        KnockbackState(Worm worm, float vx, float vy, int ticksLeft, float damping, float gravity) {
            this.worm = worm;
            this.vx = vx;
            this.vy = vy;
            this.ticksLeft = ticksLeft;
            this.damping = damping;
            this.gravity = gravity;
            this.remX = 0f;
            this.remY = 0f;
        }
    }

    private final List<KnockbackState> knockbacks = new ArrayList<>();

    private int getKnockbackTicks(String weaponKey) {
        String k = (weaponKey == null) ? "" : weaponKey;
        if (k.contains("dynamite"))
            return 18;
        if (k.contains("bazooka"))
            return 14;
        return 12; // grenade + fallback
    }

    private float getKnockbackDamping(String weaponKey) {
        String k = (weaponKey == null) ? "" : weaponKey;
        if (k.contains("dynamite"))
            return 0.90f;
        if (k.contains("bazooka"))
            return 0.88f;
        return 0.86f;
    }

}