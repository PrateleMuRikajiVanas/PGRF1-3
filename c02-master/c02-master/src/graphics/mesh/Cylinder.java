package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public final class Cylinder extends Solid {

    public Cylinder() {
        VertexBuffer vertices = new VertexBuffer(
            new Point3D(0.42, -0.42, 0.0),
            new Point3D(0.21, -0.42, 0.364),
            new Point3D(-0.21, -0.42, 0.364),
            new Point3D(-0.42, -0.42, 0.0),
            new Point3D(-0.21, -0.42, -0.364),
            new Point3D(0.21, -0.42, -0.364),
            new Point3D(0.42, 0.42, 0.0),
            new Point3D(0.21, 0.42, 0.364),
            new Point3D(-0.21, 0.42, 0.364),
            new Point3D(-0.42, 0.42, 0.0),
            new Point3D(-0.21, 0.42, -0.364),
            new Point3D(0.21, 0.42, -0.364)
        );

        IndexBuffer edges = new IndexBuffer();

        int[] bottom = new int[12];
        int[] top = new int[12];
        for (int i = 0; i < 6; i++) {
            bottom[i * 2] = i;
            bottom[i * 2 + 1] = (i + 1) % 6;
            top[i * 2] = i + 6;
            top[i * 2 + 1] = 6 + ((i + 1) % 6);
        }

        int[] vertical = new int[12];
        for (int i = 0; i < 6; i++) {
            vertical[i * 2] = i;
            vertical[i * 2 + 1] = i + 6;
        }
        int[] indices = new int[36];
        System.arraycopy(bottom, 0, indices, 0, 12);
        System.arraycopy(top, 0, indices, 12, 12);
        System.arraycopy(vertical, 0, indices, 24, 12);
        super(vertices, new IndexBuffer(indices));
    }
}
