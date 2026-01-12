package worms.model;

public class Settings {

    private static int wormsPerTeam = 1;

    private static int turnDuration = 45; //en secondes

    private static String mapSize = "Medium"; //Taille de la carte (placeholder, pas encore branché)
    private static boolean iaActivated=false; //par défaut l'ia nest pas activée

    /** 
     * @return int
     */
    //getters:
    public static  int getWormsPerTeam(){
        return wormsPerTeam;
    }

    /** 
     * @return int
     */
    public static int getTurnDuration(){
        return turnDuration;
    }

    /** 
     * @return String
     */
    public static String getMapSize(){
        return mapSize;
    }
    /** 
     * @return boolean
     */
    public static boolean getIaActivated(){
        return iaActivated;
    }

    /** 
     * @param newWormsPerTeam
     */
    //setters:
    public static void setWormsPerTeam(int newWormsPerTeam){
        wormsPerTeam = newWormsPerTeam;
    }

    /** 
     * @param newTurnDuration
     */
    public static void setTurnDuration(int newTurnDuration){
        turnDuration = newTurnDuration;
    }

    /** 
     * @param newMapSize
     */
    public static void setMapSize(String newMapSize){
        mapSize = newMapSize;
    }

    /** 
     * @param isIaActivated
     */
    public static void setIa(boolean isIaActivated){
        iaActivated=isIaActivated;
    }

    //remettre les valeurs par défaut:
    public static void resetDefaults(){
        wormsPerTeam = 1;
        turnDuration = 45; //en secondes
        mapSize = "Medium";
        iaActivated=false;
    }

    /** 
     * @return Settings
     */
    //une copie des parametres
    public Settings copy(){
        Settings s = new Settings();
        s.wormsPerTeam = this.wormsPerTeam;
        s.turnDuration = this.turnDuration;
        s.mapSize = this.mapSize;
        s.iaActivated=iaActivated;
        return s;
    }
}
