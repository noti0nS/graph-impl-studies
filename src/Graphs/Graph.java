package Graphs;

import java.util.List;
import java.util.Optional;

import Exceptions.MaxSizeReachedException;
import Exceptions.VertexAlreadyExistsException;
import Exceptions.VertexNotFoundException;
import Models.Edge;
import Models.EdgeOptions;

public interface Graph<T> {
    public void addVertex(T vertex) throws VertexAlreadyExistsException, MaxSizeReachedException;

    public void removeVertex(T vertex) throws VertexNotFoundException;

    public boolean hasVertex(T vertex);

    public void addEdge(Edge<T> edge, EdgeOptions edgeOptions) throws VertexNotFoundException;

    public void removeEdge(Edge<T> edge, EdgeOptions edgeOptions) throws VertexNotFoundException;

    public boolean hasEdge(Edge<T> edge);

    public List<Edge<T>> findNeighbors(T vertex);

    public boolean isReachable(Edge<T> edge);

    public Optional<Edge<T>> getShortestPath(Edge<T> edge);

    public void display();
}
