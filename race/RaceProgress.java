package com.racing;

import java.util.List;

// RaceProgress: counts checkpoints and laps for each player
public class RaceProgress {

    // fields
    private final Track track;
    private final int totalLaps;

    // constructor
    public RaceProgress(Track track, int totalLaps) {
        this.track = track;
        this.totalLaps = totalLaps;
    }

    // checkpoint and lap check
    public void update(Player player, double fromX, double fromY, double frameStartTime, double dt) {
        Vehicle vehicle = player.getVehicle();
        List<Checkpoint> checkpoints = track.getCheckpoints();
        int next = player.getNextCheckpointIndex();

        if (next < checkpoints.size()) {
            // next checkpoint
            if (checkpoints.get(next).getForwardCrossingFraction(fromX, fromY, vehicle.getX(), vehicle.getY()) >= 0) {
                player.passCheckpoint();
            }
        } else {
            // finish line
            double fraction = track.getFinishLine().getForwardCrossingFraction(
                    fromX, fromY, vehicle.getX(), vehicle.getY());
            if (fraction >= 0) {
                // lap complete
                double crossingTime = frameStartTime + fraction * dt;
                player.completeLap(crossingTime);
                // race finished
                if (player.getLapsCompleted() >= totalLaps) {
                    player.markFinished(crossingTime);
                }
            }
        }
    }
}
