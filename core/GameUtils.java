package com.racing;

// GameUtils: math and time helpers used by many classes
public final class GameUtils {

    // pixels to km/h
    public static final double PIXELS_TO_KMH = 0.6;

    // no objects
    private GameUtils() { }

    // clamp value
    public static double clamp(double value, double min, double max) {
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }

    // circle touches rectangle
    public static boolean circleIntersectsRect(double cx, double cy, double radius,
                                               double left, double top, double width, double height) {
        double dx = cx - clamp(cx, left, left + width);
        double dy = cy - clamp(cy, top, top + height);
        return dx * dx + dy * dy <= radius * radius;
    }

    // distance to line segment
    public static double distanceToSegment(double px, double py, double ax, double ay, double bx, double by) {
        double abX = bx - ax;
        double abY = by - ay;
        double lengthSquared = abX * abX + abY * abY;
        // segment is one point
        if (lengthSquared == 0) {
            return Math.hypot(px - ax, py - ay);
        }
        // closest point on segment
        double t = clamp(((px - ax) * abX + (py - ay) * abY) / lengthSquared, 0, 1);
        return Math.hypot(px - (ax + t * abX), py - (ay + t * abY));
    }

    // seconds to clock text
    public static String formatTime(double seconds) {
        if (seconds < 0) return "--:--.--";
        int totalHundredths = (int) Math.floor(seconds * 100);
        int minutes = totalHundredths / 6000;
        int secs = (totalHundredths / 100) % 60;
        int hundredths = totalHundredths % 100;
        return String.format("%02d:%02d.%02d", minutes, secs, hundredths);
    }
}
