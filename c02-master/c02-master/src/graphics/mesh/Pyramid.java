package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public final class Pyramid extends Solid {

    public Pyramid() {
        super(
            new VertexBuffer(
                new Point3D(-0.42, -0.42, -0.35),
                new Point3D(0.42, -0.42, -0.35),
                new Point3D(0.42, 0.42, -0.35),
                new Point3D(-0.42, 0.42, -0.35),
                new Point3D(0.0, 0.0, 0.52)
            ),
            new IndexBuffer(
                0, 1, 1, 2, 2, 3, 3, 0,
                0, 4, 1, 4, 2, 4, 3, 4
            )
        );
    }
}
