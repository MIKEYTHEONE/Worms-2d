
package worms.model;

public class Game {
    /**
     * Cette classe implémente toutes les fonctions nécessaires au bon déroulement de la partie.
     */
    private Team equipeA;
    private Team equipeB;
    private int tourActuel;
    private boolean partieTerminee;
    private int indexVerA = 0;
    private int indexVerB = 0;

    private int mortsAAvant = 0;
    private int mortsBAvant = 0;

    public Game(Team equipeA, Team equipeB) {
        this.equipeA = equipeA;
        this.equipeB = equipeB;
        this.tourActuel = 0;
        this.partieTerminee = false;
    }

    public Game(Team equipeA, Team equipeB,int tourActuel,boolean partieTerminee,int indexVerA,int indexVerB){
        this.equipeA = equipeA;
        this.equipeB = equipeB;
        this.tourActuel = tourActuel;
        this.partieTerminee = partieTerminee;
        this.indexVerA=indexVerA;
        this.indexVerB=indexVerB;
    }

    public Team getEquipeA(){
        return this.equipeA;
    }

    public Team getEquipeB(){
        return this.equipeB;
    }

    public void calculScore(){
        if (partieTerminee) return;

        equipeA.retirerMorts();
        equipeB.retirerMorts();

        int mortsA = equipeA.getNbreLostWorms();
        int mortsB = equipeB.getNbreLostWorms();

        int nouveauxMortsA = mortsA - mortsAAvant;
        int nouveauxMortsB = mortsB - mortsBAvant;

        equipeA.getScore().addPointScoreManche(nouveauxMortsB);
        equipeB.getScore().addPointScoreManche(nouveauxMortsA);

        mortsAAvant = mortsA;
        mortsBAvant = mortsB;

        if (equipeA.getMembres().isEmpty()) {
            equipeB.getScore().addPointScoreGlobal();
            partieTerminee = true;
        } else if (equipeB.getMembres().isEmpty()) {
            equipeA.getScore().addPointScoreGlobal();
            partieTerminee = true;
        }

    }

    public Team getEquipeActive() { // retourne l'équipe qui doit jouer sur le tour actuel
        return (tourActuel % 2 == 0) ? equipeA : equipeB;
    }

    public Team getEquipeEnnemie() { // retourne l'équipe qui ne joue pas sur le tour actuel
        return (tourActuel % 2 == 0) ? equipeB : equipeA;
    }

    public Worm getVerActif() { // retourne le ver qui doit jouer dans ce tour
        Team active = getEquipeActive();
        int index = (tourActuel % 2 == 0) ? indexVerA : indexVerB;
        if (active.getMembres().isEmpty()) return null; // si l'équipe n'a aucun membres, renvoie aucun ver
        return active.getMembres().get(index % active.getMembres().size()); // renvoie le ver à la position de l'index
    }

    public void tourSuivant() {
        if (partieTerminee) return;

        tourActuel++;
        if (tourActuel % 2 == 0) {
            indexVerA++;
        } else {
            indexVerB++;
        }

        retirerVersMorts();

        calculScore();

        if (equipeA.getMembres().isEmpty() || equipeB.getMembres().isEmpty()) { // si une équipe n'a plus de membres = partie terminée
            partieTerminee = true;
        }
    }

    public boolean isPartieTerminee() {
        return partieTerminee;
    }

    public Team getEquipeGagnante() {
        if (!partieTerminee) return null;
        if (equipeA.getMembres().isEmpty()) return equipeB;
        if (equipeB.getMembres().isEmpty()) return equipeA;
        return null;
    }

    public void retirerVersMorts() { // supprime les vers potentiellement morts
        equipeA.retirerMorts();
        equipeB.retirerMorts();
    }

    public String toString(){
        return "Equipe1:" + equipeA.toString() + "\n Equipe2: "+equipeB.toString() +"\n tour actuel: " + tourActuel
         +  "\n Partie terminé?: "+ partieTerminee + "\n indexVerA:" + indexVerA + "\n indexverB:"+ indexVerB;
    }
}
