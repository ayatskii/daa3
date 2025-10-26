import java.util.*;
import java.io.*;
import com.google.gson.*;

/**
 * Edge class representing a weighted edge with string node IDs
 */
class Edge implements Comparable<Edge> {
    String from;
    String to;
    double weight;

    public Edge(String from, String to, double weight) {
        this.from = from;
        this.to = to;
        this.weight = weight;
    }

    @Override
    public int compareTo(Edge other) {
        return Double.compare(this.weight, other.weight);
    }

    @Override
    public String toString() {
        return String.format("Edge(%s -> %s, weight=%.2f)", from, to, weight);
    }
}

/**
 * DisjointSet (Union-Find) data structure with string keys
 * Uses path compression and union by rank for optimization
 */
class DisjointSet {
    private Map<String, String> parent;
    private Map<String, Integer> rank;
    private int operations;

    public DisjointSet(List<String> vertices) {
        parent = new HashMap<>();
        rank = new HashMap<>();
        operations = 0;

        for (String vertex : vertices) {
            parent.put(vertex, vertex);
            rank.put(vertex, 0);
        }
    }

    /**
     * Find operation with path compression
     * Time Complexity: O(α(n)) ≈ O(1) amortized
     */
    public String find(String item) {
        operations++;
        if (!parent.get(item).equals(item)) {
            parent.put(item, find(parent.get(item)));
        }
        return parent.get(item);
    }

    /**
     * Union operation with union by rank
     * Time Complexity: O(α(n)) ≈ O(1) amortized
     */
    public void union(String x, String y) {
        operations++;
        String xRoot = find(x);
        String yRoot = find(y);

        if (xRoot.equals(yRoot)) return;

        // Union by rank: attach smaller rank tree under root of higher rank tree
        if (rank.get(xRoot) < rank.get(yRoot)) {
            parent.put(xRoot, yRoot);
        } else if (rank.get(xRoot) > rank.get(yRoot)) {
            parent.put(yRoot, xRoot);
        } else {
            parent.put(yRoot, xRoot);
            rank.put(xRoot, rank.get(xRoot) + 1);
        }
    }

    public int getOperations() {
        return operations;
    }
}

/**
 * Graph class representing a transportation network with string node IDs
 */
class Graph {
    private int id;
    private Map<String, List<Edge>> adjacencyList;
    private List<Edge> edges;
    private Set<String> vertices;

    public Graph(int id) {
        this.id = id;
        adjacencyList = new HashMap<>();
        edges = new ArrayList<>();
        vertices = new HashSet<>();
    }

    public int getId() {
        return id;
    }

    /**
     * Add an undirected edge to the graph
     */
    public void addEdge(String from, String to, double weight) {
        // Add to adjacency list for Prim's algorithm
        adjacencyList.putIfAbsent(from, new ArrayList<>());
        adjacencyList.putIfAbsent(to, new ArrayList<>());

        adjacencyList.get(from).add(new Edge(from, to, weight));
        adjacencyList.get(to).add(new Edge(to, from, weight));

        // Add to edge list for Kruskal's algorithm
        edges.add(new Edge(from, to, weight));

        // Track vertices
        vertices.add(from);
        vertices.add(to);
    }

    /**
     * Prim's Algorithm implementation using Priority Queue
     * Time Complexity: O((V + E) log V)
     * Space Complexity: O(V + E)
     */
    public MSTResult primMST() {
        if (vertices.isEmpty()) {
            return new MSTResult(new ArrayList<>(), 0.0, 0);
        }

        List<Edge> mstEdges = new ArrayList<>();
        double totalCost = 0.0;
        int operations = 0;

        // Start from the first vertex (lexicographically smallest)
        String startVertex = vertices.stream().min(String::compareTo).get();
        Set<String> visited = new HashSet<>();
        visited.add(startVertex);

        // Priority queue for edges (min-heap based on weight)
        PriorityQueue<Edge> pq = new PriorityQueue<>();

        // Add all edges from start vertex
        for (Edge edge : adjacencyList.get(startVertex)) {
            pq.offer(edge);
            operations++;
        }

        // Continue until MST is complete (V-1 edges)
        while (!pq.isEmpty() && mstEdges.size() < vertices.size() - 1) {
            Edge currentEdge = pq.poll();
            operations++;

            // Skip if destination vertex already in MST
            if (visited.contains(currentEdge.to)) {
                continue;
            }

            // Add edge to MST
            mstEdges.add(currentEdge);
            totalCost += currentEdge.weight;
            visited.add(currentEdge.to);

            // Add all edges from newly added vertex
            for (Edge edge : adjacencyList.get(currentEdge.to)) {
                operations++;
                if (!visited.contains(edge.to)) {
                    pq.offer(edge);
                    operations++;
                }
            }
        }

        return new MSTResult(mstEdges, totalCost, operations);
    }

    /**
     * Kruskal's Algorithm implementation using Disjoint Set
     * Time Complexity: O(E log E)
     * Space Complexity: O(V + E)
     */
    public MSTResult kruskalMST() {
        if (vertices.isEmpty()) {
            return new MSTResult(new ArrayList<>(), 0.0, 0);
        }

        List<Edge> mstEdges = new ArrayList<>();
        double totalCost = 0.0;
        int operations = 0;

        // Sort edges by weight in ascending order
        List<Edge> sortedEdges = new ArrayList<>(edges);
        Collections.sort(sortedEdges);
        operations += edges.size();  // Count sorting operations

        // Initialize disjoint set with each vertex in its own set
        DisjointSet ds = new DisjointSet(new ArrayList<>(vertices));

        // Process edges in sorted order
        for (Edge edge : sortedEdges) {
            operations++;

            // Check if adding edge creates a cycle
            if (!ds.find(edge.from).equals(ds.find(edge.to))) {
                mstEdges.add(edge);
                totalCost += edge.weight;
                ds.union(edge.from, edge.to);

                // Stop when MST has V-1 edges
                if (mstEdges.size() == vertices.size() - 1) {
                    break;
                }
            }
        }

        // Add Union-Find operations to total
        operations += ds.getOperations();
        return new MSTResult(mstEdges, totalCost, operations);
    }

    public int getVertexCount() {
        return vertices.size();
    }

    public int getEdgeCount() {
        return edges.size();
    }
}

/**
 * Data class to hold MST algorithm results
 */
class MSTResult {
    List<Edge> edges;
    double totalCost;
    int operations;
    double executionTimeMs;

    public MSTResult(List<Edge> edges, double totalCost, int operations) {
        this.edges = edges;
        this.totalCost = totalCost;
        this.operations = operations;
        this.executionTimeMs = 0.0;
    }

    public void setExecutionTime(double timeMs) {
        this.executionTimeMs = timeMs;
    }
}
