package graphics.rasterizer;

import transforms.Point3D;

import java.util.Optional;

public final class LineClipper {

    public record ClippedSegment(Point3D start, Point3D end) {}

    public static Optional<ClippedSegment> clip(Point3D start, Point3D end) {
        if (!isInside(start) || !isInside(end)) {
            return Optional.empty();
        }
        return Optional.of(new ClippedSegment(start, end));
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- */

    private static double[] planeDistances(Point3D point) {
        // Right-handed clip volume: -w <= x,y <= w and 0 <= z <= w.
        return new double[] {
            point.getX() + point.getW(),
            point.getW() - point.getX(),
            point.getY() + point.getW(),
            point.getW() - point.getY(),
            point.getZ(),                   //near
            point.getW() - point.getZ()     //far
        };
    }

    private static boolean isInside(Point3D point) {
        // w <=0 by vedlo na neplatne souradce
        if (!Double.isFinite(point.getX()) || !Double.isFinite(point.getY())
            || !Double.isFinite(point.getZ()) || !Double.isFinite(point.getW())
            || point.getW() <= 0.0) {
            return false;
        }

        for (double distance : planeDistances(point)) {
            if (distance < 0.0) {
                return false;
            }
        }
        return true;
    }

}
