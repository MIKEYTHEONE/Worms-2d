package worms.model.experimental ; 

import java.util.Objects;
import java.util.Random;
import worms.model.Worm;
import worms.model.Environment;
import worms.model.Wind;


public class ProjectileImpl implements Projectile22 {
    private static final double REFERENCE_SPEED = 20.0;

    private final String name;
    private final int damage;
    private final boolean delayed;
    private int ammo;
    private final double baseRange;
    private final double dropChance;

    public ProjectileImpl(String name, int damage, boolean delayed, int ammo, double baseRange, double dropChance) {
        this.name = Objects.requireNonNull(name, "name");
        if (damage < 0) throw new IllegalArgumentException("damage >= 0");
        if (ammo < 0) throw new IllegalArgumentException("ammo >= 0");
        if (baseRange < 0) throw new IllegalArgumentException("baseRange >= 0");
        if (dropChance < 0.0 || dropChance > 1.0) throw new IllegalArgumentException("dropChance in [0,1]");

        this.damage = damage;
        this.delayed = delayed;
        this.ammo = ammo;
        this.baseRange = baseRange;
        this.dropChance = dropChance;
    }


    @Override 
    public String getName() { 
        return name; 
    }
    @Override public int getDamage() { 
        return damage; 
    }
    @Override public boolean isDelayed() { 
        return delayed; 
    }
    @Override public int getAmmo() { 
        return ammo; 
    }
    @Override public double getBaseRange() { 
        return baseRange; 
    }
    @Override public double getDropChance() { 
        return dropChance; 
    }

    @Override public boolean isEmpty() { 
        return ammo <= 0; 
    }

    @Override
    public void reload(int count) {
        if (count <= 0) return;
        ammo = Math.addExact(ammo, count);
    }

    private void consumeOne() { // consomme une musnition
        if (ammo > 0) ammo--;
    }

    @Override
    //simulation physique 
    public double computeEffectiveRange(double angleRad, double speed, Wind wind, Environment env) {
        double speedFactor = Math.max(0.01, speed / REFERENCE_SPEED);
        double densityFactor = env.getDensityFactor();
        double windProjection = 0.0;
        if (wind != null) {
            double relative = wind.getDirection() - angleRad;
            windProjection = wind.getSpeed() * Math.cos(relative) * 0.2;
        }
        double effective = (baseRange * speedFactor) / densityFactor + windProjection;
        return Math.max(0.0, effective);
    }


    @Override
    //simulation tir reel 
    public boolean fireAt(Worm target, double distanceToTarget, double angleRad, double speed, Wind wind, Environment env) {
        Objects.requireNonNull(target, "target"); // si target null sa met une erreur 
        if (isEmpty()) return false;
        consumeOne();
        double effectiveRange = computeEffectiveRange(angleRad, speed, wind, env); // portée reel des conditions 
        boolean hit = distanceToTarget <= effectiveRange; //si la cible a une distance valide , true sinon false
        if (hit) {
            target.subirDegats(this.damage);  // inflige les degats a la cible
        }
        return hit; 
    }

    @Override
    public String toString() {
        return String.format("%s (dmg=%d, ammo=%d, baseRange=%.1f, drop=%.2f)",
            name, damage, ammo, baseRange, dropChance);

            
    }

   // reflechir sur comment restructurer cette fonction é
    public static ProjectileImpl dropPreset(String preset) {
        switch (preset) { 
            case "Explosive": return new ProjectileImpl("Explosive", 80, false, 1, 15.0, 0.10);
            case "Rocket":    return new ProjectileImpl("Rocket", 50, false, 1, 30.0, 0.25);
            case "Bullet":    return new ProjectileImpl("Bullet", 20, false, 10, 40.0, 0.65);
            case "Plasma":    return new ProjectileImpl("Plasma", 120, true, 1, 25.0, 0.01);
            default: throw new IllegalArgumentException("unknown preset");
        }
    }
}