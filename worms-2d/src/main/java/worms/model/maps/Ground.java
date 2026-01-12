package worms.model.maps;

import worms.model.Rectangle;

import worms.model.Position;

public class Ground extends MainMap{
    /**
     * Cette classe représente le sol de la map.
     */
    private Rectangle collision;

    public Ground(int x, int y, int height, int length) { // constructeur d'un sol
        super(x, y, height, length);
        this.collision = new Rectangle(new Position(x, y), length, height);
    }

    public Rectangle getCollide() {
        return collision;
    }

    @Override
    public String toString() {
        return "Ground[" + super.toString() + "]";
    }
}
