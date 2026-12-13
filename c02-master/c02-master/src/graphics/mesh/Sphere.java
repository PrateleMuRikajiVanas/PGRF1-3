package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public final class Sphere extends Solid {

    public Sphere() {
        this(8, 12);
    }

    public Sphere(int latitudeSegments, int longitudeSegments) {
        if (latitudeSegments < 2 || longitudeSegments < 3) {
            throw new IllegalArgumentException("Invalid sphere segment counts");
        }

        java.util.ArrayList<Point3D> points = new java.util.ArrayList<>();
        java.util.ArrayList<Integer> edgeIndices = new java.util.ArrayList<>();

        points.add(new Point3D(0.0, 0.0, 0.48));
        for (int latitude = 1; latitude < latitudeSegments; latitude++) {
            double phi = Math.PI * latitude / latitudeSegments;
            for (int longitude = 0; longitude < longitudeSegments; longitude++) {
                double theta = 2.0 * Math.PI * longitude / longitudeSegments;
                double radial = 0.48 * Math.sin(phi);
                points.add(new Point3D(
                    radial * Math.cos(theta),
                    radial * Math.sin(theta),
                    0.48 * Math.cos(phi)
                ));
            }
        }
        points.add(new Point3D(0.0, 0.0, -0.48));

        int north = 0;
        int firstRing = 1;
        int south = points.size() - 1;
        for (int longitude = 0; longitude < longitudeSegments; longitude++) {
            edgeIndices.add(north);
            edgeIndices.add(firstRing + longitude);
        }

        for (int latitude = 0; latitude < latitudeSegments - 2; latitude++) {
            int ringStart = firstRing + latitude * longitudeSegments;
            int nextRingStart = ringStart + longitudeSegments;
            for (int longitude = 0; longitude < longitudeSegments; longitude++) {
                int next = (longitude + 1) % longitudeSegments;
                edgeIndices.add(ringStart + longitude);
                edgeIndices.add(ringStart + next);
                edgeIndices.add(ringStart + longitude);
                edgeIndices.add(nextRingStart + longitude);
            }
        }

        int lastRing = firstRing + (latitudeSegments - 2) * longitudeSegments;

        for (int longitude = 0; longitude < longitudeSegments; longitude++) {
            int next = (longitude + 1) % longitudeSegments;
            edgeIndices.add(lastRing + longitude);
            edgeIndices.add(lastRing + next);
            edgeIndices.add(lastRing + longitude);
            edgeIndices.add(south);
        }

        VertexBuffer vertexBuffer = new VertexBuffer(points.toArray(new Point3D[0]));
        int[] indices = edgeIndices.stream().mapToInt(Integer::intValue).toArray();
        super(vertexBuffer, new IndexBuffer(indices));
    }
}
