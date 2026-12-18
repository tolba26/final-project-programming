package com.racing;

// Obstacle: a cone, barrel or rock that slows cars
public class Obstacle extends TrackObject {

    // look names
    public static final String CONE = "cone";
    public static final String BARREL = "barrel";
    public static final String ROCK = "rock";

    // fields
    private final String look;

    // constructor
    public Obstacle(String look, double x, double y, double size) {
        super(x, y, size, size);
        this.look = look;
    }

    // hit effect
    @Override
    public void applyEffect(Vehicle vehicle) {
        if (vehicle.hitObstacle()) {
            flash();
        }
    }

    // obstacle check
    @Override
    public boolean isObstacle() { return true; }

    // look getter
    @Override
    public String getLook() { return look; }
}
