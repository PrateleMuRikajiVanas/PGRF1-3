package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Mat4;
import transforms.Mat4Identity;

public abstract class Solid {

    private final IndexBuffer indexBuffer;
    private final VertexBuffer vertexBuffer;
    private Mat4 modelMatrix;

    protected Solid(VertexBuffer vertexBuffer, IndexBuffer indexBuffer) {
        if (vertexBuffer == null || indexBuffer == null) {
            throw new IllegalArgumentException("Solid buffers must not be null");
        }
        if (indexBuffer.size() % 2 != 0) {
            throw new IllegalArgumentException("Edge index count must be divisible by two");
        }

        for (int i = 0; i < indexBuffer.size(); i++) {
            int vertexIndex = indexBuffer.get(i);
            if (vertexIndex < 0 || vertexIndex >= vertexBuffer.size()) {
                throw new IllegalArgumentException("Vertex index out of range: " + vertexIndex);
            }
        }

        this.vertexBuffer = vertexBuffer;
        this.indexBuffer = indexBuffer;
        this.modelMatrix = new Mat4Identity();
    }

    public IndexBuffer getIndexBuffer() {
        return indexBuffer;
    }

    public VertexBuffer getVertexBuffer() {
        return vertexBuffer;
    }

    public Mat4 getModelMatrix() {
        return modelMatrix;
    }

    public void setModelMatrix(Mat4 modelMatrix) {
        if (modelMatrix == null) {
            throw new IllegalArgumentException("Model matrix must not be null");
        }
        this.modelMatrix = modelMatrix;
    }

    public void applyModelTransform(Mat4 transform) {
        if (transform == null) {
            throw new IllegalArgumentException("Transform matrix must not be null");
        }
        modelMatrix = transform.mul(modelMatrix);
    }

    public void resetModelMatrix() {
        modelMatrix = new Mat4Identity();
    }

}
