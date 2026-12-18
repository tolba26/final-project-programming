package com.racing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Track: road shape, checkpoints and track objects
public class Track {

    // area and road size
    public static final double WIDTH = 1440;
    public static final double HEIGHT = 800;
    public static final double ROAD_WIDTH = 160;

    // bend and gate sizes
    private static final double CORNER_RADIUS = 110;
    private static final int CORNER_STEPS = 12;
    private static final double GATE_THICKNESS = 24;

    // directions
    private static final double EAST = 0, SOUTH = Math.PI / 2, WEST = Math.PI, NORTH = -Math.PI / 2;

    // track data
    private final List<Point> centerLine = new ArrayList<>();
    private final List<Checkpoint> checkpoints = new ArrayList<>();
    private final List<TrackObject> trackObjects = new ArrayList<>();
    private final List<Point> startPositions = List.of(new Point(285, 105, EAST), new Point(285, 165, EAST));
    private final Checkpoint finishLine = new Checkpoint(-1, 370, 135, 12, ROAD_WIDTH, new Point(370, 135, EAST));

    // build track
    public Track() {
        buildRoad();
        buildCheckpoints();
        buildTrackObjects();
    }

    // build road
    private void buildRoad() {
        // road corners
        Point[] corners = {
                new Point(150, 135), new Point(1290, 135),
                new Point(1290, 665), new Point(920, 665),
                new Point(920, 410), new Point(530, 410),
                new Point(530, 665), new Point(150, 665)
        };
        for (int i = 0; i < corners.length; i++) {
            Point previous = corners[(i + corners.length - 1) % corners.length];
            Point corner = corners[i];
            Point next = corners[(i + 1) % corners.length];

            // bend start and end
            Point entry = towards(corner, previous, CORNER_RADIUS);
            Point exit = towards(corner, next, CORNER_RADIUS);
            double centerX = entry.getX() + exit.getX() - corner.getX();
            double centerY = entry.getY() + exit.getY() - corner.getY();
            double startAngle = Math.atan2(entry.getY() - centerY, entry.getX() - centerX);

            // turn direction
            double turn = (corner.getX() - previous.getX()) * (next.getY() - corner.getY())
                    - (corner.getY() - previous.getY()) * (next.getX() - corner.getX());
            double sweep = Math.copySign(Math.PI / 2, turn);

            // bend points
            for (int step = 0; step <= CORNER_STEPS; step++) {
                double angle = startAngle + sweep * step / CORNER_STEPS;
                centerLine.add(new Point(centerX + Math.cos(angle) * CORNER_RADIUS,
                        centerY + Math.sin(angle) * CORNER_RADIUS));
            }
        }
    }

    // point towards target
    private static Point towards(Point from, Point to, double distance) {
        double length = Math.hypot(to.getX() - from.getX(), to.getY() - from.getY());
        return new Point(from.getX() + (to.getX() - from.getX()) * distance / length,
                from.getY() + (to.getY() - from.getY()) * distance / length);
    }

    // build checkpoints
    private void buildCheckpoints() {
        addGate(0, 1000, 135, true, EAST);
        addGate(1, 1290, 420, false, SOUTH);
        addGate(2, 920, 535, false, NORTH);
        addGate(3, 530, 535, false, SOUTH);
        addGate(4, 150, 420, false, NORTH);
    }

    // add one gate
    private void addGate(int index, double x, double y, boolean roadIsHorizontal, double heading) {
        double width = roadIsHorizontal ? GATE_THICKNESS : ROAD_WIDTH;
        double height = roadIsHorizontal ? ROAD_WIDTH : GATE_THICKNESS;
        checkpoints.add(new Checkpoint(index, x, y, width, height, new Point(x, y, heading)));
    }

    // build track objects
    private void buildTrackObjects() {
        // top straight
        trackObjects.add(new Boost(560, 135, 58, 34, EAST));
        trackObjects.add(new OilSpill(800, 110, 44, 32));
        trackObjects.add(new Obstacle(Obstacle.CONE, 930, 165, 22));
        // right side
        trackObjects.add(new Boost(1320, 300, 34, 58, SOUTH));
        trackObjects.add(new Obstacle(Obstacle.BARREL, 1255, 490, 26));
        // bottom right
        trackObjects.add(new Rock(1100, 690, 38));
        // up into middle
        trackObjects.add(new Obstacle(Obstacle.CONE, 950, 535, 22));
        // middle
        trackObjects.add(new Boost(735, 435, 58, 34, WEST));
        trackObjects.add(new Obstacle(Obstacle.CONE, 655, 380, 22));
        // back down
        trackObjects.add(new Obstacle(Obstacle.BARREL, 560, 570, 26));
        // bottom left
        trackObjects.add(new Rock(350, 635, 38));
        trackObjects.add(new Obstacle(Obstacle.CONE, 250, 690, 22));
        // left side
        trackObjects.add(new OilSpill(120, 550, 34, 50));
        trackObjects.add(new Obstacle(Obstacle.BARREL, 180, 360, 26));
        trackObjects.add(new Boost(120, 265, 34, 58, NORTH));
    }

    // distance to road line
    public double distanceToCenterLine(double x, double y) {
        double best = Double.MAX_VALUE;
        for (int i = 0; i < centerLine.size(); i++) {
            Point a = centerLine.get(i);
            Point b = centerLine.get((i + 1) % centerLine.size());
            best = Math.min(best, GameUtils.distanceToSegment(x, y, a.getX(), a.getY(), b.getX(), b.getY()));
        }
        return best;
    }

    // on road check
    public boolean isOnRoad(double x, double y) {
        return distanceToCenterLine(x, y) <= ROAD_WIDTH / 2;
    }

    // correct driving direction
    public double getForwardHeading(double x, double y) {
        double bestDistance = Double.MAX_VALUE;
        double heading = 0;
        for (int i = 0; i < centerLine.size(); i++) {
            Point a = centerLine.get(i);
            Point b = centerLine.get((i + 1) % centerLine.size());
            double distance = GameUtils.distanceToSegment(x, y, a.getX(), a.getY(), b.getX(), b.getY());
            if (distance < bestDistance) {
                bestDistance = distance;
                heading = Math.atan2(b.getY() - a.getY(), b.getX() - a.getX());
            }
        }
        return heading;
    }

    // respawn place
    public Point getRespawnPoint(int lastCheckpointIndex, int playerIndex) {
        if (lastCheckpointIndex < 0 || lastCheckpointIndex >= checkpoints.size()) {
            return getStartPosition(playerIndex);
        }
        Point center = checkpoints.get(lastCheckpointIndex).getRespawnPoint();
        return center.shiftedSideways(playerIndex == 0 ? -20 : 20);
    }

    // start position
    public Point getStartPosition(int playerIndex) {
        return startPositions.get(playerIndex);
    }

    // getters
    public List<Point> getCenterLine() { return Collections.unmodifiableList(centerLine); }
    public List<Checkpoint> getCheckpoints() { return Collections.unmodifiableList(checkpoints); }
    public List<TrackObject> getTrackObjects() { return Collections.unmodifiableList(trackObjects); }
    public List<Point> getStartPositions() { return startPositions; }
    public Checkpoint getFinishLine() { return finishLine; }
}
