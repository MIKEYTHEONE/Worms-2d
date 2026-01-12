package worms.model.maps;

import worms.model.CollisionWorld;
import worms.model.Position;
import worms.model.Rectangle;
import worms.model.Worm;

public class Map extends MainMap implements CollisionWorld {
    /**
     * Cette classe représente la map.
     */
    private final char[][] map;

    public Map(int height, int length) {
        super(0, 0, height, length);
        map = new char[height][length]; // la map est un tableau de tableau de type char
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < length; j++) {
                map[i][j] = '.'; // remplir toute la map de point au départ
            }
        }
    }
    

    public boolean isInsideMap(Position p) {
        int x = p.getPositionX();
        int y = p.getPositionY();
        return x >= 0 && x < this.getLength() && y >= 0 && y < this.getHeight();
    }

    public void effacerTrajectoire() {
        for (int i = 0; i < map.length; i++) {
            for (int j = 0; j < map[0].length; j++) {
                if (map[i][j] == 'x') {
                    map[i][j] = '.';
                }
            }
        }
    }

    public void effacerWorms() {
        for (int i = 0; i < map.length; i++) {
            for (int j = 0; j < map[0].length; j++) {
                char c = map[i][j];
                if (c != '.' && c != '#' && c != '=' && c != '~' && c != 'x') {
                    map[i][j] = '.';
                }
            }
        }
    }

    public boolean isObstacle(Position p) {
        return map[p.getPositionY()][p.getPositionX()] == '#';
    }

    public char[][] getMap() {
        return this.map;
    }

    public boolean isSol(Position p) {
        return map[p.getPositionY()][p.getPositionX()] == '=';
    }

    public boolean isWater(Position p) {
        return map[p.getPositionY()][p.getPositionX()] == '~';
    }

    public boolean isWorm(Position p) {
        return (!isObstacle(p) && !isSol(p) && !isWater(p) && map[p.getPositionY()][p.getPositionX()] != '.');
    }

    public void addObstacle(Obstacles o) { // ajoute l'obstacle au bon endroit dans le tableau/dans la map
        int height = o.getHeight();
        int length = o.getLength();
        int x = o.getX();
        int y = o.getY();

        for (int i = y; i < y + height && i < map.length; i++) {
            for (int j = x; j < x + length && j < map[0].length; j++) {
                map[i][j] = '#';
            }
        }
    }

    public void addAir(Position p) {
        if (this.isInsideMap(p)) {
            map[p.getPositionY()][p.getPositionX()] = '.';
        }
    }

    public void addSol(Ground g) { // ajoute le sol au bon endroit dans le tableau/dans la map
        int height = g.getHeight();
        int length = g.getLength();
        int x = g.getX();
        int y = g.getY();

        for (int i = y; i < y + height && i < map.length; i++) {
            for (int j = x; j < x + length && j < map[0].length; j++) {
                map[i][j] = '=';
            }
        }
    }

    public void addPointDeTrajectoire(Position p) {
        map[p.getPositionY()][p.getPositionX()] = 'x';
    }

    public void addWater(Water w) { // ajoute l'eau au bon endroit dans le tableau/dans la map
        int height = w.getHeight();
        int length = w.getLength();
        int x = w.getX();
        int y = w.getY();

        for (int i = y; i < y + height && i < map.length; i++) {
            for (int j = x; j < x + length && j < map[0].length; j++) {
                map[i][j] = '~';
            }
        }
    }

    public void addWormAvecLettre(Worm w) { // ajoute le worm avec la première lettre de son pseudo dans la map
        Position p = w.getPosition();
        int x = p.getPositionX();
        int y = p.getPositionY();
        char c = w.getPseudo().toUpperCase().charAt(0); // renvoie le premier caractère
        if (x < 0 || x >= this.getLength() || y < 0 || y >= this.getHeight()) { // conditons pour que le worm ne puisse
            throw new IllegalStateException("le worm ne peut être placé hors limite");// apparaitre hors limites
        }
        if (map[y][x] != '.' || map[y][x] == '~') {// conditions pour que le worm ne puisse être placé sur l'eau ou dans
                                                   // une case
            throw new IllegalStateException("Le worm ne peut être placé dans l'eau ou une case occupée");// occupée
        }
        if (y == this.getHeight() - 1 || map[y + 1][x] == '.' || map[y + 1][x] == '~') {// conditions pour que le worm
                                                                                        // ne puisse être placé
            throw new IllegalStateException("Le verre doit se tenir sur un support pour apparaitre");// sans support en
                                                                                                     // dessous
        }
        map[y][x] = c; // place le caractère au bon endroit
    }

    @Override
    public int getGroundY(int x, int width, int startY) {
        int mapW = getLength();
        int mapH = getHeight();

        int left = clamp(x, 0, mapW - 1);
        int right = clamp(x + Math.max(0, width), 0, mapW - 1);
        int y0 = clamp(startY, 0, mapH - 1);

        for (int y = y0; y < mapH; y++) {
            for (int xx = left; xx <= right; xx++) {
                Position p = new Position(xx, y);
                if (isSol(p) || isObstacle(p))
                    return y;
            }
        }
        return -1;
    }

    @Override
    public boolean collideWithTerrain(Rectangle hitbox) {
        if (hitbox == null)
            return false;

        int mapW = getLength();
        int mapH = getHeight();

        int left = clamp(hitbox.getLeft(), 0, mapW - 1);
        int right = clamp(hitbox.getRight(), 0, mapW - 1);
        int top = clamp(hitbox.getTop(), 0, mapH - 1);
        int bottom = clamp(hitbox.getBottom(), 0, mapH - 1);

        for (int y = top; y <= bottom; y++) {
            for (int x = left; x <= right; x++) {
                if (isTerrainCell(x, y))
                    return true;
            }
        }
        return false;
    }

    @Override
    public boolean collideWithWater(Rectangle hitbox) {
        if (hitbox == null)
            return false;

        int mapW = getLength();
        int mapH = getHeight();

        int left = clamp(hitbox.getLeft(), 0, mapW - 1);
        int right = clamp(hitbox.getRight(), 0, mapW - 1);
        int top = clamp(hitbox.getTop(), 0, mapH - 1);
        int bottom = clamp(hitbox.getBottom(), 0, mapH - 1);

        for (int y = top; y <= bottom; y++) {
            for (int x = left; x <= right; x++) {
                if (map[y][x] == '~')
                    return true;
            }
        }
        return false;
    }

    @Override
    public void damageTerrainCircle(int centerX, int centerY, int radius) {
        // (FR) Supprime le terrain ('=' et '#') dans un disque de rayon donné.
        if (radius <= 0)
            return;

        int h = getHeight();
        int w = getLength();

        int cx = clamp(centerX, 0, w - 1);
        int cy = clamp(centerY, 0, h - 1);

        int r2 = radius * radius;

        int minX = clamp(cx - radius, 0, w - 1);
        int maxX = clamp(cx + radius, 0, w - 1);
        int minY = clamp(cy - radius, 0, h - 1);
        int maxY = clamp(cy + radius, 0, h - 1);

        for (int y = minY; y <= maxY; y++) {
            int dy = y - cy;
            for (int x = minX; x <= maxX; x++) {
                int dx = x - cx;
                if (dx * dx + dy * dy <= r2) {
                    if (isTerrainCell(x, y)) {
                        map[y][x] = '.';
                    }
                }
            }
        }
    }

    private boolean isTerrainCell(int x, int y) {
        char c = map[y][x];
        return c == '=' || c == '#';
    }

    private static int clamp(int v, int lo, int hi) {
        if (v < lo)
            return lo;
        if (v > hi)
            return hi;
        return v;
    }

    /**
     * Ces fonctions sont obsolètes pour l'instant, je les mets en commentaire pour
     * l'instant pour ne pas les supprimer
     * public boolean gravity(Worm worm){//permet d'enclancher la gravité
     * int x = worm.getPosition().getPositionX();
     * int y = worm.getPosition().getPositionY();
     * while (map[y+1][x] == '.') {
     * worm.move("b");
     * x = worm.getPosition().getPositionX();
     * y = worm.getPosition().getPositionY();
     * }
     * return this.addWorm(worm);
     * }
     *
     * public void removeWorm(Worm worm){
     * int x = worm.getPosition().getPositionX();
     * int y = worm.getPosition().getPositionY();
     * System.out.print("coordoné " +y +" "+ x);
     * System.out.print(map[y][x]);
     * map[y][x]='.';
     * System.out.print(map[y][x]);
     * }
     *
     */

    public String toAscii() { // transforme le tableau de tableau en version textuelle/ascii
        StringBuilder sb = new StringBuilder(); // instancie la version textuelle de la map
        for (int i = 0; i < map.length; i++) {
            for (int j = 0; j < map[0].length; j++) {
                sb.append(map[i][j]); // ajoute chaque case au texte
            }
            sb.append("\n"); // saute une ligne à la fin d'une ligne de tableau
        }
        return sb.toString();
    }
}
