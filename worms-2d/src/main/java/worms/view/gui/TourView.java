package worms.view.gui;
import java.util.Random;

import javax.swing.JPanel;

import worms.model.Tour;
import worms.model.Worm;

public class TourView extends JPanel{
    /**
     * représente le tour coté gui
     */
    private Tour model; 
    private TeamView enemyTeam;
    private WormView currentWorm;
    private  TeamView actifTeam;
    private boolean end;
    GamePanel game;
    public TourView(WormView verActif, TeamView equipeEnnemi,GamePanel game){
        model=new Tour(verActif.getmodel(), equipeEnnemi.getTeamModel());
        enemyTeam=equipeEnnemi;
        currentWorm=verActif;
        actifTeam=currentWorm.getTeam();
        this.game=game;
        JPanel countdown=new JPanel();
        countdown.setLayout(null);
        this.add(countdown);
        this.end=false;
    }
    /**
     * 
     * @return enemyTeam;
     */

    public TeamView getEnemyTeam(){
        return enemyTeam;
    }
    /**
     * 
     * @return currentWorm.getTeam()
     */
    public TeamView getActifTeam(){
        return currentWorm.getTeam();
    }
    /**
     * 
     * @return currentWorm;
     */
    public WormView getCurrentWorm(){
        return currentWorm;
    }
    //passer au tour suivant 
     public void changeTour(){
        //change equipe si on est arrivé au bout de l'equipe actif
         if(game.getindexCurrentWorm()==this.actifTeam.getTeam().length-1){
                game.setindexCurrentWorm(0);
                game.setIndexTeam(game.getindexteam()+1);
                game.setTour(new TourView(enemyTeam.getTeam()[game.getindexCurrentWorm()],actifTeam,game));
            }
            //sinon on passe juste au prochain verre de la liste
            else{
                game.setindexCurrentWorm(game.getindexCurrentWorm()+1);
                game.setTour(new TourView(actifTeam.getTeam()[game.getindexCurrentWorm()], enemyTeam, game));
            }
        System.out.println("changement de tour");
    }
    //si le tour est terminer on passe au suivant
    public void update(){
        if(this.finish()){
            this.changeTour();
        }
        else if (isIa()) {
            tourIa();
        }
        else{
            return;
        }
    }
    public boolean finish(){
        // /si le compte à rebours du model est terminé ou l'on décide de le terminé prématurément
        return this.model.estTermine()||end; 
    }
    public void setEnd(boolean end){
        this.end=end;

    }
    //controle le verre courant quand il s'agit d'une ia
    public void tourIa(){
        if(isIa()){
            Worm worm=currentWorm.getmodel();
            Random rand=new Random();
            while(!this.finish()){
                int action= rand.nextInt(0, 3);
                switch(action){
                    case 0: worm.pressLeft();
                    case 1: worm.pressRight();
                    case 2: worm.requestJump();
                    game.update();
                }
                
            }
        }
        return;
    }

    public boolean isIa(){
        return currentWorm.getmodel().isIa();
    }


    
}
