
package worms.model;

public enum Environment {
    AIR(1.0),
    WATER(5.0),
    SOIL(10.0);

    private final double densityFactor;
    Environment(double densityFactor) { this.densityFactor = densityFactor; }
    public double getDensityFactor() { return densityFactor; }
}