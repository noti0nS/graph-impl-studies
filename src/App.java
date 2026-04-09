import Graphs.Graph;
import Graphs.MatrixGraph;
import Models.Edge;

import Exceptions.MaxSizeReachedException;
import Exceptions.VertexAlreadyExistsException;
import Exceptions.VertexNotFoundException;

public class App {
    public static void main(String[] args) throws Exception {
        Graph<String> graph = new MatrixGraph<>(10);

        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");

        graph.addEdge(new Edge<>("A", "B"));
        graph.addEdge(new Edge<>("B", "C"));

        System.out.println("Has A: " + graph.hasVertex("A"));
        System.out.println("Has A-B edge: " + graph.hasEdge(new Edge<>("A", "B")));
        System.out.println("Neighbors of B: " + graph.findNeighbors("B"));

        graph.removeEdge(new Edge<>("A", "B"));
        graph.removeVertex("C");

        System.out.println("Has A-B edge after removal: " + graph.hasEdge(new Edge<>("A", "B")));
        System.out.println("Has C after removal: " + graph.hasVertex("C"));

        try {
            graph.addVertex("A");
        } catch (VertexAlreadyExistsException exception) {
            System.out.println("Duplicate vertex: " + exception.getVertex());
        } catch (MaxSizeReachedException exception) {
            System.out.println("Graph is full");
        }

        try {
            graph.removeVertex("Z");
        } catch (VertexNotFoundException exception) {
            System.out.println("Missing vertex: " + exception.getVertex());
        }
    }
}
