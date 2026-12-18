package com.racing;

import java.util.Collections;
import java.util.List;

// Race: runs the countdown, both players and the winner
public class Race {

    // timing constants
    public static final double COUNTDOWN_SECONDS = 3.0;
    public static final double OFF_ROAD_RESPAWN_TIME = 0.5;
    public static final double WRONG_WAY_RESPAWN_TIME = 0.5;
    private static final double GO_MESSAGE_TIME = 0.8;

    // fields
    private final Track track = new Track();
    private final List<Player> players;
    private final int totalLaps;
    private final RaceProgress progress;
    private final RespawnRules respawnRules;

    // race state
    private RaceState state = RaceState.COUNTDOWN;
    private double countdownTimer = COUNTDOWN_SECONDS;
    private double raceTime = 0;
    private Player winner;

    // previous positions
    private final double[] previousX = new double[2], previousY = new double[2];

    // constructor
    public Race(String name1, VehicleType vehicle1, String name2, VehicleType vehicle2, int laps) {
        this.totalLaps = Math.max(1, laps);
        this.progress = new RaceProgress(track, totalLaps);
        this.respawnRules = new RespawnRules(track);
        players = List.of(new Player(1, name1, vehicle1.createVehicle()),
                          new Player(2, name2, vehicle2.createVehicle()));
        // starting grid
        for (Player player : players) {
            player.getVehicle().placeAt(track.getStartPosition(player.getIndex()));
        }
    }

    // game loop step
    public void update(double dt) {
        // object pop animation
        for (TrackObject object : track.getTrackObjects()) {
            object.update(dt);
        }
        // state switch
        switch (state) {
            case COUNTDOWN: updateCountdown(dt); break;
            case RACING:    updateRacing(dt); break;
            case FINISHED:  updateAfterFinish(dt); break;
        }
    }

    // countdown update
    private void updateCountdown(double dt) {
        countdownTimer -= dt;
        if (countdownTimer <= 0) {
            // start racing
            double extraTime = -countdownTimer;
            countdownTimer = 0;
            state = RaceState.RACING;
            if (extraTime > 0) {
                updateRacing(extraTime);
            }
        }
    }

    // racing update
    private void updateRacing(double dt) {
        double frameStartTime = raceTime;
        raceTime += dt;

        // players drive
        for (Player player : players) {
            previousX[player.getIndex()] = player.getVehicle().getX();
            previousY[player.getIndex()] = player.getVehicle().getY();
            updatePlayer(player, dt);
        }

        // vehicle crash
        VehicleCrash.resolve(players.get(0).getVehicle(), players.get(1).getVehicle());

        // borders and checkpoints
        for (Player player : players) {
            Vehicle vehicle = player.getVehicle();
            int i = player.getIndex();
            // keep on screen
            vehicle.keepInside(0, 0, Track.WIDTH, Track.HEIGHT);
            // stuck check
            if (respawnRules.isStuckTooLong(player, players.get(1 - i).getVehicle(), dt)) {
                respawnRules.respawn(player, false);
            }
            // checkpoint and lap check
            if (!vehicle.isRespawning() && track.isOnRoad(previousX[i], previousY[i])
                    && track.isOnRoad(vehicle.getX(), vehicle.getY())) {
                progress.update(player, previousX[i], previousY[i], frameStartTime, dt);
            }
        }

        // winner check
        for (Player player : players) {
            if (player.isFinished() && (winner == null || player.getFinishTime() < winner.getFinishTime())) {
                winner = player;
            }
        }
        if (winner != null) {
            state = RaceState.FINISHED;
            raceTime = winner.getFinishTime();
        }

        // player timers
        for (Player player : players) {
            player.updateTimer(raceTime);
        }
    }

    // after finish update
    private void updateAfterFinish(double dt) {
        for (Player player : players) {
            Vehicle vehicle = player.getVehicle();
            vehicle.update(dt, false, false, false, false, track.isOnRoad(vehicle.getX(), vehicle.getY()));
            vehicle.keepInside(0, 0, Track.WIDTH, Track.HEIGHT);
        }
    }

    // one player update
    private void updatePlayer(Player player, double dt) {
        Vehicle vehicle = player.getVehicle();

        // car move
        boolean onRoad = track.isOnRoad(vehicle.getX(), vehicle.getY());
        vehicle.update(dt, player.isAccelerating(), player.isBraking(),
                player.isTurningLeft(), player.isTurningRight(), onRoad);
        vehicle.keepInside(0, 0, Track.WIDTH, Track.HEIGHT);

        // wrong way check
        if (respawnRules.isDrivingWrongWay(vehicle)) {
            player.addWrongWayTime(dt);
            if (player.getWrongWayTime() >= WRONG_WAY_RESPAWN_TIME - 1e-9) {
                respawnRules.respawn(player, true);
                return;
            }
        } else {
            player.resetWrongWayTime();
        }

        // track object effects
        for (TrackObject object : track.getTrackObjects()) {
            if (object.isTouching(vehicle)) {
                object.applyEffect(vehicle);
            }
        }

        // off road respawn
        if (track.isOnRoad(vehicle.getX(), vehicle.getY()) || vehicle.isRespawning()) {
            player.resetOffRoadTime();
        } else {
            player.addOffRoadTime(dt);
            if (player.getOffRoadTime() >= OFF_ROAD_RESPAWN_TIME - 1e-9) {
                respawnRules.respawn(player, false);
            }
        }
    }

    // countdown text
    public String getCountdownText() {
        if (state == RaceState.COUNTDOWN) return String.valueOf((int) Math.ceil(countdownTimer));
        if (state == RaceState.RACING && raceTime < GO_MESSAGE_TIME) return "GO!";
        return "";
    }

    // getters
    public double getCountdownTimer() { return countdownTimer; }
    public Track getTrack() { return track; }
    public List<Player> getPlayers() { return Collections.unmodifiableList(players); }
    public Player getPlayer(int index) { return players.get(index); }
    public int getTotalLaps() { return totalLaps; }
    public RaceState getState() { return state; }
    public double getRaceTime() { return raceTime; }
    public Player getWinner() { return winner; }
}
