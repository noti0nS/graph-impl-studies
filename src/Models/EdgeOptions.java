package Models;

import Exceptions.InvalidWeightException;

public class EdgeOptions {
    private boolean undirected;
    private int weight;

    private EdgeOptions(boolean undirected, int weight) {
        this.undirected = undirected;
        this.weight = weight;
    }

    public static EdgeOptions undirected(int weight) throws InvalidWeightException {
        if (weight < 2) {
            throw new InvalidWeightException();
        }
        return new EdgeOptions(true, weight);
    }

    public static EdgeOptions directed() {
        return new EdgeOptions(false, 1);
    }

    public boolean getUndirected() {
        return undirected;
    }

    public int getWeight() {
        return weight;
    }
}
