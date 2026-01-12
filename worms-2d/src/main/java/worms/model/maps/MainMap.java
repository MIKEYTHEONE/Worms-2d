package worms.model.maps;

public abstract class MainMap {
    /**
     * Cette classe abstraite représente le modèle que doit suivre les différentes éléments de la map.
     */
    private final int x; // position en abscisse 
    private final int y; // position en ordonnée
    private final int height; // Hauteur
    private final int length; // longueur

    public MainMap(int x, int y, int height, int length) { // modèle de constucteur pour les autres classes
        this.x = x;
        this.y = y;
        this.height = height;
        this.length = length;
    }

    public int getX() { // getteur qui renvoie l'abscisse
        return x;
    }

    public int getY() { // getteur qui renvoie l'ordonnée
        return y;
    }

    public int getHeight() { // getteur qui renvoie la hauteur
        return height;
    }

    public int getLength() { // getteur qui renvoie la longueur
        return length;
    }

    @Override
    public String toString() {
        return "MainMap[x=" + x + ", y=" + y + ", height=" + height + ", length=" + length + "]";
    }
}
