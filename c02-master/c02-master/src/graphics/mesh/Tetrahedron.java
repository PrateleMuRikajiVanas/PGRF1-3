package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public final class Tetrahedron extends Solid {

    public Tetrahedron() {
        super(
            new VertexBuffer(
                new Point3D(0.0, 0.55, 0.0),
                new Point3D(-0.48, -0.35, -0.38),
                new Point3D(0.48, -0.35, -0.38),
                new Point3D(0.0, -0.35, 0.48)
            ),
            new IndexBuffer(
                0, 1, 0, 2, 0, 3,
                1, 2, 2, 3, 3, 1
            )
        );
    }
}
