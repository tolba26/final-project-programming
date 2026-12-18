package com.racing;

// OilSpill: oil patch that makes a car slide without steering
public class OilSpill extends TrackObject {

    // slide time
    public static final double SLIDE_SECONDS = 1.0;

    // constructor
    public OilSpill(double x, double y, double width, double height) {
        super(x, y, width, height);
    }

    // look name
    public static final String LOOK = "oil";

    // look getter
    @Override
    public String getLook() { return LOOK; }

    // start sliding
    @Override
    public void applyEffect(Vehicle vehicle) {
        vehicle.startSliding(SLIDE_SECONDS);
        flash();
    }
}
