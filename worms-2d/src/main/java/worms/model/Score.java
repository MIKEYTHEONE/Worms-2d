package worms.model;


public class Score {
    private int teamScoreGlobal;
    private int teamScoreManche;
    
    public Score(){
        this.teamScoreGlobal = 0;
        this.teamScoreManche = 0;
    }

    public void addPointScoreGlobal(){
        this.teamScoreGlobal ++;
    }
    /** 
     * @param pts
     */
    public void addPointScoreManche(int pts){
        this.teamScoreManche += pts;
    }

    /** 
     * @return int
     */
    public int getTeamScoreGlobal(){
        return teamScoreGlobal;
    }

    /** 
     * @return int
     */
    public int getTeamScoreManche(){
        return teamScoreManche;
    }

    public void resetScoreManche() {
        teamScoreManche = 0;
    }
}