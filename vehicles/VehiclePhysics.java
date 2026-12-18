package com.racing;

// VehiclePhysics: driving math for speed and steering
public final class VehiclePhysics {

    // driving numbers
    private static final double BRAKE_POWER = 320;
    private static final double FRICTION = 140;
    private static final double OIL_FRICTION = 25;
    private static final double GRASS_SPEED_FACTOR = 0.45;
    private static final double BOOST_FACTOR = 1.25;
    private static final double OVERSPEED_SLOWDOWN = 380;
    private static final double MIN_TURN_RATE = 2.0;
    private static final double MAX_TURN_RATE = 4.4;
    private static final double FULL_STEERING_SPEED = 120;
    private static final double SPIN_RATE = 3.2;

    // no objects
    private VehiclePhysics() {
    }

    // current top speed
    public static double currentMaxSpeed(double maxSpeed, boolean boosting, boolean onRoad) {
        double top = maxSpeed;
        if (boosting) top = top * BOOST_FACTOR;
        if (!onRoad) top = top * GRASS_SPEED_FACTOR;
        return top;
    }

    // current acceleration
    public static double currentAcceleration(double acceleration, boolean boosting) {
        return boosting ? acceleration * BOOST_FACTOR : acceleration;
    }

    // turn rate
    public static double turnRate(double handling) {
        return MIN_TURN_RATE + handling * (MAX_TURN_RATE - MIN_TURN_RATE);
    }

    // car speed change
    public static double nextSpeed(double speed, double dt, boolean gas, boolean brake, boolean controlled,
                                   boolean sliding, double maxSpeed, double acceleration,
                                   boolean boosting, boolean onRoad) {
        // brake then reverse
        if (controlled && brake) {
            speed = speed > 0 ? Math.max(0, speed - BRAKE_POWER * dt)
                    : Math.max(-maxSpeed * 0.35, speed - acceleration * 0.65 * dt);
        } else if (controlled && gas) {
            // gas
            speed = speed < 0 ? Math.min(0, speed + BRAKE_POWER * dt)
                    : speed + currentAcceleration(acceleration, boosting) * dt;
        } else {
            // friction
            double friction = sliding ? OIL_FRICTION : FRICTION;
            speed = moveTowardsZero(speed, friction * dt);
        }

        // top speed limit
        double topSpeed = currentMaxSpeed(maxSpeed, boosting, onRoad);
        if (speed > topSpeed) {
            speed = Math.max(topSpeed, speed - OVERSPEED_SLOWDOWN * dt);
        }
        speed = Math.max(-topSpeed * 0.35, speed);
        return speed;
    }

    // spin rotation
    public static double spinHeading(double heading, double speed, int spinDirection, double dt) {
        return normalizeAngle(heading
                + SPIN_RATE * spinDirection * Math.min(1, Math.abs(speed) / 80) * dt);
    }

    // car steering
    public static double steerHeading(double heading, double speed, double handling,
                                      boolean left, boolean right, double dt) {
        // steer direction
        int steer = 0;
        if (left) steer = steer - 1;
        if (right) steer = steer + 1;
        // nothing to turn
        if (steer == 0 || Math.abs(speed) < 1) {
            return heading;
        }
        // turn by speed
        double speedFactor = Math.min(1.0, Math.abs(speed) / FULL_STEERING_SPEED);
        return normalizeAngle(heading + steer * turnRate(handling) * speedFactor * Math.signum(speed) * dt);
    }

    // move value to zero
    private static double moveTowardsZero(double value, double amount) {
        if (value > 0) return Math.max(0, value - amount);
        if (value < 0) return Math.min(0, value + amount);
        return 0;
    }

    // angle wrap
    private static double normalizeAngle(double angle) {
        while (angle > Math.PI) angle -= 2 * Math.PI;
        while (angle < -Math.PI) angle += 2 * Math.PI;
        return angle;
    }
}
