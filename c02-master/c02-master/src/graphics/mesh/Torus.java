package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public final class Torus extends Solid {

    private static final int MAJOR_SEGMENTS = 24;
    private static final int MINOR_SEGMENTS = 10;
    private static final double MAJOR_RADIUS = 0.32;
    private static final double MINOR_RADIUS = 0.16;

    public Torus() {
        super(createVertices(), createEdges());
    }

    private static VertexBuffer createVertices() {
        Point3D[] vertices = new Point3D[MAJOR_SEGMENTS * MINOR_SEGMENTS];
        for (int major = 0; major < MAJOR_SEGMENTS; major++) {
            double aroundRing = 2.0 * Math.PI * major / MAJOR_SEGMENTS;
            for (int minor = 0; minor < MINOR_SEGMENTS; minor++) {
                double aroundTube = 2.0 * Math.PI * minor / MINOR_SEGMENTS;
                double ringRadius = MAJOR_RADIUS + MINOR_RADIUS * Math.cos(aroundTube);
                vertices[major * MINOR_SEGMENTS + minor] = new Point3D(
                    MINOR_RADIUS * Math.sin(aroundTube),
                    ringRadius * Math.cos(aroundRing),
                    ringRadius * Math.sin(aroundRing)
                );
            }
        }
        return new VertexBuffer(vertices);
    }

    private static IndexBuffer createEdges() {
        int[] edges = new int[MAJOR_SEGMENTS * MINOR_SEGMENTS * 4];
        int index = 0;

        for (int major = 0; major < MAJOR_SEGMENTS; major++) {
            for (int minor = 0; minor < MINOR_SEGMENTS; minor++) {
                int current = major * MINOR_SEGMENTS + minor;
                int nextMajor = ((major + 1) % MAJOR_SEGMENTS) * MINOR_SEGMENTS + minor;
                int nextMinor = major * MINOR_SEGMENTS + (minor + 1) % MINOR_SEGMENTS;
                edges[index++] = current;
                edges[index++] = nextMajor;
                edges[index++] = current;
                edges[index++] = nextMinor;
            }
        }
        return new IndexBuffer(edges);
    }
}
