package com.racing;

// VehicleType: list of selectable vehicles
public enum VehicleType {

    // values
    SPORTS_CAR("Sports Car"),
    TRUCK("Truck"),
    BIKE("Bike");

    // display name
    private final String displayName;

    VehicleType(String displayName) {
        this.displayName = displayName;
    }

    // create vehicle
    public Vehicle createVehicle() {
        switch (this) {
            case TRUCK: return new Truck();
            case BIKE:  return new Bike();
            default:    return new SportsCar();
        }
    }

    // name text
    @Override
    public String toString() {
        return displayName;
    }
}
