package com.racing;

// RaceAudio: plays race sounds when the race state changes
final class RaceAudio {

    // last frame values
    private final int[] impacts = new int[2], respawns = new int[2], laps = new int[2], gates = new int[2];
    private final boolean[] oil = new boolean[2], grass = new boolean[2], braking = new boolean[2];
    private final double[] wrongWayWait = new double[2], reverseWait = new double[2];
    private int countdown = -1;
    private boolean finished, closed;

    // update sounds
    void update(Race race, double dt) {
        if (closed) return;
        // countdown sound
        if (race.getState() == RaceState.COUNTDOWN) {
            int number = (int) Math.ceil(race.getCountdownTimer());
            if (number != countdown) Sound.COUNTDOWN.play();
            countdown = number;
        } else if (countdown != 0) {
            countdown = 0;
            Sound.GO.play();
        }
        // player sounds
        for (Player player : race.getPlayers()) {
            updatePlayer(race, player, dt);
        }
        // finish sound
        if (race.getState() == RaceState.FINISHED && !finished) {
            finished = true;
            Sound.FINISH.play();
        }
    }

    // one player sounds
    private void updatePlayer(Race race, Player player, double dt) {
        int i = player.getIndex();
        Vehicle v = player.getVehicle();
        double pan = (i == 0) ? -0.3 : 0.3;
        boolean driving = race.getState() == RaceState.RACING && !v.isRespawning();

        // crash, respawn, oil, grass
        if (v.getImpactCount() != impacts[i]) crashSound(race, v).play(pan);
        if (player.getRespawnCount() != respawns[i]) Sound.RESPAWN.play(pan);
        if (v.isSliding() && !oil[i]) Sound.OIL.play(pan);
        if (!v.isOnRoad() && !grass[i] && driving) Sound.GRASS.play(pan);

        // brake sound
        boolean brake = player.isBraking() && v.getSpeed() > 55;
        if (brake && !braking[i]) Sound.BRAKE.play(pan);

        // lap and checkpoint
        if (player.getLapsCompleted() > laps[i] && !player.isFinished()) {
            boolean finalLap = player.getLapsCompleted() == race.getTotalLaps() - 1;
            (finalLap ? Sound.FINAL_LAP : Sound.LAP).play(pan);
        } else if (player.getNextCheckpointIndex() > gates[i]) {
            Sound.CHECKPOINT.play(pan);
        }

        // repeating sounds
        wrongWayWait[i] -= dt;
        reverseWait[i] -= dt;
        if (player.getWrongWayTime() > 0 && wrongWayWait[i] <= 0) {
            Sound.WRONG_WAY.play(pan);
            wrongWayWait[i] = 0.8;
        }
        if (v.getSpeed() < -8 && reverseWait[i] <= 0 && driving) {
            Sound.REVERSE.play(pan);
            reverseWait[i] = 1.1;
        }

        // remember frame
        impacts[i] = v.getImpactCount();
        respawns[i] = player.getRespawnCount();
        oil[i] = v.isSliding();
        grass[i] = !v.isOnRoad();
        braking[i] = brake;
        laps[i] = player.getLapsCompleted();
        gates[i] = player.getNextCheckpointIndex();
    }

    // crash sound choice
    private static Sound crashSound(Race race, Vehicle v) {
        // wall check
        Sound crash = Sound.VEHICLE_CRASH;
        double edge = Math.hypot(v.getLength(), v.getWidth() + 6) / 2 + 2;
        if (v.getX() <= edge || v.getY() <= edge || v.getX() >= Track.WIDTH - edge || v.getY() >= Track.HEIGHT - edge) {
            crash = Sound.WALL;
        }
        // nearest obstacle
        double nearest = 75;
        for (TrackObject object : race.getTrack().getTrackObjects()) {
            double distance = Math.hypot(v.getX() - object.getX(), v.getY() - object.getY());
            if (!object.isObstacle() || distance >= nearest) continue;
            nearest = distance;
            String look = object.getLook();
            crash = look.equals(Obstacle.ROCK) ? Sound.ROCK : look.equals(Obstacle.BARREL) ? Sound.BARREL : Sound.CONE;
        }
        return crash;
    }

    // pause sound
    void pause() {
        Sound.stopAll();
        Sound.PAUSE.play();
    }

    // close audio
    void close() {
        closed = true;
        Sound.stopAll();
    }
}
