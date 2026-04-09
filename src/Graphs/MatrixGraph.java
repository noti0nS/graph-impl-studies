package Graphs;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;

import Exceptions.MaxSizeReachedException;
import Exceptions.VertexAlreadyExistsException;
import Exceptions.VertexNotFoundException;
import Models.Edge;
import Models.EdgeOptions;

public class MatrixGraph<T> implements Graph<T> {
    private static final int EMPTY_SLOT = 0;

    private class IndexMapper {
        private Map<T, Integer> fromObjToIndex;
        private Map<Integer, T> fromIndexToObj;

        public IndexMapper() {
            fromObjToIndex = new HashMap<>();
            fromIndexToObj = new HashMap<>();
        }

        public Optional<Integer> getIndex(T value) {
            return Optional.ofNullable(fromObjToIndex.getOrDefault(value, null));
        }

        public Optional<T> getValue(int index) {
            return Optional.ofNullable(fromIndexToObj.getOrDefault(index, null));
        }

        public void add(int index, T value) {
            fromIndexToObj.putIfAbsent(index, value);
            fromObjToIndex.putIfAbsent(value, index);
        }

        public void remove(int index) {
            T value = fromIndexToObj.get(index);
            fromIndexToObj.remove(index);
            fromObjToIndex.remove(value);
        }

        public void remove(T value) {
            int index = fromObjToIndex.get(value);
            fromIndexToObj.remove(index);
            fromObjToIndex.remove(value);
        }

        public boolean contains(T value) {
            return fromObjToIndex.containsKey(value);
        }

        public boolean contains(int index) {
            return fromIndexToObj.containsKey(index);
        }
    }

    private int size;

    private IndexMapper indexMapper;

    private int[][] matrix;
    private PriorityQueue<Integer> removedSlots;
    private int index;

    public MatrixGraph(int size) {
        this.size = size;
        removedSlots = new PriorityQueue<>();
        indexMapper = new IndexMapper();
        matrix = new int[size][size];
    }

    @Override
    public void addVertex(T vertex) throws VertexAlreadyExistsException, MaxSizeReachedException {
        if (indexMapper.contains(vertex)) {
            throw new VertexAlreadyExistsException(vertex);
        }
        if (index >= size && removedSlots.isEmpty()) {
            throw new MaxSizeReachedException();
        }
        var idx = getNextIndex();
        indexMapper.add(idx, vertex);
    }

    private int getNextIndex() {
        var idx = removedSlots.poll();
        if (idx != null) {
            return idx;
        }
        idx = index;
        index++;
        return idx;
    }

    @Override
    public void removeVertex(T vertex) throws VertexNotFoundException {
        var vertexSlot = indexMapper.getIndex(vertex);
        if (vertexSlot.isEmpty()) {
            throw new VertexNotFoundException(vertex);
        }
        var vertexSlotValue = vertexSlot.get();
        for (int i = 0; i < size; i++) {
            matrix[i][vertexSlotValue] = EMPTY_SLOT;
            matrix[vertexSlotValue][i] = EMPTY_SLOT;
        }
        indexMapper.remove(vertex);
        removedSlots.add(vertexSlotValue);
    }

    @Override
    public boolean hasVertex(T vertex) {
        return indexMapper.contains(vertex);
    }

    @Override
    public void addEdge(Edge<T> edge, EdgeOptions edgeOptions) throws VertexNotFoundException {
        var vertexSrcSlot = indexMapper.getIndex(edge.src());
        if (vertexSrcSlot.isEmpty()) {
            throw new VertexNotFoundException(edge.src());
        }
        var vertexDestSlot = indexMapper.getIndex(edge.dest());
        if (vertexDestSlot.isEmpty()) {
            throw new VertexNotFoundException(edge.dest());
        }
        if (edgeOptions.getUndirected()) {
            matrix[vertexSrcSlot.get()][vertexDestSlot.get()] = 1;
            matrix[vertexDestSlot.get()][vertexSrcSlot.get()] = 1;
        } else {
            matrix[vertexSrcSlot.get()][vertexDestSlot.get()] = edgeOptions.getWeight();
        }
    }

    @Override
    public void removeEdge(Edge<T> edge, EdgeOptions edgeOptions) throws VertexNotFoundException {
        var vertexSrcSlot = indexMapper.getIndex(edge.src());
        if (vertexSrcSlot.isEmpty()) {
            throw new VertexNotFoundException(edge.src());
        }
        var vertexDestSlot = indexMapper.getIndex(edge.dest());
        if (vertexDestSlot.isEmpty()) {
            throw new VertexNotFoundException(edge.dest());
        }
        if (edgeOptions.getUndirected()) {
            matrix[vertexSrcSlot.get()][vertexDestSlot.get()] = EMPTY_SLOT;
            matrix[vertexDestSlot.get()][vertexSrcSlot.get()] = EMPTY_SLOT;
        } else {
            matrix[vertexSrcSlot.get()][vertexDestSlot.get()] = EMPTY_SLOT;
        }
    }

    @Override
    public boolean hasEdge(Edge<T> edge) {
        var vertexSrcSlot = indexMapper.getIndex(edge.src());
        if (vertexSrcSlot.isEmpty()) {
            return false;
        }
        var vertexDestSlot = indexMapper.getIndex(edge.dest());
        if (vertexDestSlot.isEmpty()) {
            return false;
        }
        return matrix[vertexSrcSlot.get()][vertexDestSlot.get()] != EMPTY_SLOT;
    }

    @Override
    public List<Edge<T>> findNeighbors(T vertex) {
        List<Edge<T>> neighbors = new ArrayList<>();
        var vertexSlot = indexMapper.getIndex(vertex);
        if (vertexSlot.isEmpty()) {
            return neighbors;
        }
        var vertexSlotValue = vertexSlot.get();
        for (int i = 0; i < size; i++) {
            if (vertexSlotValue != i && matrix[vertexSlotValue][i] != EMPTY_SLOT) {
                neighbors.add(new Edge<>(vertex, indexMapper.getValue(i).get()));
            }
        }
        return neighbors;
    }

    @Override
    public Optional<Edge<T>> getShortestPath(Edge<T> edge) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public boolean isReachable(Edge<T> edge) {
        // TODO Auto-generated method stub
        return false;
    }

    @Override
    public void display() {
        // TODO Auto-generated method stub
    }

}
