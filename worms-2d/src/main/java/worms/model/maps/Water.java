package worms.model.maps;

import worms.model.Position;
import worms.model.Rectangle;

public class Water extends MainMap {
    /**
     * Cette classe représente l'eau de la map.
     */
    Rectangle collision;
    
    public Water(int x, int y, int height, int length) { // constructeur pour l'eau
        super(x, y, height, length);
        this.collision = new Rectangle(new Position(x, y), height, length);
    }

    @Override
    public String toString() {
        return "Water[" + super.toString() + "]";
    }

    public Rectangle getCollistion(){
        return this.collision;
    }
}