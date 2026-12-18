package com.racing;

// RespawnRules: wrong way and stuck checks, and the respawn itself
public class RespawnRules {

    // stuck time
    private static final double STUCK_RESPAWN_TIME = 1.0;

    // fields
    private final Track track;

    // stuck tracking
    private final double[] stuckX = new double[2], stuckY = new double[2], stuckTime = new double[2];
    private final boolean[] stuckTracking = new boolean[2];

    // constructor
    public RespawnRules(Track track) {
        this.track = track;
    }

    // wrong way check
    public boolean isDrivingWrongWay(Vehicle vehicle) {
        if (vehicle.getSpeed() < 1 || vehicle.isRespawning() || vehicle.isSliding() || vehicle.isSpinning()
                || !track.isOnRoad(vehicle.getX(), vehicle.getY())) {
            return false;
        }
        double forward = track.getForwardHeading(vehicle.getX(), vehicle.getY());
        return Math.cos(vehicle.getHeading() - forward) < -0.15;
    }

    // respawn at checkpoint
    public void respawn(Player player, boolean wrongWay) {
        Point point = track.getRespawnPoint(player.getLastPassedCheckpointIndex(), player.getIndex());
        player.getVehicle().respawn(point);
        player.resetOffRoadTime();
        player.resetWrongWayTime();
        stopStuckTracking(player.getIndex());
        player.countRespawn(wrongWay);
    }

    // stuck check
    public boolean isStuckTooLong(Player player, Vehicle rival, double dt) {
        Vehicle vehicle = player.getVehicle();
        int i = player.getIndex();
        if (vehicle.isRespawning() || !isNearBarrier(vehicle, rival)) {
            stopStuckTracking(i);
            return false;
        }
        // restart measuring
        if (!stuckTracking[i] || Math.hypot(vehicle.getX() - stuckX[i], vehicle.getY() - stuckY[i]) > 9) {
            stuckX[i] = vehicle.getX();
            stuckY[i] = vehicle.getY();
            stuckTracking[i] = true;
            stuckTime[i] = 0;
        }
        // stuck timer
        stuckTime[i] += dt;
        return stuckTime[i] >= STUCK_RESPAWN_TIME - 1e-9;
    }

    // stop stuck tracking
    public void stopStuckTracking(int i) {
        stuckTracking[i] = false;
        stuckTime[i] = 0;
    }

    // near barrier check
    private boolean isNearBarrier(Vehicle v, Vehicle rival) {
        // obstacles
        for (TrackObject object : track.getTrackObjects()) {
            if (!object.isObstacle()) continue;
            double dx = Math.max(0, Math.abs(v.getX() - object.getX()) - object.getWidth() / 2);
            double dy = Math.max(0, Math.abs(v.getY() - object.getY()) - object.getHeight() / 2);
            if (Math.hypot(dx, dy) <= v.getCollisionRadius() + 7) return true;
        }
        // screen edge
        double edge = Math.hypot(v.getLength(), v.getWidth() + 6) / 2 + 2;
        if (v.getX() <= edge || v.getY() <= edge
                || v.getX() >= Track.WIDTH - edge || v.getY() >= Track.HEIGHT - edge) return true;
        // rival car
        return !rival.isRespawning() && Math.hypot(v.getX() - rival.getX(), v.getY() - rival.getY())
                <= v.getCollisionRadius() + rival.getCollisionRadius() + 3;
    }
}
