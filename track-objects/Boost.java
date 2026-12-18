package com.racing;

// Boost: a pad that gives a car a short speed boost
public class Boost extends TrackObject {

    // constants
    public static final double BOOST_SECONDS = 2.0;
    public static final String LOOK = "boost";

    // arrow angle
    private final double arrowDirection;

    // constructor
    public Boost(double x, double y, double width, double height, double arrowDirection) {
        super(x, y, width, height);
        this.arrowDirection = arrowDirection;
    }

    // speed boost
    @Override
    public void applyEffect(Vehicle vehicle) {
        vehicle.activateBoost(BOOST_SECONDS);
        flash();
    }

    // look getter
    @Override
    public String getLook() { return LOOK; }

    // drawing angle
    @Override
    public double getDirection() { return arrowDirection; }
}
