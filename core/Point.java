package com.racing;

// Point: position and heading on the track
public class Point {

    // fields
    private final double x;
    private final double y;
    private final double heading;

    // position only
    public Point(double x, double y) {
        this(x, y, 0);
    }

    // position and heading
    public Point(double x, double y, double heading) {
        this.x = x;
        this.y = y;
        this.heading = heading;
    }

    // getters
    public double getX() { return x; }
    public double getY() { return y; }
    public double getHeading() { return heading; }

    // move sideways
    public Point shiftedSideways(double distance) {
        double sideAngle = heading + Math.PI / 2;
        return new Point(x + Math.cos(sideAngle) * distance, y + Math.sin(sideAngle) * distance, heading);
    }
}
