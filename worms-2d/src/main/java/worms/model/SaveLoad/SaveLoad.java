package worms.model.SaveLoad;


import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.LinkedList;

import worms.model.Position;
import worms.model.Settings;
import worms.model.Team;
import worms.model.Weapon;
import worms.model.Worm;
import worms.view.gui.GamePanel;
import worms.view.gui.TeamView;
import worms.view.gui.TourView;
/**
 * Classe représent une Sauvegarde du jeu
 */
public class SaveLoad { 
    /**
    @param writer de type FileWriter va nous permettre d'écrire dans un fichier text
    @param path
    */
    public static String path;//chemin commun à tous les files
    private FileWriter  writer; //va nous permettre d'écrire un fichier texte
    

/**
     * créer une sauvegarde
    *   @param filename de type String
    * @param game de type Gamepanel
    * écrit un fichier texte à partir des attribu de game 
    * @return format fichier sauvegarde:
            nom equipe 1
                nombre de membres 
                Verre pseudo
                Verre position
                Verre Vie
                Verre nb points d'action
                inventraire taille
                inventaire nom munition
                inventaire degats munition
                inventaire rayon
            même informations pour l'equipe 2
            valeur index equipe courante
            valeur index du verre Courant
            valeur durée tour
            valeur taille de la map
            boolean si l'ia est activé
    */
    public void save(GamePanel game,String filename){
        path="savefiles/";
        try{
            File file=new File(path+filename);
            System.out.println(file.getPath());
            FileWriter writertmp=new FileWriter(file);
            writer=writertmp;
            writer.write(game.getTabTeam()[0].getTeamModel().toString()); //on y écrit les différent états du jeux
            writer.write(game.getTabTeam()[1].getTeamModel().toString());
            writer.write(game.getindexteam()+"\n");
            writer.write(game.getindexCurrentWorm()+"\n");
            writer.write(String.valueOf(Settings.getTurnDuration())+"\n");
            writer.write(Settings.getMapSize()+"\n");
            writer.write(String.valueOf(Settings.getIaActivated()));
           
           writer.close();
            System.out.println("La sauvegarde à été creer");
            
        }
        catch(FileNotFoundException e){ //s'enclanche si le chemin est incorect
            System.out.println("le fichier n'a pas été trouver");
        }
        catch(IOException e){ //autre type d'erreur
            System.out.println("On ne peut pas créer le fichier");
        }
    }

    /**
     * charge une sauvegarde
    *   @param savefile de type File
    * @param game de type GamePanel
    * lie savefile et modifie game selon ses champs
    * 
    */

    public  void load(File savefile,GamePanel game){ 
        
        LinkedList<String> list=new LinkedList<String>();
        try(BufferedReader read=new BufferedReader(new FileReader(savefile))){
            /*
            trouver condition pour que la methode vérifie que c'est bien une sauvegarde
            */
            String lineFile;
            while((lineFile=read.readLine())!=null){//tant que le fichier contient une line
                list.add(lineFile);
            }


            //initialiser verre equipe 1 + armes equipe 1
            Team team1=new Team(list.get(0));
            //list.get(1)fait réference au nombre de verre par équipe
            int line=2; //line où on commence l'initialisation des verrs
            for(int i=0;i<Integer.valueOf(list.get(1));i++){
                int j=0;
                    Worm w=new Worm(list.get(line+(j++)),
                    new Position(Integer.valueOf(list.get(line+(j++))), Integer.valueOf(list.get(line+(j++)))),team1,
                    Integer.valueOf(list.get(line+(j++))),Integer.valueOf(list.get(line +(j++))),45,45);
                    line+=j;
                    team1.addWorm(w);
            }
           int debut=Integer.valueOf(list.get(line));
           System.out.println(debut);
            for(int i=0;i<debut;i++){//initialisation arme equipe1
                int j=1;
               Weapon weapon=new Weapon(list.get(line+(j++)),Integer.valueOf(list.get(line+(j++))),
                 false, Integer.valueOf(list.get(line+(j++))), Integer.valueOf(list.get(line+(j++))));
                 line+=j-1;
                 team1.addWeapon(weapon);
            }
            line++;
            line++;
            //initialiser verre equipe 2 + armes equipe 2
            System.out.println("ligne:"+line);
            Team team2=new Team(list.get(line++));
            
             int debut2=Integer.valueOf(list.get(line++));
            for(int i=0;i<debut2;i++){
                int j=0;
                    Worm w=new Worm(list.get(line+(j++)),
                    new Position(Integer.valueOf(list.get(line+(j++))), Integer.valueOf(list.get(line+(j++)))),team2,
                    Integer.valueOf(list.get(line+(j++))),Integer.valueOf(list.get(line +(j++))),45,45);
                    line+=j;
                    team2.addWorm(w);
            }
            debut=Integer.valueOf(list.get(line));
            for(int i=0;i<debut;i++){//initialisation arme equipe2
                int j=1;
                Weapon weapon=new Weapon(list.get(line+(j++)),Integer.valueOf(list.get(line+(j++))),
                 false, Integer.valueOf(list.get(line+(j++))), Integer.valueOf(list.get(line+(j++))));
                 line+=j-1;
                 team2.addWeapon(weapon);
            }
            line++;
            int indexTeam=Integer.valueOf(list.get(++line));
            int indexCurrentWorm=Integer.valueOf(list.get(++line));
            Settings.setTurnDuration(Integer.valueOf(list.get(++line)));
            Settings.setMapSize(list.get(++line));
            Settings.setIa(Boolean.valueOf(list.get(++line)));
            TeamView t1=new TeamView(team1);
            System.out.println("taille: "+t1.getTeam()[0].getRenderHeight());
            TeamView t2=new TeamView(team2);
           
           

            //Modifier les setteur du gamepanel
            game.setindexCurrentWorm(indexCurrentWorm);
            game.setIndexTeam(indexTeam);
            game.setTeamtab(t1,t2);
            game.setTour(new TourView(game.getTabTeam()[game.getindexteam()].getTeam()[game.getindexCurrentWorm()], game.getTabTeam()[(game.getindexteam()+1)%2], game)) ;  
            game.update();       
            return;
        }
        catch(FileNotFoundException e){
            System.out.println("Fichier introuvable");
        }
        catch(IOException e){
            System.err.println("Erreur");
        }
        return;
    }

    public static void main(String[] args) {
         GamePanel game=new GamePanel();
         game.pauseGame();
         SaveLoad load=new SaveLoad();
         load.save(game,"sauvegarde0.txt");
        load.load(new File("savefiles/sauvegarde0.txt"), game);
    
        
    }

    
    
}
