package Exceptions;

public class VertexException extends Exception {
    private final Object vertex;

    public VertexException(Object vertice) {
        super("Vertex error: " + vertice);
        this.vertex = vertice;
    }

    public Object getVertex() {
        return vertex;
    }
}
