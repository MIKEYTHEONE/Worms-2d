package worms.model;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import static java.util.concurrent.TimeUnit.SECONDS;
public class Tour {
    /**
     * Cette classe implémente les fonctions nécessaires au bon déroulement d'un tour.
     */
    private static int index = 1;
    private int numeroTour;
    private Worm verActif;
    private Team equipeActive;
    private Team equipeEnnemi;
    private boolean termine;
    private Countdown timer;

    public Tour(Worm verActif, Team equipeEnnemi) {
        this.verActif = verActif;
        this.equipeActive = verActif.getTeam();
        this.equipeEnnemi = equipeEnnemi;
        this.termine = false;
        this.numeroTour = index++;
        timer=new Countdown();
    }

    public Tour(Worm verActif, Team equipeEnnemi,boolean termine){
        new Tour(verActif, equipeEnnemi);
        this.termine = termine;
    }

    /** 
     * @param dx
     */
    public void deplacerVer(int dx) {
        verActif.getPosition().deplacer(dx, 0);
    }

    /** 
     * @param passerTour(
     * @return boolean
     */
    public boolean tirerSur(String nomArme, String nomCible) { // renvoie si True si le tir est réussi
        Weapon chosenWeapon = equipeActive.getInventaire().stream() // selectionne le projectile souhaité
            .filter(p -> p.getNom().equalsIgnoreCase(nomArme)) // trie en prenant que les projectiles avec le nom souhaité
            .findFirst().orElse(null); // renvoie le premier si trouvé sinon renvoie null

        if (chosenWeapon == null) return false; // renvoie False si projectile non trouvé
        if(!chosenWeapon.peutTirer()) return false; // renvoie False si pas de munitions disponible

        Worm cible = equipeEnnemi.getMembres().stream() // selectionne le ver ciblé
            .filter(w -> w.getPseudo().equalsIgnoreCase(nomCible)) // trie en fonction du nom rentré
            .findFirst().orElse(null); // renvoie le premier si trouvé sinon renvoie null

        if (cible == null) return false; // renvoie False si cible non trouvé

        cible.subirDegats(chosenWeapon.getDegats());
        chosenWeapon.consommerMunition();
        
        equipeEnnemi.retirerMorts(); // retirer les morts si cible tué
        termine = true; // tour terminé
        return true;
    }

    public void passerTour() {
        this.termine = true;
    }

    /** 
     * @return boolean
     */
    public boolean estTermine() {
        return this.termine;
    }

    /** 
     * @return Worm
     */
    public Worm getVerActif() {
        return verActif;
    }

    /** 
     * @return Team
     */
    public Team getEquipeActive() {
        return equipeActive;
    }

    /** 
     * @return Team
     */
    public Team getEquipeEnnemi() {
        return equipeEnnemi;
    }

    /** 
     * @return int
     */
    public int getNumeroTour() {
        return numeroTour;
    }
    /** 
     * @return Countdown
     */
    public Countdown timer(){
        return  timer;
    }
    
//compteur qui va représenter la duré du tour quand le compteur est à 0 le tour est terminé
public class Countdown {
    final ScheduledExecutorService scheduler;
    final Runnable runnable;
    public Countdown(){
        scheduler=Executors.newScheduledThreadPool(1);

        runnable= new Runnable() {
      int countdownStarter = Settings.getTurnDuration();

      public void run() {
        System.out.println(countdownStarter);
        countdownStarter--;

        if (countdownStarter < 0) {
            scheduler.shutdown();
            passerTour();
        }
      }
    };
     scheduler.scheduleAtFixedRate(runnable, 0, 1, SECONDS);
    }
    
        
     
  
}
}
