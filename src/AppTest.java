import java.util.List;

import Exceptions.InvalidWeightException;
import Exceptions.MaxSizeReachedException;
import Exceptions.VertexAlreadyExistsException;
import Exceptions.VertexNotFoundException;
import Graphs.Graph;
import Graphs.MatrixGraph;
import Models.Edge;
import Models.EdgeOptions;

public class AppTest {
    public static void main(String[] args) throws Exception {
        run("adds vertices and checks membership", AppTest::addsVerticesAndChecksMembership);
        run("prevents duplicate vertices", AppTest::preventsDuplicateVertices);
        run("rejects inserts beyond max size", AppTest::rejectsInsertsBeyondMaxSize);
        run("adds and removes directed edges", AppTest::addsAndRemovesDirectedEdges);
        run("adds and removes undirected edges", AppTest::addsAndRemovesUndirectedEdges);
        run("finds outgoing neighbors", AppTest::findsOutgoingNeighbors);
        run("removes edges when a vertex is removed", AppTest::removesEdgesWhenVertexIsRemoved);
        run("reuses removed vertex slots", AppTest::reusesRemovedVertexSlots);
        run("throws when an edge references an unknown vertex", AppTest::throwsWhenAddingEdgeWithUnknownVertex);
        run("throws when removing an unknown vertex", AppTest::throwsWhenRemovingUnknownVertex);
        run("validates undirected edge weight", AppTest::validatesUndirectedEdgeWeight);

        System.out.println("All tests passed.");
    }

    private static void addsVerticesAndChecksMembership() throws Exception {
        Graph<String> graph = new MatrixGraph<>(3);

        graph.addVertex("A");
        graph.addVertex("B");

        assertTrue(graph.hasVertex("A"), "vertex A should exist");
        assertTrue(graph.hasVertex("B"), "vertex B should exist");
        assertFalse(graph.hasVertex("C"), "vertex C should not exist");
    }

    private static void preventsDuplicateVertices() throws Exception {
        Graph<String> graph = new MatrixGraph<>(2);
        graph.addVertex("A");

        expectThrows(VertexAlreadyExistsException.class, () -> graph.addVertex("A"));
    }

    private static void rejectsInsertsBeyondMaxSize() throws Exception {
        Graph<String> graph = new MatrixGraph<>(1);
        graph.addVertex("A");

        expectThrows(MaxSizeReachedException.class, () -> graph.addVertex("B"));
    }

    private static void addsAndRemovesDirectedEdges() throws Exception {
        Graph<String> graph = new MatrixGraph<>(2);
        graph.addVertex("A");
        graph.addVertex("B");

        Edge<String> edge = new Edge<>("A", "B");
        graph.addEdge(edge, EdgeOptions.directed());

        assertTrue(graph.hasEdge(edge), "A -> B should exist");
        assertFalse(graph.hasEdge(new Edge<>("B", "A")), "B -> A should not exist");

        graph.removeEdge(edge, EdgeOptions.directed());

        assertFalse(graph.hasEdge(edge), "A -> B should be removed");
    }

    private static void addsAndRemovesUndirectedEdges() throws Exception {
        Graph<String> graph = new MatrixGraph<>(2);
        graph.addVertex("A");
        graph.addVertex("B");

        Edge<String> edge = new Edge<>("A", "B");
        EdgeOptions undirected = EdgeOptions.undirected(3);
        graph.addEdge(edge, undirected);

        assertTrue(graph.hasEdge(edge), "A -> B should exist for an undirected edge");
        assertTrue(graph.hasEdge(new Edge<>("B", "A")), "B -> A should exist for an undirected edge");

        graph.removeEdge(edge, undirected);

        assertFalse(graph.hasEdge(edge), "A -> B should be removed");
        assertFalse(graph.hasEdge(new Edge<>("B", "A")), "B -> A should be removed");
    }

    private static void findsOutgoingNeighbors() throws Exception {
        Graph<String> graph = new MatrixGraph<>(3);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");

        graph.addEdge(new Edge<>("A", "B"), EdgeOptions.directed());
        graph.addEdge(new Edge<>("A", "C"), EdgeOptions.directed());

        List<Edge<String>> neighbors = graph.findNeighbors("A");

        assertEquals(2, neighbors.size(), "A should have two outgoing neighbors");
        assertTrue(neighbors.contains(new Edge<>("A", "B")), "A should connect to B");
        assertTrue(neighbors.contains(new Edge<>("A", "C")), "A should connect to C");
        assertEquals(0, graph.findNeighbors("Z").size(), "missing vertices should return an empty neighbor list");
    }

    private static void removesEdgesWhenVertexIsRemoved() throws Exception {
        Graph<String> graph = new MatrixGraph<>(3);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");

        graph.addEdge(new Edge<>("A", "B"), EdgeOptions.directed());
        graph.addEdge(new Edge<>("B", "C"), EdgeOptions.directed());

        graph.removeVertex("B");

        assertFalse(graph.hasVertex("B"), "vertex B should be removed");
        assertFalse(graph.hasEdge(new Edge<>("A", "B")), "edges targeting B should be removed");
        assertFalse(graph.hasEdge(new Edge<>("B", "C")), "edges sourced from B should be removed");
    }

    private static void reusesRemovedVertexSlots() throws Exception {
        Graph<String> graph = new MatrixGraph<>(2);
        graph.addVertex("A");
        graph.addVertex("B");
        graph.removeVertex("A");

        graph.addVertex("C");

        assertTrue(graph.hasVertex("C"), "graph should reuse a removed slot");
    }

    private static void throwsWhenAddingEdgeWithUnknownVertex() throws Exception {
        Graph<String> graph = new MatrixGraph<>(2);
        graph.addVertex("A");

        expectThrows(VertexNotFoundException.class,
                () -> graph.addEdge(new Edge<>("A", "B"), EdgeOptions.directed()));
    }

    private static void throwsWhenRemovingUnknownVertex() throws Exception {
        Graph<String> graph = new MatrixGraph<>(1);

        expectThrows(VertexNotFoundException.class, () -> graph.removeVertex("Z"));
    }

    private static void validatesUndirectedEdgeWeight() {
        expectThrows(InvalidWeightException.class, () -> EdgeOptions.undirected(0));
    }

    private static void run(String name, CheckedRunnable test) throws Exception {
        try {
            test.run();
            System.out.println("[PASS] " + name);
        } catch (Throwable throwable) {
            System.out.println("[FAIL] " + name);
            throw throwable;
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertFalse(boolean condition, String message) {
        assertTrue(!condition, message);
    }

    private static void assertEquals(int expected, int actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + " Expected: " + expected + ", actual: " + actual);
        }
    }

    private static <T extends Throwable> void expectThrows(Class<T> expectedType, CheckedRunnable action) {
        try {
            action.run();
        } catch (Throwable throwable) {
            if (expectedType.isInstance(throwable)) {
                return;
            }
            throw new AssertionError(
                    "Expected " + expectedType.getSimpleName() + ", but got " + throwable.getClass().getSimpleName(),
                    throwable);
        }
        throw new AssertionError("Expected " + expectedType.getSimpleName() + " to be thrown");
    }

    @FunctionalInterface
    private interface CheckedRunnable {
        void run() throws Exception;
    }
}
