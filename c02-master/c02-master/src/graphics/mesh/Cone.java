package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public final class Cone extends Solid {

    private static final int SEGMENTS = 16;

    public Cone() {
        super(createVertices(), createEdges());
    }

    private static VertexBuffer createVertices() {
        Point3D[] vertices = new Point3D[SEGMENTS + 1];
        vertices[0] = new Point3D(0.0, 0.0, 0.48);
        for (int i = 0; i < SEGMENTS; i++) {
            double angle = 2.0 * Math.PI * i / SEGMENTS;
            vertices[i + 1] = new Point3D(
                0.42 * Math.cos(angle),
                0.42 * Math.sin(angle),
                -0.42
            );
        }
        return new VertexBuffer(vertices);
    }

    private static IndexBuffer createEdges() {
        int[] edges = new int[SEGMENTS * 4];
        for (int i = 0; i < SEGMENTS; i++) {
            int current = i + 1;
            int next = (i + 1) % SEGMENTS + 1;
            edges[i * 4] = current;
            edges[i * 4 + 1] = next;
            edges[i * 4 + 2] = 0;
            edges[i * 4 + 3] = current;
        }
        return new IndexBuffer(edges);
    }
}
