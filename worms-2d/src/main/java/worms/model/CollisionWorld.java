package worms.model;

public interface CollisionWorld {
    int getGroundY(int x, int width, int startY);
    boolean collideWithTerrain(Rectangle hitbox);
    boolean collideWithWater(Rectangle hitbox);

    default void damageTerrainCircle(int centerX, int centerY, int radius) {}
    
}
