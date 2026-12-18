package com.racing;

// Truck: slow and heavy vehicle
public class Truck extends Vehicle {

    // truck stats
    public Truck() {
        super(VehicleType.TRUCK, 165, 95, 0.35, 2.2, 52, 26);
    }

    // crash speed loss
    @Override
    protected void onCollision() {
        reduceSpeed(0.12);
    }

    // special effect text
    @Override
    public String getSpecialEffect() {
        return "Slow and heavy: obstacles barely slow it down and it pushes others away.";
    }
}
