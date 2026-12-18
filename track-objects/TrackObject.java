package com.racing;

// TrackObject: base class for anything on the road that affects a car
public abstract class TrackObject {

    // pop animation time
    private static final double FLASH_TIME = 0.35;

    // fields
    private final double x, y;
    private final double width, height;
    private double flashTimer;

    // constructor
    protected TrackObject(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    // effect on car
    public abstract void applyEffect(Vehicle vehicle);

    // obstacle check
    public boolean isObstacle() { return false; }

    // picture and sound name
    public abstract String getLook();

    // drawing angle
    public double getDirection() { return 0; }

    // touch check
    public boolean isTouching(Vehicle vehicle) {
        return GameUtils.circleIntersectsRect(vehicle.getX(), vehicle.getY(), vehicle.getCollisionRadius(),
                getLeft(), getTop(), width, height);
    }

    // pop timer update
    public void update(double dt) {
        flashTimer = Math.max(0, flashTimer - dt);
    }

    // start pop animation
    protected void flash() {
        flashTimer = FLASH_TIME;
    }

    // getters
    public double getFlashAmount() { return flashTimer / FLASH_TIME; }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public double getLeft() { return x - width / 2; }
    public double getTop() { return y - height / 2; }
}
