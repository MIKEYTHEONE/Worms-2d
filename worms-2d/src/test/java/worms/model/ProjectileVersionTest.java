package worms.model;

import org.junit.jupiter.api.Test;

import worms.model.experimental.ProjectileImpl;

import static org.junit.jupiter.api.Assertions.*;

public class ProjectileVersionTest {

    
    // on commence avec les test basic 

    //--------------------------------------------------------------------------------------------------------------------------------------
    // verifie le nom du projectile
    @Test
    public void testProjectileVersion() { 
        ProjectileImpl projectile = new ProjectileImpl("Rocket", 70, true, 5, 10.0, 0.5); 
         
        assertEquals("Rocket", projectile.getName());
    }

    // verifie si le projectile est vide
    @Test
    public void testIsEmpty() { 
        ProjectileImpl projectile = new ProjectileImpl("Rocket", 70, true, 0, 10.0, 0.5); 
        assertTrue(projectile.isEmpty());

        ProjectileImpl projectile2 = new ProjectileImpl("Bullet", 30, false, 10, 10.0, 0.5); 
        assertFalse(projectile2.isEmpty());
    }


    //-------------------------------------------------------------------------------------------------------------------------------------
    //tests du constructeur 

    
    // test si le constructeur rejette bien les valeurs invalides type (damage <0 , ammo<0, etc)
    @Test
    void constructorShouldRejectNegativeDamage() { 
        assertThrows(IllegalArgumentException.class, () ->
            new ProjectileImpl("Rocket", -10, false, 1, 10.0, 0.5)
        );
    }

    //-------------------------------------------------------------------------------------------------------------------------------------
    // on test la fonction reload



    //reload doit augmenter l’ammo quand le nombre fourni est positif
    @Test
    void reloadShouldIncreaseAmmoWhenPositive() {
        ProjectileImpl p = new ProjectileImpl("Bullet", 10, false, 5, 10.0, 0.5);
        p.reload(3);
        assertEquals(8, p.getAmmo());
    }

    //reload ne doit rien changer si le nombre fourni est nul ou négatif
    @Test
    void reloadShouldDoNothingWhenNonPositive() {
        ProjectileImpl p = new ProjectileImpl("Bullet", 10, false, 5, 10.0, 0.5);
        p.reload(-1);
        assertEquals(5, p.getAmmo());
    }

    //--------------------------------------------------------------------------------------------------------------------------------------

    // mtn on va tester la fonciton computeEffectiveRange

    //test 1 :
    
    // sans vent , environnement AIR


    @Test
    void computeRangeNoWindAir() {
        ProjectileImpl p = new ProjectileImpl("Rocket", 50, false, 1, 30.0, 0.5);

        double angle = Math.PI / 4;
        double speed = 20.0; // vitesse de referance = 1
        Environment env = Environment.AIR;

        double range = p.computeEffectiveRange(angle, speed, null, env);

        assertEquals(30.0, range, 1e-6);  // le resultat attendu est juste baseRange car rien n'influence la portee

        // explication :
        // le 3e argument est la tolerance 
        // "1e-6 " signifie 1 * 10^(-6), soit 0.000001
        // en gros sa veut dire le maximum "d'arrondi" autorisé

    }

    //test 2  :

   // objectif : dans notre class ProjectileImpl , on a "double speedFactor = Math.max(0.01, speed / REFERENCE_SPEED);"
   // on veut tester que cette ligne fonctionne bien , svd que si la vitesse est tres basse , on utilise bien le minimum 0.01

    @Test
    void computeRangeSpeedVeryLowUsesMinimumSpeedFactor() {
        ProjectileImpl p = new ProjectileImpl("Bullet", 20, false, 1, 40.0, 0.5);

        double range = p.computeEffectiveRange(0.0, 0.0001, null, Environment.AIR);

        assertEquals(0.4, range, 1e-6);
    }

    // explication : 
    // - mettre la vitesse a quasi null 
    // - pour forcer l'utilisation du speedFactor minimum de 0.01
    // - calcul de la portée est donc : 40 * 0.01 = 0.4
    // - on verifie que le resultat est bien 0.4



    // test 3 :
    
    
    //  on va test le vent dans la même direction que l’angle → cos(0) = 1 → +windSpeed * 0.2
    // donc plus rapide car augmente la portée

    @Test
    //La portée doit augmenter quand il y a un vent arrière (traduction) 
    void computeRangeTailWindIncreasesRange() {
        ProjectileImpl p = new ProjectileImpl("Rocket", 50, false, 1, 30.0, 0.5); // baseRange = 30.0

        Wind wind = new Wind(10.0, Math.PI / 2); // on cree le vent de 10 m/s vers le haut ∏/2 (∏ = c'est un pi) (meme direction que l'angle)
        double angle = Math.PI / 2;

        double noWind = p.computeEffectiveRange(angle, 20.0, null, Environment.AIR); // pas de vent , pas d'effet , portee 30
        double withWind = p.computeEffectiveRange(angle, 20.0, wind, Environment.AIR); // avec vent , portee augmente 30+2 = 32

        assertTrue(withWind > noWind); 
    }

    //explication :
    // rappel du code "windProjection = wind.getSpeed() * Math.cos(relative) * 0.2;"
    // realive = 0 ( mm direction)
    // alors cos(0) = 1
    // donc windProjection est positif
    // donc la portée est augmentee 



    //test 4 : 
    
    //vent de face , donc diminue la portee ( mm principe)

    @Test
    void computeRange_HeadWind_DecreasesRange() {
        ProjectileImpl p = new ProjectileImpl("Rocket", 50, false, 1, 30.0, 0.5);

        double angle = 0.0;
        Wind wind = new Wind(10.0, Math.PI); // direction opposée

        double noWind = p.computeEffectiveRange(angle, 20.0, null, Environment.AIR);
        double withWind = p.computeEffectiveRange(angle, 20.0, wind, Environment.AIR);

        assertTrue(withWind < noWind);
    }


    //test 5 :

    // porter jms negatif 

    @Test
    void computeRange_ShouldNeverBeNegative() {
        ProjectileImpl p = new ProjectileImpl("Plasma", 120, true, 1, 25.0, 0.5);

        Wind wind = new Wind(9999.0, Math.PI);  
        double range = p.computeEffectiveRange(0.0, 10.0, wind, Environment.AIR);

        assertTrue(range >= 0.0);
    }
















}
