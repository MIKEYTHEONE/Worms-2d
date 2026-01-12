/**
 * package worms.model;
import java.util.Scanner;

import worms.model.maps.Ground;
import worms.model.maps.Map;
import worms.model.maps.Water;
public class Gameterminal {
    private Worm worm;
    private Map map;
    boolean inwater=false;
    public Gameterminal(Worm worm,Map map){
        this.worm=worm;
        this.map=map;
        System.out.println("Coordoné worm: "+ worm.getPosition().toString());
        inwater=map.addWorm(worm);
    }

    public void update(){
        //map.removeWorm(copy);
        inwater=map.addWorm(worm);
        map.printMap();
    }

    public void game(){
        map.printMap();
        System.out.println(worm.getPosition().toString());
        Scanner scan=new Scanner(System.in);
        while(scan.hasNextLine()&& inwater){//tant que le verre ne tombe pas dans l'eau
        map.removeWorm(worm);//permet d'effacer la derniere position du verre
        System.out.println("Coordoné worm: "+ worm.getPosition().toString());
            System.out.println("Deplacement:\n Droite: d \n Gauche: g \n Haut: h \n Bas:b");
            String dir=scan.nextLine();
            worm.move(dir);
            System.out.println(worm.getPosition().toString());
            update();
        }
        System.out.println("fin du jeux");
        update();
        scan.close();
    }

    public static void main(String[] args) {
        Map map1 = new Map(20,50);
        Water water = new Water(0,0,1,map1.getLength());
        Ground ground = new Ground(0,15,20,50);
        //Obstacles o=new Obstacles(5, 2, 10, 10);
        //map1.addObstacle(o);
        //map1.addSol(ground);

        map1.addWater(water);
        Worm worm=new Worm("Lola",new Position(0, 10));
        Gameterminal game=new Gameterminal(worm, map1);

        game.game();
        

    }

}
 */