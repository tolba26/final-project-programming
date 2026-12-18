package com.racing;

// Player: one racer with name, vehicle, keys and race progress
public class Player {

    // identity fields
    private final int number;
    private final String name;
    private final Vehicle vehicle;

    // held keys
    private boolean accelerating, braking, turningLeft, turningRight;

    // race progress fields
    private int lapsCompleted = 0;
    private int nextCheckpointIndex = 0;
    private double offRoadTime = 0;
    private double wrongWayTime = 0;
    private double lapStartTime = 0;
    private double bestLapTime = -1;
    private double finishTime = -1;
    private double raceTime = 0;
    private int respawnCount = 0;
    private boolean wrongWayRespawn;

    // constructor
    public Player(int number, String name, Vehicle vehicle) {
        this.number = number;
        this.name = name;
        this.vehicle = vehicle;
    }

    // set keys
    public void setControls(boolean accelerate, boolean brake, boolean left, boolean right) {
        accelerating = accelerate;
        braking = brake;
        turningLeft = left;
        turningRight = right;
    }

    // checkpoint pass
    public void passCheckpoint() {
        nextCheckpointIndex++;
    }

    // lap complete
    public void completeLap(double raceTime) {
        lapsCompleted++;
        nextCheckpointIndex = 0;
        double lapTime = raceTime - lapStartTime;
        if (bestLapTime < 0 || lapTime < bestLapTime) {
            bestLapTime = lapTime;
        }
        lapStartTime = raceTime;
    }

    // race finished
    public void markFinished(double raceTime) {
        finishTime = raceTime;
    }

    // player timer
    public void updateTimer(double raceClock) {
        raceTime = isFinished() ? finishTime : raceClock;
    }

    // off road and wrong way timers
    public void addOffRoadTime(double dt) { offRoadTime += dt; }
    public void resetOffRoadTime() { offRoadTime = 0; }
    public void addWrongWayTime(double dt) { wrongWayTime += dt; }
    public void resetWrongWayTime() { wrongWayTime = 0; }

    // respawn counter
    public void countRespawn(boolean wrongWay) {
        respawnCount++;
        wrongWayRespawn = wrongWay;
    }

    // getters
    public int getNumber() { return number; }
    public int getIndex() { return number - 1; }
    public String getName() { return name; }
    public Vehicle getVehicle() { return vehicle; }
    public boolean isAccelerating() { return accelerating; }
    public boolean isBraking() { return braking; }
    public boolean isTurningLeft() { return turningLeft; }
    public boolean isTurningRight() { return turningRight; }
    public int getLapsCompleted() { return lapsCompleted; }
    public int getNextCheckpointIndex() { return nextCheckpointIndex; }
    public int getLastPassedCheckpointIndex() { return nextCheckpointIndex - 1; }
    public double getOffRoadTime() { return offRoadTime; }
    public double getWrongWayTime() { return wrongWayTime; }
    public double getBestLapTime() { return bestLapTime; }
    public double getFinishTime() { return finishTime; }
    public double getRaceTime() { return raceTime; }
    public boolean isFinished() { return finishTime >= 0; }
    public int getRespawnCount() { return respawnCount; }
    public boolean wasRespawnedForWrongWay() { return wrongWayRespawn; }

    // display name
    public String getDisplayName() {
        return name + " (" + vehicle.getName() + ")";
    }
}
