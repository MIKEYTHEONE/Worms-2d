package worms.model.experimental; 


import worms.model.Worm;
import worms.model.Environment;
import worms.model.Wind;

public interface Projectile22 {
    // role de cette interface: décrit ce q'un projectile EST et ce qu'il peut faire 
    
    String getName();
    int getDamage();
    boolean isDelayed();
    int getAmmo();
    double getBaseRange();
    double getDropChance();

    boolean isEmpty();
    void reload(int count);

    double computeEffectiveRange(double angleRad, double speed, Wind wind, Environment env);
    // pour computeEffectiveRange env prend en compte la densite de l'environnement mais on pourrais ajouter les obstacles, gravite , latitude etc
    boolean fireAt(Worm target, double distanceToTarget, double angleRad, double speed, Wind wind, Environment env);
    // fireAt renvoie true si le projectile atteint la cible, false sinon
    // elle verifie donc : 
    // cible ateint ? 
    // munitions dispo ?
    // baseRange suffisant ?
    // vent empeche le tir ? 
}