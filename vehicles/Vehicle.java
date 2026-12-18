package com.racing;

// Vehicle: base class of every vehicle (speed, position, heading)
public abstract class Vehicle {

    // respawn freeze time
    public static final double RESPAWN_FREEZE_TIME = 1.0;

    // boost and crash push
    private static final double BOOST_KICK = 35;
    private static final double KNOCKBACK_DECAY = 5;

    // fixed specs
    private final VehicleType type;
    private final double maxSpeed;
    private final double acceleration;
    private final double handling;
    private final double mass;
    private final double length;
    private final double width;

    // movement state
    private double x, y;
    private double heading;
    private double speed;
    private double knockbackX, knockbackY;
    private boolean onRoad = true;

    // effect timers
    private final VehicleEffects effects = new VehicleEffects();

    // create vehicle
    protected Vehicle(VehicleType type, double maxSpeed, double acceleration, double handling,
                      double mass, double length, double width) {
        this.type = type;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.handling = GameUtils.clamp(handling, 0, 1);
        this.mass = mass;
        this.length = length;
        this.width = width;
    }

    // crash reaction per type
    protected abstract void onCollision();

    // special effect text
    public abstract String getSpecialEffect();

    // car move (every frame)
    public void update(double dt, boolean gas, boolean brake, boolean left, boolean right, boolean onRoad) {
        // timers count down
        effects.countDown(dt);

        this.onRoad = onRoad;
        // frozen after respawn
        if (isRespawning()) {
            speed = 0;
            knockbackX = 0;
            knockbackY = 0;
            return;
        }

        // control lost on oil or spin
        boolean controlled = !isSliding() && !isSpinning();
        // spin ends when almost stopped
        if (isSpinning() && Math.abs(speed) < 12) {
            effects.stopSpin();
            controlled = !isSliding();
        }

        // speed then steering
        speed = VehiclePhysics.nextSpeed(speed, dt, gas, brake, controlled, isSliding(),
                maxSpeed, acceleration, isBoosting(), this.onRoad);
        updateHeading(dt, left, right, controlled);

        // move forward and crash push
        x += Math.cos(heading) * speed * dt + knockbackX * dt;
        y += Math.sin(heading) * speed * dt + knockbackY * dt;
        double fade = Math.max(0, 1 - KNOCKBACK_DECAY * dt);
        knockbackX *= fade;
        knockbackY *= fade;
    }

    // car steering
    private void updateHeading(double dt, boolean left, boolean right, boolean controlled) {
        // spinning rotation
        if (isSpinning()) {
            heading = VehiclePhysics.spinHeading(heading, speed, effects.getSpinDirection(), dt);
            return;
        }
        // no steering on oil
        if (!controlled) {
            return;
        }
        // normal steering
        heading = VehiclePhysics.steerHeading(heading, speed, handling, left, right, dt);
    }

    // crash with obstacle
    public boolean hitObstacle() {
        if (effects.isObstacleCooldownActive() || isRespawning()) return false;
        effects.startObstacleHit();
        onCollision();
        effects.countImpact();
        return true;
    }

    // boost start
    public void activateBoost(double seconds) {
        if (isRespawning()) return;
        if (!isBoosting() && speed >= 0) speed += BOOST_KICK;
        effects.startBoost(seconds);
    }

    // oil slide start
    public void startSliding(double seconds) {
        if (!isRespawning()) effects.startSlide(seconds);
    }

    // spin start
    protected void startSpin(double seconds) {
        effects.startSpin(seconds);
    }

    // speed loss
    public void reduceSpeed(double fraction) {
        speed *= 1 - GameUtils.clamp(fraction, 0, 1);
    }

    // crash push
    public void applyKnockback(double pushX, double pushY) {
        knockbackX += pushX;
        knockbackY += pushY;
        if (!isCrashFlashing()) effects.countImpact();
        effects.startCrashFlash();
    }

    // block against solid
    public void blockAgainst(double nx, double ny) {
        double into = (Math.cos(heading) * nx + Math.sin(heading) * ny) * Math.signum(speed);
        if (into < 0) speed *= Math.sqrt(Math.max(0, 1 - into * into));
        double normal = knockbackX * nx + knockbackY * ny;
        if (normal < 0) {
            knockbackX -= normal * nx;
            knockbackY -= normal * ny;
        }
        if (Math.abs(speed) < 12) effects.stopSpin();
    }

    // separate overlap
    public void nudge(double dx, double dy) {
        x += dx;
        y += dy;
    }

    // keep inside screen
    public boolean keepInside(double minX, double minY, double maxX, double maxY) {
        double speedBefore = Math.abs(speed);
        double r = Math.hypot(length, width + 6) / 2;
        boolean touched = false;
        // border push back
        if (x < minX + r) { x = minX + r; touched = true; }
        if (x > maxX - r) { x = maxX - r; touched = true; }
        if (y < minY + r) { y = minY + r; touched = true; }
        if (y > maxY - r) { y = maxY - r; touched = true; }
        if (touched) {
            speed = 0;
            knockbackX = 0;
            knockbackY = 0;
            // wall crash
            if (speedBefore > 25 && !isCrashFlashing()) {
                effects.countImpact();
                effects.startCrashFlash();
            }
        }
        return touched;
    }

    // place at start
    public void placeAt(Point point) {
        x = point.getX();
        y = point.getY();
        heading = point.getHeading();
        speed = 0;
        knockbackX = 0;
        knockbackY = 0;
        onRoad = true;
        effects.clear();
    }

    // respawn frozen
    public void respawn(Point point) {
        placeAt(point);
        effects.startRespawnFreeze(RESPAWN_FREEZE_TIME);
    }

    // getters
    public VehicleType getType() { return type; }
    public String getName() { return type.toString(); }
    public double getMaxSpeed() { return maxSpeed; }
    public double getAcceleration() { return acceleration; }
    public double getHandling() { return handling; }
    public double getMass() { return mass; }
    public double getLength() { return length; }
    public double getWidth() { return width; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getHeading() { return heading; }
    public double getSpeed() { return speed; }
    public boolean isOnRoad() { return onRoad; }
    public int getImpactCount() { return effects.getImpactCount(); }

    // current top speed
    public double getCurrentMaxSpeed() {
        return VehiclePhysics.currentMaxSpeed(maxSpeed, isBoosting(), onRoad);
    }

    // current acceleration
    public double getCurrentAcceleration() {
        return VehiclePhysics.currentAcceleration(acceleration, isBoosting());
    }

    // turn rate
    public double getTurnRate() {
        return VehiclePhysics.turnRate(handling);
    }

    // collision radius
    public double getCollisionRadius() { return width / 2 + (length - width) / 4; }

    // real velocity
    public double getVelocityX() { return Math.cos(heading) * speed + knockbackX; }
    public double getVelocityY() { return Math.sin(heading) * speed + knockbackY; }

    // oil wobble
    public double getVisualWobble() { return effects.getVisualWobble(); }

    // effect states
    public boolean isBoosting() { return effects.isBoosting(); }
    public boolean isSliding() { return effects.isSliding(); }
    public boolean isSpinning() { return effects.isSpinning(); }
    public boolean isRespawning() { return effects.isRespawning(); }
    public boolean isCrashFlashing() { return effects.isCrashFlashing(); }
}
