
package worms.model;

import java.util.ArrayList;
import java.util.List;

import worms.model.maps.Map;
/**
 * Classe qui représente les positions de plusiers entités
 */
public class Position {
     /**
    * 
    * @param x réprente la position de l'objet dans l'axe horizontal
    * @param y représente la position de l'objet dans l'axe vertical
    */
    private int x;
    private int y;
   /**
    * 
    * @param x
    * @param y
    * construction d'un objet de type Positon
    */
    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }
    /**
     * 
     * @return x
     */

    public int getPositionX() {
        return this.x;
    }
    /**
     * 
     * @return y
     */
    public int getPositionY() {
        return this.y;
    }
    /**
    * 
    *  @param dx  un x quelquonque
    * @param dy un y quelquonque
    * augmenter/décrémente les axes x et y
    */
    public void deplacer(int dx, int dy) {
        this.x += dx;
        this.y += dy;
    }
    /**
     * 
     * @param autre de type Position
     * @return la distance entre deux positions
     */

    public double distance(Position autre) {
        return Math.sqrt(Math.pow(x - autre.x, 2) + Math.pow(y - autre.y, 2));
    }
    /**
     * @return une Position identique à l'objet
     */
    public Position clone() {
        return new Position(this.x, this.y);
    }
    /**
     * 
     * @param rayon
     * @param map
     * @return une liste de toute les Positions d'une map dans un certain rayon
     */
    public List<Position> positionsDansRayon(int rayon, Map map) {
        List<Position> positions = new ArrayList<>();

        int centreX = this.x;
        int centreY = this.y;

        int r2 = rayon * rayon;

        for (int dx = -rayon; dx <= rayon; dx++) {
            for (int dy = -rayon; dy <= rayon; dy++) {
                int nouveauX = centreX + dx;
                int nouveauY = centreY + dy;

                if (dx * dx + dy * dy <= r2) {

                    Position pos = new Position(nouveauX, nouveauY);

                    if (map.isInsideMap(pos)) {
                        positions.add(pos);
                    }
                }
            }
        }

        return positions;
    }
    /**
     * @param o de type Object
     * @return un boolean si o et this sont égals
     */

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Position)) return false;
        Position other = (Position) o;
        return this.x == other.x && this.y == other.y;
    }

    /**
     * @return un String de la Position
     */
    @Override
    public String toString() {
        return  x + "\n" + y ;
    }
}
