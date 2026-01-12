package worms.model;

public class Rectangle {
    /**
     * Cette classe représente la hitbox de tout objet présent sur la map.
     * On choisit que l'origine (0,0) du repère est en haut en gauche,
     * soit comme les tableaux de tableaux en Java.
     * 
     * A ne pas confondre avec le repère cartésien classique.
     * @param topleft de type Position Seulement une coordonnée, les autres sont calculés à partir de celle-là
     * @param width : largeur du rectangle
     * @param height : taille du rectangle
     */
    private Position topLeft; // Seulement une coordonnée, les autres sont calculés à partir de celle-là
    private int width;
    private int height;

    public Rectangle(Position topLeft, int width, int height) {
        this.topLeft = new Position(topLeft.getPositionX(), topLeft.getPositionY());
        this.width = width;
        this.height = height;
    }
    /**
     * 
     * @return  position du bord gauche
     */
    public int getLeft() { 
        return topLeft.getPositionX(); // renvoie la position du bord gauche
    }
    /**
     * 
     * @return position du bord droit
     */
    public int getRight() {
        return topLeft.getPositionX() + width; // renvoie la position du bord droit
    }

    public int getTop() {
        return topLeft.getPositionY(); // renvoie la position du bord supérieur
    }

    public int getBottom() {
        return topLeft.getPositionY() + height; // renvoie la position du bord inférieur
    }

    public void setPosition(Position newTopLeft) {
        this.topLeft = new Position(newTopLeft.getPositionX(), newTopLeft.getPositionY()); // permet de changer toute la position grâce à une seule coordonnée
    }

    public void translate(int dx, int dy) { // déplace/translate le rectangle
        this.topLeft.deplacer(dx, dy);
    }
    /**
     * 
     * @param other de type Rectangle
     * @return vérifie un chevauchement avec un objet de type Rectangle, même partielle
     */
    public boolean overlap(Rectangle other) { // vérifie un chevauchement avec un objet de type Rectangle, même partielle
        if (other == null) return false;
        return this.getRight() > other.getLeft() && // bord droit dépasse son bord gauche ?
               this.getLeft() < other.getRight() && // suis-je bien à gauche de lui ?
               this.getBottom() > other.getTop() && // bord inférieur bien inférieur à son bord supérieur ?
               this.getTop() < other.getBottom(); // + bord supérieur bien supérieur à son bord inférieur ?
    }
    /**
     * @return renvoie un court paragraphe représentant l'objet appellant.
     */
    @Override
    public String toString() { // renvoie un court paragraphe représentant l'objet appellant.
        return "Rectangle[topLeft=" + topLeft + ", width=" + width + ", height=" + height + "]";
    }
}
