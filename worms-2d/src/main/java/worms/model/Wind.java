package worms.model;

public final class Wind {
    private final double speed;     // puissance du vent en m/s
    private final double direction; // radians

    public Wind(double speed, double direction) {
        if (speed < 0) throw new IllegalArgumentException("speed must be >= 0");
        this.speed = speed;
        this.direction = direction;
    }

    public double getSpeed() { return speed; }
    public double getDirection() { return direction; }

    /** 
     * @return String
     */
    @Override
    public String toString() {
        return String.format("Wind[speed=%.2f m/s, dir=%.2frad]", speed, direction);
    }
}