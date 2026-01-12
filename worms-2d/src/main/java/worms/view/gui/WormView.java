package worms.view.gui;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import worms.model.Worm;

// Affiche le verre dans la fenêtre de jeux

public class WormView {

    private final Worm model;

    private final int hbW;
    private final int hbH;

    private static final float WORM_RENDER_SCALE = 0.28f;

    private final TeamView team;

    // Stocker les animations du verre
    private BufferedImage[] idle, jump, moveLeft, moveRight, jumpLeft, jumpRight;
    private BufferedImage[] currentAnim;
    private BufferedImage[] lastAnim = null;

    private int animIndex = 0;
    private long lastFrame = 0;

    private int frameDelay; // ms
    private int frameDelayIdle = 200;
    private int frameDelayWalk = 90;
    private int frameDelayJump = 120;

    public WormView(Worm model, TeamView team) {

        this.model = model;

        this.team = team;

        idle = SpriteLoader.loadAnimation("/ui/sprites/worm/WormIdle");
        jump = SpriteLoader.loadAnimation("/ui/sprites/worm/WormJump");
        moveLeft = SpriteLoader.loadAnimation("/ui/sprites/worm/WormMoveLeft");
        moveRight = SpriteLoader.loadAnimation("/ui/sprites/worm/WormMoveRight");
        jumpLeft = SpriteLoader.loadAnimation("/ui/sprites/worm/WormJumpLeft");
        jumpRight = SpriteLoader.loadAnimation("/ui/sprites/worm/WormJumpRight");

        currentAnim = idle;

        int maxW = 0;
        int maxH = 0;

        BufferedImage[][] packs = { idle, jump, moveLeft, moveRight, jumpLeft, jumpRight };
        for (BufferedImage[] state : packs) {
            if (state == null)
                continue;
            for (BufferedImage img : state) {
                if (img == null)
                    continue;
                maxW = Math.max(maxW, img.getWidth());
                maxH = Math.max(maxH, img.getHeight());
            }
        }

        hbW = Math.max(1, Math.round(maxW * WORM_RENDER_SCALE));
        hbH = Math.max(1, Math.round(maxH * WORM_RENDER_SCALE));

        model.resizeHitbox(hbW, hbH);

    }

    // -------------------------------
    // mise à jour de l'animation
    // -------------------------------

    public void updateAnimation() {

        // Dans l'air => animation de saut
        if (!model.isGrounded()) {

            if (model.isMovingLeft() && jumpLeft != null && jumpLeft.length > 0) {
                currentAnim = jumpLeft;
            } else if (model.isMovingRight() && jumpRight != null && jumpRight.length > 0) {
                currentAnim = jumpRight;
            } else {
                currentAnim = (jump != null && jump.length > 0) ? jump : idle;
            }

            frameDelay = frameDelayJump;

        } else {
            // Au sol => animation de marche ou d'attente
            if (model.isMovingLeft()) {
                currentAnim = (moveLeft != null && moveLeft.length > 0) ? moveLeft : idle;
                frameDelay = frameDelayWalk;

            } else if (model.isMovingRight()) {
                currentAnim = (moveRight != null && moveRight.length > 0) ? moveRight : idle;
                frameDelay = frameDelayWalk;

            } else {
                currentAnim = idle;
                frameDelay = frameDelayIdle;
            }
        }

        if (currentAnim != lastAnim) {
            animIndex = 0;
            lastFrame = 0;
            lastAnim = currentAnim;
        }

        if (currentAnim == idle) {
            animIndex = 0;
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastFrame > frameDelay) {
            lastFrame = now;

            if (currentAnim != null && currentAnim.length > 0) {
                animIndex = (animIndex + 1) % currentAnim.length;
            } else {
                animIndex = 0;
            }
        }

    }

    // -----------------------------
    // Affichage du frame actuel
    // -----------------------------

    public void draw(Graphics g) {
        BufferedImage img = getFrameToDraw();
        if (img == null)
            return;

        int sw = Math.max(1, Math.round(img.getWidth() * WORM_RENDER_SCALE));
        int sh = Math.max(1, Math.round(img.getHeight() * WORM_RENDER_SCALE));

        int drawX = model.getX() + (hbW - sw) / 2;

        int drawY = model.getY() + (hbH - sh);

        g.drawImage(img, drawX, drawY, sw, sh, null);
    }

    private BufferedImage getFrameToDraw() {
        if (currentAnim == null || currentAnim.length == 0)
            return null;

        if (currentAnim == idle && idle != null && idle.length >= 2) {
            int idx = model.isFacingRight() ? 1 : 0;
            return idle[idx];
        }

        return currentAnim[Math.max(0, Math.min(animIndex, currentAnim.length - 1))];
    }

    // --------------
    // Getters
    // --------------

    // retourner le model

    public Worm getmodel() {
        return model;
    }

    public int getRenderWidth() {
        BufferedImage img = (currentAnim != null && currentAnim.length > 0)
                ? currentAnim[Math.max(0, Math.min(animIndex, currentAnim.length - 1))]
                : null;
        if (img == null)
            return model.getHitboxWidth();
        return Math.max(1, Math.round(img.getWidth() * WORM_RENDER_SCALE));
    }

    public int getRenderHeight() {
        BufferedImage img = (currentAnim != null && currentAnim.length > 0)
                ? currentAnim[Math.max(0, Math.min(animIndex, currentAnim.length - 1))]
                : null;
        if (img == null)
            return model.getHitboxHeight();
        return Math.max(1, Math.round(img.getHeight() * WORM_RENDER_SCALE));
    }

    public TeamView getTeam() {
        return team;
    }

}
