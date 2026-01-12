package worms.model;
import java.util.ArrayList;

public class Team {
    private String nom;
    private ArrayList<Worm> membres = new ArrayList<>();
    private ArrayList<Weapon> inventaire = new ArrayList<>();
    private Score score;
    private int initialTeamSize;

    public Team(String nom) {
        this.nom = nom;
        this.score = new Score();
    }

    public Team(String nom, ArrayList<Worm> membres) {
        this.nom = nom;
        this.membres = membres != null ? membres : new ArrayList<>(); 
        this.score = new Score(); 
        this.initialTeamSize = this.membres.size(); 
}

    public Team(String nom,ArrayList<Worm> membres,ArrayList<Weapon> inventaire){
        this.nom=nom;
        this.membres=membres;
        this.inventaire=inventaire;
        this.score = new Score();
        this.initialTeamSize = this.membres.size(); 
    }

    /** 
     * @return int
     */
    public int getInitialTeamSize(){
        return this.initialTeamSize;
    }

    /** 
     * @return int
     */
    public int getNbreLostWorms(){
        return this.initialTeamSize - membres.size();
    }

    /** 
     * @return Score
     */
    public Score getScore(){
        return score;
    }

    /** 
     * @return int
     */
    public int getVieTotale() {
        int r = 0;
        for (int i = 0; i < this.membres.size(); i++) {
            r += this.membres.get(i).getVie();
        }
        return r;
    }
    /** 
     * @return int
     */
    public int nbMembers(){
        return membres.size();
    }

    /** 
     * @param w
     * @return boolean
     */
    public boolean addWeapon(Weapon w) {
        for(int i = 0; i < this.inventaire.size(); i++) {
            if(w.getNom().equals(this.inventaire.get(i).getNom())) {
                System.out.println("Cette arme est déjà dans l'inventaire de l'équipe : " + this.nom);
                return false;
            }
        }
        this.inventaire.add(w);
        return true;
    }

    public void retirerMorts() {
        this.membres.removeIf(Worm::estMort);
    }

    /** 
     * @return String
     */
    public String getNom() {
        return this.nom;
    }

    /** 
     * @param i
     * @return Worm
     */
    public Worm get(int i) {
        return this.membres.get(i);
    }

    /** 
     * @return ArrayList<Worm>
     */
    public ArrayList<Worm> getMembres() {
        return this.membres;
    }

    /** 
     * @return String
     */
    public String getInventaireString() {
        StringBuilder sb = new StringBuilder();
        sb.append(inventaire.size() +"\n");
        for (Weapon w : inventaire) {
            if (w.getMunitions() > 0) {
                sb.append(w.toString()).append("\n");
            }
        }
    return sb.toString();
}

    /** 
     * @return ArrayList<Weapon>
     */
    public ArrayList<Weapon> getInventaire() {
        return this.inventaire;
    }

    /** 
     * @param a
     */
    public void addWorm(Worm a) {
        a.setTeam(this);
        this.membres.add(a);
        this.initialTeamSize = Math.max(this.initialTeamSize, membres.size());
    }

    /** 
     * @return int
     */
    public int nombreDeMembres() {
        return this.membres.size();
    }

    /** 
     * @return String
     */
    public String toString() {
        String t = nom+"\n"+nbMembers()+"\n";
        for (int i = 0; i < this.membres.size(); i++) {
            t += this.membres.get(i).toString() + "\n";
        }
        t+=getInventaireString()+"\n";
        
        return t;
    }
}
