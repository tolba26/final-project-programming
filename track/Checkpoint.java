package com.racing;

// Checkpoint: invisible gate across the road
public class Checkpoint {

    // fields
    private final int index;
    private final double x, y;
    private final double width, height;
    private final Point respawnPoint;

    // create gate
    public Checkpoint(int index, double x, double y, double width, double height, Point respawnPoint) {
        this.index = index;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.respawnPoint = respawnPoint;
    }

    // forward crossing check
    public double getForwardCrossingFraction(double fromX, double fromY, double toX, double toY) {
        // side of gate before and after
        double nx = Math.cos(respawnPoint.getHeading());
        double ny = Math.sin(respawnPoint.getHeading());
        double before = (fromX - x) * nx + (fromY - y) * ny;
        double after = (toX - x) * nx + (toY - y) * ny;
        // not crossed forward
        if (before >= 0 || after < 0) {
            return -1;
        }
        // crossing point
        double t = -before / (after - before);
        double crossX = fromX + (toX - fromX) * t;
        double crossY = fromY + (toY - fromY) * t;
        // inside gate width
        double sideways = -(crossX - x) * ny + (crossY - y) * nx;
        double halfSpan = (Math.abs(ny) * width + Math.abs(nx) * height) / 2;
        return Math.abs(sideways) <= halfSpan ? t : -1;
    }

    // getters
    public int getIndex() { return index; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public double getLeft() { return x - width / 2; }
    public double getTop() { return y - height / 2; }
    public Point getRespawnPoint() { return respawnPoint; }
}
