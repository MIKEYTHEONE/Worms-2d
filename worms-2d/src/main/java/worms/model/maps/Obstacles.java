package worms.model.maps;

import worms.model.Position;
import worms.model.Rectangle;

public class Obstacles extends MainMap {
    /**
     * Cette classe représente les obstacles de la map.
     */
    private Rectangle collision;

    public Obstacles(int x, int y, int height, int length) { // constructeur d'un obstacle
        super(x, y, height, length);
        this.collision = new Rectangle(new Position(x, y), length, height);
    }

    public Rectangle getCollide() {
        return collision;
    }

    @Override
    public String toString() {
        return "Obstacle[" + super.toString() + "]";
    }
}
