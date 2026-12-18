package com.racing;

// Rock: a solid round obstacle that cars bounce off
public class Rock extends Obstacle {

    // bounce settings
    private static final double IMPACT_REBOUND = 0.45;
    private static final double MAX_REBOUND = 70;

    // fields
    private final double radius;

    // constructor
    public Rock(double x, double y, double size) {
        super(ROCK, x, y, size);
        radius = size * 0.45;
    }

    // touch check
    @Override
    public boolean isTouching(Vehicle vehicle) {
        return Math.hypot(vehicle.getX() - getX(), vehicle.getY() - getY())
                < radius + vehicle.getCollisionRadius();
    }

    // rock hit effect
    @Override
    public void applyEffect(Vehicle vehicle) {
        if (vehicle.isRespawning()) return;

        // contact distance
        double dx = vehicle.getX() - getX();
        double dy = vehicle.getY() - getY();
        double distance = Math.hypot(dx, dy);
        double contactDistance = radius + vehicle.getCollisionRadius();
        if (distance >= contactDistance) return;

        // push direction
        double nx = distance > 1e-6 ? dx / distance : -Math.cos(vehicle.getHeading());
        double ny = distance > 1e-6 ? dy / distance : -Math.sin(vehicle.getHeading());
        double approachSpeed = -(vehicle.getVelocityX() * nx + vehicle.getVelocityY() * ny);

        // push car out
        double overlap = contactDistance - distance + 0.01;
        vehicle.nudge(nx * overlap, ny * overlap);

        // hit and bounce
        if (approachSpeed > 1 && vehicle.hitObstacle()) {
            double rebound = Math.min(MAX_REBOUND, approachSpeed * IMPACT_REBOUND / vehicle.getMass());
            vehicle.applyKnockback(nx * rebound, ny * rebound);
            flash();
        }
        // block driving into rock
        vehicle.blockAgainst(nx, ny);
    }
}
