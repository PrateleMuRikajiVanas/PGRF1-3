package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Cubic;
import transforms.Mat4;
import transforms.Point3D;

public class Curve extends Solid {

    private static final int SEGMENTS = 100;

    protected Curve(Cubic cubic){
        super(
                new VertexBuffer(getVertices(cubic)),
                new IndexBuffer(getIndices())
                );
    }

    public Curve(Mat4 mat4, Point3D[] points){
        this(new Cubic(mat4, points));
    }

    public static int[] getIndices(){
        int[] indices = new int[SEGMENTS*2];
        for(int i = 0; i < SEGMENTS; i++){
            indices[i*2] = i;
            indices[i*2+1] = i+1;
        }
        return indices;
    }

    public static Point3D[] getVertices(Cubic cubic){
        Point3D[] vertices = new Point3D[SEGMENTS+1];
        for(int i = 0; i <= SEGMENTS; i++){
            vertices[i] = cubic.compute((double) i /SEGMENTS);
        }
        return vertices;
    }

    public static Curve coons(){
        return new Curve(
                Cubic.COONS,
                new Point3D[]{
                        new Point3D(0,-5.1,0),//pocatecni
                        new Point3D(0,-1,-0.5),//ridici A
                        new Point3D(0,1,0.5),//ridici B
                        new Point3D(0,3.6,-2),//koncovy
                }
        );
    }

}
