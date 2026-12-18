package com.racing;

// VehicleCrash: bounce physics when the two cars hit each other
public final class VehicleCrash {

    // crash settings
    private static final double CAR_BOUNCINESS = 0.8;
    private static final double MIN_CRASH_PUSH = 60;

    // private constructor
    private VehicleCrash() {
    }

    // crash resolve
    public static void resolve(Vehicle a, Vehicle b) {
        // ghost while respawning
        if (a.isRespawning() || b.isRespawning()) {
            return;
        }
        // touch check
        double dx = b.getX() - a.getX();
        double dy = b.getY() - a.getY();
        double distance = Math.sqrt(dx * dx + dy * dy);
        double minDistance = a.getCollisionRadius() + b.getCollisionRadius();
        if (distance >= minDistance || distance == 0) {
            return;
        }

        // crash direction
        double nx = dx / distance;
        double ny = dy / distance;

        // separate cars
        double totalMass = a.getMass() + b.getMass();
        double overlap = minDistance - distance;
        double aShare = b.getMass() / totalMass;
        double bShare = a.getMass() / totalMass;
        a.nudge(-nx * overlap * aShare, -ny * overlap * aShare);
        b.nudge(nx * overlap * bShare, ny * overlap * bShare);

        // approach speed
        double approachSpeed = -((b.getVelocityX() - a.getVelocityX()) * nx + (b.getVelocityY() - a.getVelocityY()) * ny);
        if (approachSpeed <= 0) {
            return;
        }

        // bounce push
        double impulse = (1 + CAR_BOUNCINESS) * approachSpeed / (1 / a.getMass() + 1 / b.getMass());
        double pushA = Math.max(MIN_CRASH_PUSH, impulse / a.getMass());
        double pushB = Math.max(MIN_CRASH_PUSH, impulse / b.getMass());
        a.applyKnockback(-nx * pushA, -ny * pushA);
        b.applyKnockback(nx * pushB, ny * pushB);

        // speed loss
        a.reduceSpeed(Math.min(0.6, 0.35 * b.getMass() / a.getMass()));
        b.reduceSpeed(Math.min(0.6, 0.35 * a.getMass() / b.getMass()));
    }
}
