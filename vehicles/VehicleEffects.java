package com.racing;

// VehicleEffects: timers for boost, oil, spin, respawn, crash flash
public class VehicleEffects {

    // timing constants
    private static final double OBSTACLE_COOLDOWN = 0.8;
    private static final double CRASH_FLASH_TIME = 0.3;

    // effect timers
    private double boostTimer, slideTimer, spinTimer, obstacleCooldown, respawnTimer, crashFlashTimer;
    private int spinDirection = 1;
    private double wobbleClock;
    private int impactCount;

    // timers count down
    public void countDown(double dt) {
        boostTimer = countDownTimer(boostTimer, dt);
        slideTimer = countDownTimer(slideTimer, dt);
        spinTimer = countDownTimer(spinTimer, dt);
        obstacleCooldown = countDownTimer(obstacleCooldown, dt);
        respawnTimer = countDownTimer(respawnTimer, dt);
        crashFlashTimer = countDownTimer(crashFlashTimer, dt);
        wobbleClock += dt;
    }

    // one timer down
    private static double countDownTimer(double timer, double dt) {
        return Math.max(0, timer - dt);
    }

    // effect state checks
    public boolean isBoosting() { return boostTimer > 0; }
    public boolean isSliding() { return slideTimer > 0; }
    public boolean isSpinning() { return spinTimer > 0; }
    public boolean isRespawning() { return respawnTimer > 0; }
    public boolean isCrashFlashing() { return crashFlashTimer > 0; }

    // obstacle cooldown check
    public boolean isObstacleCooldownActive() { return obstacleCooldown > 0; }

    // impact count
    public int getImpactCount() { return impactCount; }

    // oil wobble
    public double getVisualWobble() { return isSliding() ? Math.sin(wobbleClock * 18) * 0.35 : 0; }

    // spin direction
    public int getSpinDirection() { return spinDirection; }

    // boost start
    public void startBoost(double seconds) {
        boostTimer = Math.max(boostTimer, seconds);
    }

    // oil slide start
    public void startSlide(double seconds) {
        slideTimer = Math.max(slideTimer, seconds);
    }

    // spin start
    public void startSpin(double seconds) {
        if (spinTimer <= 0) spinDirection = Math.random() < 0.5 ? 1 : -1;
        spinTimer = Math.max(spinTimer, seconds);
    }

    // spin stop
    public void stopSpin() {
        spinTimer = 0;
    }

    // respawn freeze start
    public void startRespawnFreeze(double seconds) {
        respawnTimer = seconds;
    }

    // obstacle hit start
    public void startObstacleHit() {
        obstacleCooldown = OBSTACLE_COOLDOWN;
        crashFlashTimer = CRASH_FLASH_TIME;
    }

    // crash flash start
    public void startCrashFlash() {
        crashFlashTimer = CRASH_FLASH_TIME;
    }

    // count crash
    public void countImpact() {
        impactCount++;
    }

    // clear all timers
    public void clear() {
        boostTimer = 0;
        slideTimer = 0;
        spinTimer = 0;
        obstacleCooldown = 0;
        respawnTimer = 0;
        crashFlashTimer = 0;
    }
}
