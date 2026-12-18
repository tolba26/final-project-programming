package com.racing;

// Bike: light and agile vehicle
public class Bike extends Vehicle {

    // bike stats
    public Bike() {
        super(VehicleType.BIKE, 195, 125, 0.95, 0.7, 34, 12);
    }

    // crash speed loss
    @Override
    protected void onCollision() {
        reduceSpeed(0.7);
    }

    // special effect text
    @Override
    public String getSpecialEffect() {
        return "Turns very sharply, but hitting an obstacle costs a lot of speed.";
    }
}
