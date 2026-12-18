package com.racing;

// SportsCar: fastest vehicle, spins after crash
public class SportsCar extends Vehicle {

    // sports car stats
    public SportsCar() {
        super(VehicleType.SPORTS_CAR, 220, 145, 0.6, 1.0, 40, 20);
    }

    // crash speed loss and spin
    @Override
    protected void onCollision() {
        reduceSpeed(0.45);
        startSpin(0.45);
    }

    // special effect text
    @Override
    public String getSpecialEffect() {
        return "Very fast, but it spins out of control after hitting an obstacle.";
    }
}
