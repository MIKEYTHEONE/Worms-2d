package worms.view.gui;

import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import worms.model.Position;
import worms.model.Worm;

public class WeaponView {

    private static final String RIFLE_FRAMES_BASE_PATH = "/ui/sprites/weapons/rifle/";

    private static final String GRENADE_IMG_PATH = "/ui/inventory/icons/grenade.png";

    private static final String BAZOOKA_IMG_PATH = "/ui/inventory/icons/bazooka.png";

    private static final String DYNAMITE_IMG_PATH = "/ui/inventory/icons/dynamite.png";

    private final BufferedImage[] frames;

    private BufferedImage grenadeImg;

    private BufferedImage bazookaImg;

    private BufferedImage dynamiteImg;

    private final int renderW;
    private final int renderH;

    private static final float RIFLE_GRIP_X_RATIO = 0.22f;
    private static final float RIFLE_GRIP_Y_RATIO = 0.55f;

    private static final float WEAPON_SCALE = 0.42f;

    private static final float GRENADE_SCALE = 0.18f;

    private static final float BAZOOKA_SCALE = 0.20f;

    private static final float DYNAMITE_SCALE = 0.19f;

    public WeaponView() {
        this(11, -1, -1);
    }

    public WeaponView(int frameCount, int renderW, int renderH) {
        this.frames = new BufferedImage[Math.max(1, frameCount)];
        this.renderW = renderW;
        this.renderH = renderH;
        loadFrames();
        loadGrenade();
        loadBazooka();
        loadDynamite();
    }

    private void loadFrames() {
        for (int i = 0; i < frames.length; i++) {
            String path = RIFLE_FRAMES_BASE_PATH + i + ".png";
            try {
                frames[i] = ImageIO.read(getClass().getResource(path));
            } catch (IOException | IllegalArgumentException e) {
                System.err.println("[WeaponView] Impossible de charger : " + path);
                frames[i] = null;
            }
        }
    }

    // chargement image grenade
    private void loadGrenade() {
        try {
            grenadeImg = ImageIO.read(getClass().getResource(GRENADE_IMG_PATH));
        } catch (IOException | IllegalArgumentException e) {
            grenadeImg = null;
        }

        if (grenadeImg == null) {
            System.err.println("[WeaponView] Impossible de charger : " + GRENADE_IMG_PATH);
        }
    }

    // chargement image bazooka
    private void loadBazooka() {
        try {
            bazookaImg = ImageIO.read(getClass().getResource(BAZOOKA_IMG_PATH));
        } catch (IOException | IllegalArgumentException e) {
            bazookaImg = null;
        }

        if (bazookaImg == null) {
            System.err.println("[WeaponView] Impossible de charger : " + BAZOOKA_IMG_PATH);
        }
    }

    // chargement image dynamite
    private void loadDynamite() {
        try {
            dynamiteImg = ImageIO.read(getClass().getResource(DYNAMITE_IMG_PATH));
        } catch (IOException | IllegalArgumentException e) {
            dynamiteImg = null;
        }

        if (dynamiteImg == null) {
            System.err.println("[WeaponView] Impossible de charger : " + DYNAMITE_IMG_PATH);
        }
    }

    private static String norm(String s) {
        return (s == null) ? "" : s.trim().toLowerCase();
    }

    // draw avec nom d'arme
    public void draw(Graphics2D g2, Worm worm, float aimAngleRad, int frameIndex, String weaponName) {
        String key = norm(weaponName);

        // détection robuste "grenade"
        if (key.contains("grenade")) {
            // fallback si l'image grenade n'est pas chargée
            if (grenadeImg != null) {
                drawGrenade(g2, worm, aimAngleRad);
                return;
            }
            // si grenadeImg null => on retombe sur Rifle
        }

        // détection robuste "dynamite"
        if (key.contains("dynamite")) {
            // fallback si l'image dynamite n'est pas chargée
            if (dynamiteImg != null) {
                drawDynamite(g2, worm, aimAngleRad);
                return;
            }
            // si dynamiteImg null => on retombe sur Rifle
        }

        // détection robuste "bazooka"
        if (key.contains("bazooka")) {
            // fallback si l'image bazooka n'est pas chargée
            if (bazookaImg != null) {
                drawBazooka(g2, worm, aimAngleRad);
                return;
            }
            // si bazookaImg null => on retombe sur Rifle
        }

        draw(g2, worm, aimAngleRad, frameIndex);
    }

    public void draw(Graphics2D g2, Worm worm, float aimAngleRad, int frameIndex) {
        if (g2 == null || worm == null)
            return;

        BufferedImage img = getFrameSafe(frameIndex);
        if (img == null)
            return;

        int rawW = (renderW > 0) ? renderW : img.getWidth();
        int rawH = (renderH > 0) ? renderH : img.getHeight();

        boolean facingRight = worm.isFacingRight();

        float globalTheta = -aimAngleRad;
        float localTheta = normalizeRad(globalTheta - (float) Math.PI);

        Position hand = computeHandPosition(worm);
        float pivotX = hand.getPositionX();
        float pivotY = hand.getPositionY();

        float tipOffsetX = rawW * RIFLE_GRIP_X_RATIO;
        float tipOffsetY = rawH * RIFLE_GRIP_Y_RATIO;

        float scaledTipX = tipOffsetX * WEAPON_SCALE;
        float scaledTipY = tipOffsetY * WEAPON_SCALE;

        AffineTransform old = g2.getTransform();
        AffineTransform tx = new AffineTransform(old);

        tx.translate(pivotX, pivotY);

        if (facingRight) {
            tx.rotate(globalTheta);
        } else {
            tx.scale(-1, 1);
            tx.rotate(-localTheta);
        }

        tx.scale(WEAPON_SCALE, WEAPON_SCALE);

        tx.translate(-scaledTipX / WEAPON_SCALE, -scaledTipY / WEAPON_SCALE);

        g2.setTransform(tx);
        g2.drawImage(img, 0, 0, rawW, rawH, null);
        g2.setTransform(old);
    }

    private void drawGrenade(Graphics2D g2, Worm worm, float aimAngleRad) {
        if (g2 == null || worm == null)
            return;

        boolean facingRight = worm.isFacingRight();
        Position hand = computeHandPosition(worm);

        float pivotX = hand.getPositionX();
        float pivotY = hand.getPositionY();

        float globalTheta = -aimAngleRad;
        float localTheta = normalizeRad(globalTheta - (float) Math.PI);

        // si image absente => petit placeholder discret
        if (grenadeImg == null) {
            java.awt.Color old = g2.getColor();
            g2.setColor(java.awt.Color.WHITE);
            g2.fillOval((int) pivotX - 4, (int) pivotY - 4, 8, 8);
            g2.setColor(old);
            return;
        }

        // clamp taille max (en pixels à l’écran)
        final int MAX_RENDER_PX = 18; // taille max visible
        float scale = GRENADE_SCALE;

        int w = grenadeImg.getWidth();
        int h = grenadeImg.getHeight();

        // taille réelle une fois scaled
        float rw = w * scale;
        float rh = h * scale;

        if (rw > MAX_RENDER_PX || rh > MAX_RENDER_PX) {
            float sx = (float) MAX_RENDER_PX / Math.max(1, w);
            float sy = (float) MAX_RENDER_PX / Math.max(1, h);
            scale = Math.min(sx, sy); // garde proportions
        }

        AffineTransform oldTx = g2.getTransform();
        AffineTransform tx = new AffineTransform(oldTx);

        tx.translate(pivotX, pivotY);

        if (facingRight) {
            tx.rotate(globalTheta);
        } else {
            tx.scale(-1, 1);
            tx.rotate(-localTheta);
        }

        tx.scale(scale, scale);

        float cx = w / 2.0f;
        float cy = h / 2.0f;
        tx.translate(-cx, -cy);

        g2.setTransform(tx);
        g2.drawImage(grenadeImg, 0, 0, w, h, null);
        g2.setTransform(oldTx);
    }

    private void drawDynamite(Graphics2D g2, Worm worm, float aimAngleRad) {
        if (g2 == null || worm == null)
            return;

        boolean facingRight = worm.isFacingRight();
        Position hand = computeHandPosition(worm);

        float pivotX = hand.getPositionX();
        float pivotY = hand.getPositionY();

        float globalTheta = -aimAngleRad;
        float localTheta = normalizeRad(globalTheta - (float) Math.PI);

        if (dynamiteImg == null) {
            java.awt.Color old = g2.getColor();
            g2.setColor(java.awt.Color.WHITE);
            g2.fillOval((int) pivotX - 4, (int) pivotY - 4, 8, 8);
            g2.setColor(old);
            return;
        }

        final int MAX_RENDER_PX = 20;
        float scale = DYNAMITE_SCALE;

        int w = dynamiteImg.getWidth();
        int h = dynamiteImg.getHeight();

        float rw = w * scale;
        float rh = h * scale;

        if (rw > MAX_RENDER_PX || rh > MAX_RENDER_PX) {
            float sx = (float) MAX_RENDER_PX / Math.max(1, w);
            float sy = (float) MAX_RENDER_PX / Math.max(1, h);
            scale = Math.min(sx, sy);
        }

        AffineTransform oldTx = g2.getTransform();
        AffineTransform tx = new AffineTransform(oldTx);

        tx.translate(pivotX, pivotY);

        if (facingRight) {
            tx.rotate(globalTheta);
        } else {
            tx.scale(-1, 1);
            tx.rotate(-localTheta);
        }

        tx.scale(scale, scale);

        float cx = w / 2.0f;
        float cy = h / 2.0f;
        tx.translate(-cx, -cy);

        g2.setTransform(tx);
        g2.drawImage(dynamiteImg, 0, 0, w, h, null);
        g2.setTransform(oldTx);
    }

    private void drawBazooka(Graphics2D g2, Worm worm, float aimAngleRad) {
        if (g2 == null || worm == null || bazookaImg == null)
            return;

        boolean facingRight = worm.isFacingRight();
        Position hand = computeHandPosition(worm);

        float pivotX = hand.getPositionX();
        float pivotY = hand.getPositionY();

        float globalTheta = -aimAngleRad;
        float localTheta = normalizeRad(globalTheta - (float) Math.PI);

        int w = bazookaImg.getWidth();
        int h = bazookaImg.getHeight();
        if (w <= 0 || h <= 0)
            return;

        // ou le worm tient la bazooka
        final float GRIP_X_RATIO = 0.22f; // au fond
        final float GRIP_Y_RATIO = 0.55f; // a peu pres milieu

        float gripX = w * GRIP_X_RATIO;
        float gripY = h * GRIP_Y_RATIO;

        AffineTransform oldTx = g2.getTransform();
        AffineTransform tx = new AffineTransform(oldTx);

        tx.translate(pivotX, pivotY);

        if (facingRight) {
            tx.rotate(globalTheta);
        } else {
            tx.scale(-1, 1);
            tx.rotate(-localTheta);
        }

        tx.scale(BAZOOKA_SCALE, BAZOOKA_SCALE);

        // deplacer le point de grip a la main du worm
        tx.translate(-gripX, -gripY);

        g2.setTransform(tx);
        g2.drawImage(bazookaImg, 0, 0, w, h, null);
        g2.setTransform(oldTx);
    }

    private BufferedImage getFrameSafe(int idx) {
        if (frames.length == 0)
            return null;
        if (idx < 0)
            idx = 0;
        if (idx >= frames.length)
            idx = frames.length - 1;

        BufferedImage img = frames[idx];
        if (img != null)
            return img;

        return frames[0];
    }


    // position main (plus proche du corps)
    private Position computeHandPosition(Worm worm) {
        int w = worm.getHitboxWidth();
        int h = worm.getHitboxHeight();

        float rx = worm.isFacingRight() ? 0.60f : 0.40f;
        float ry = 0.62f;

        int hx = (int) (worm.getX() + w * rx);
        int hy = (int) (worm.getY() + h * ry);

        return new Position(hx, hy);
    }

    private static float normalizeRad(float a) {
        while (a <= -Math.PI)
            a += (float) (2.0 * Math.PI);
        while (a > Math.PI)
            a -= (float) (2.0 * Math.PI);
        return a;
    }

}
