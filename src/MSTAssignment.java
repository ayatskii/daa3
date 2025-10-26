import java.io.*;
import java.util.*;
import com.google.gson.*;

/**
 * Main class for MST Assignment with support for multiple graphs
 * Processes multiple graphs from JSON input and generates unified output
 */
public class MSTAssignment {

    /**
     * Load multiple graphs from JSON file
     * Format: {"graphs": [{"id": 1, "nodes": [...], "edges": [...]}, ...]}
     */
    public static List<Graph> loadGraphsFromJson(String filename) throws IOException {
        List<Graph> graphs = new ArrayList<>();
        Gson gson = new Gson();

        JsonObject rootObject = gson.fromJson(new FileReader(filename), JsonObject.class);
        JsonArray graphsArray = rootObject.getAsJsonArray("graphs");

        for (JsonElement graphElement : graphsArray) {
            JsonObject graphObj = graphElement.getAsJsonObject();
            int id = graphObj.get("id").getAsInt();

            Graph graph = new Graph(id);

            // Load edges from JSON
            JsonArray edgesArray = graphObj.getAsJsonArray("edges");
            for (JsonElement edgeElement : edgesArray) {
                JsonObject edgeObj = edgeElement.getAsJsonObject();
                String from = edgeObj.get("from").getAsString();
                String to = edgeObj.get("to").getAsString();
                double weight = edgeObj.get("weight").getAsDouble();
                graph.addEdge(from, to, weight);
            }

            graphs.add(graph);
        }

        return graphs;
    }

    /**
     * Save results to JSON file in the unified format
     * Format: {"results": [{"graph_id": ..., "input_stats": {...}, "prim": {...}, "kruskal": {...}}, ...]}
     */
    public static void saveResultsToJson(List<GraphResult> results, String filename) throws IOException {
        JsonObject rootObject = new JsonObject();
        JsonArray resultsArray = new JsonArray();

        for (GraphResult result : results) {
            JsonObject resultObj = new JsonObject();
            resultObj.addProperty("graph_id", result.graphId);

            // Add input statistics
            JsonObject inputStats = new JsonObject();
            inputStats.addProperty("vertices", result.numVertices);
            inputStats.addProperty("edges", result.numEdges);
            resultObj.add("input_stats", inputStats);

            // Add Prim's algorithm results
            JsonObject primObj = new JsonObject();
            JsonArray primEdges = new JsonArray();
            for (Edge edge : result.primResult.edges) {
                JsonObject edgeObj = new JsonObject();
                edgeObj.addProperty("from", edge.from);
                edgeObj.addProperty("to", edge.to);
                edgeObj.addProperty("weight", edge.weight);
                primEdges.add(edgeObj);
            }
            primObj.add("mst_edges", primEdges);
            primObj.addProperty("total_cost", (int)result.primResult.totalCost);
            primObj.addProperty("operations_count", result.primResult.operations);
            primObj.addProperty("execution_time_ms",
                    Math.round(result.primResult.executionTimeMs * 100.0) / 100.0);
            resultObj.add("prim", primObj);

            // Add Kruskal's algorithm results
            JsonObject kruskalObj = new JsonObject();
            JsonArray kruskalEdges = new JsonArray();
            for (Edge edge : result.kruskalResult.edges) {
                JsonObject edgeObj = new JsonObject();
                edgeObj.addProperty("from", edge.from);
                edgeObj.addProperty("to", edge.to);
                edgeObj.addProperty("weight", edge.weight);
                kruskalEdges.add(edgeObj);
            }
            kruskalObj.add("mst_edges", kruskalEdges);
            kruskalObj.addProperty("total_cost", (int)result.kruskalResult.totalCost);
            kruskalObj.addProperty("operations_count", result.kruskalResult.operations);
            kruskalObj.addProperty("execution_time_ms",
                    Math.round(result.kruskalResult.executionTimeMs * 100.0) / 100.0);
            resultObj.add("kruskal", kruskalObj);

            resultsArray.add(resultObj);
        }

        rootObject.add("results", resultsArray);

        // Write to file with pretty printing
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (FileWriter writer = new FileWriter(filename)) {
            gson.toJson(rootObject, writer);
        }
    }

    /**
     * Create sample input JSON file with two example graphs
     */
    public static void createSampleInput(String filename) throws IOException {
        JsonObject rootObject = new JsonObject();
        JsonArray graphsArray = new JsonArray();

        // Graph 1: 5 nodes, 7 edges
        JsonObject graph1 = new JsonObject();
        graph1.addProperty("id", 1);

        JsonArray nodes1 = new JsonArray();
        nodes1.add("A");
        nodes1.add("B");
        nodes1.add("C");
        nodes1.add("D");
        nodes1.add("E");
        graph1.add("nodes", nodes1);

        JsonArray edges1 = new JsonArray();
        edges1.add(createEdgeJson("A", "B", 4));
        edges1.add(createEdgeJson("A", "C", 3));
        edges1.add(createEdgeJson("B", "C", 2));
        edges1.add(createEdgeJson("B", "D", 5));
        edges1.add(createEdgeJson("C", "D", 7));
        edges1.add(createEdgeJson("C", "E", 8));
        edges1.add(createEdgeJson("D", "E", 6));
        graph1.add("edges", edges1);

        graphsArray.add(graph1);

        // Graph 2: 4 nodes, 5 edges
        JsonObject graph2 = new JsonObject();
        graph2.addProperty("id", 2);

        JsonArray nodes2 = new JsonArray();
        nodes2.add("A");
        nodes2.add("B");
        nodes2.add("C");
        nodes2.add("D");
        graph2.add("nodes", nodes2);

        JsonArray edges2 = new JsonArray();
        edges2.add(createEdgeJson("A", "B", 1));
        edges2.add(createEdgeJson("A", "C", 4));
        edges2.add(createEdgeJson("B", "C", 2));
        edges2.add(createEdgeJson("C", "D", 3));
        edges2.add(createEdgeJson("B", "D", 5));
        graph2.add("edges", edges2);

        graphsArray.add(graph2);

        rootObject.add("graphs", graphsArray);

        // Write to file
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (FileWriter writer = new FileWriter(filename)) {
            gson.toJson(rootObject, writer);
        }
    }

    /**
     * Helper method to create edge JSON object
     */
    private static JsonObject createEdgeJson(String from, String to, int weight) {
        JsonObject edge = new JsonObject();
        edge.addProperty("from", from);
        edge.addProperty("to", to);
        edge.addProperty("weight", weight);
        return edge;
    }

    /**
     * Print separator line for console output
     */
    private static void printSeparator(char ch, int length) {
        for (int i = 0; i < length; i++) {
            System.out.print(ch);
        }
        System.out.println();
    }

    /**
     * Main method - Entry point of the program
     */
    public static void main(String[] args) {
        try {
            String inputFile = "input_example.json";

            // Create sample input if file doesn't exist
            File file = new File(inputFile);
            if (!file.exists()) {
                System.out.println("Creating sample input file: " + inputFile);
                createSampleInput(inputFile);
            }

            // Load graphs from JSON
            List<Graph> graphs = loadGraphsFromJson(inputFile);
            List<GraphResult> allResults = new ArrayList<>();

            // Print header
            printSeparator('=', 70);
            System.out.println("MINIMUM SPANNING TREE - CITY TRANSPORTATION NETWORK ANALYSIS");
            printSeparator('=', 70);
            System.out.println("Processing " + graphs.size() + " graph(s)...\n");

            // Process each graph
            for (Graph graph : graphs) {
                int graphId = graph.getId();
                int numVertices = graph.getVertexCount();
                int numEdges = graph.getEdgeCount();

                // Print graph header
                printSeparator('=', 70);
                System.out.println("GRAPH #" + graphId);
                printSeparator('=', 70);
                System.out.println("Vertices: " + numVertices);
                System.out.println("Edges: " + numEdges);
                System.out.println();

                // Run Prim's Algorithm
                printSeparator('-', 70);
                System.out.println("PRIM'S ALGORITHM");
                printSeparator('-', 70);

                long primStartTime = System.nanoTime();
                MSTResult primResult = graph.primMST();
                long primEndTime = System.nanoTime();
                primResult.setExecutionTime((primEndTime - primStartTime) / 1_000_000.0);

                System.out.printf("Total cost: %.0f\n", primResult.totalCost);
                System.out.println("Operations: " + primResult.operations);
                System.out.printf("Execution time: %.2f ms\n", primResult.executionTimeMs);
                System.out.println("MST Edges:");
                for (Edge edge : primResult.edges) {
                    System.out.printf("  %s -> %s: Cost %.0f\n",
                            edge.from, edge.to, edge.weight);
                }

                // Run Kruskal's Algorithm
                System.out.println();
                printSeparator('-', 70);
                System.out.println("KRUSKAL'S ALGORITHM");
                printSeparator('-', 70);

                long kruskalStartTime = System.nanoTime();
                MSTResult kruskalResult = graph.kruskalMST();
                long kruskalEndTime = System.nanoTime();
                kruskalResult.setExecutionTime((kruskalEndTime - kruskalStartTime) / 1_000_000.0);

                System.out.printf("Total cost: %.0f\n", kruskalResult.totalCost);
                System.out.println("Operations: " + kruskalResult.operations);
                System.out.printf("Execution time: %.2f ms\n", kruskalResult.executionTimeMs);
                System.out.println("MST Edges:");
                for (Edge edge : kruskalResult.edges) {
                    System.out.printf("  %s -> %s: Cost %.0f\n",
                            edge.from, edge.to, edge.weight);
                }

                // Print comparison
                System.out.println();
                printSeparator('-', 70);
                System.out.println("COMPARISON FOR GRAPH #" + graphId);
                printSeparator('-', 70);

                boolean costMatch = Math.abs(primResult.totalCost - kruskalResult.totalCost) < 0.001;
                System.out.println("Total MST Cost Match: " + costMatch);
                System.out.println("Prim's Operations: " + primResult.operations);
                System.out.println("Kruskal's Operations: " + kruskalResult.operations);
                System.out.printf("Prim's Time: %.2f ms\n", primResult.executionTimeMs);
                System.out.printf("Kruskal's Time: %.2f ms\n", kruskalResult.executionTimeMs);

                if (primResult.executionTimeMs < kruskalResult.executionTimeMs) {
                    double diff = kruskalResult.executionTimeMs - primResult.executionTimeMs;
                    System.out.printf("Prim's algorithm was faster by %.2f ms\n", diff);
                } else {
                    double diff = primResult.executionTimeMs - kruskalResult.executionTimeMs;
                    System.out.printf("Kruskal's algorithm was faster by %.2f ms\n", diff);
                }

                System.out.println();

                // Store results for output file
                allResults.add(new GraphResult(graphId, numVertices, numEdges,
                        primResult, kruskalResult));
            }

            // Save all results to output file
            saveResultsToJson(allResults, "output_results.json");

            // Print summary
            printSeparator('=', 70);
            System.out.println("SUMMARY");
            printSeparator('=', 70);
            System.out.println("Processed " + graphs.size() + " graph(s) successfully");
            System.out.println("Results saved to output_results.json");

        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

/**
 * Helper class to store results for each graph
 */
class GraphResult {
    int graphId;
    int numVertices;
    int numEdges;
    MSTResult primResult;
    MSTResult kruskalResult;

    public GraphResult(int graphId, int numVertices, int numEdges,
                       MSTResult primResult, MSTResult kruskalResult) {
        this.graphId = graphId;
        this.numVertices = numVertices;
        this.numEdges = numEdges;
        this.primResult = primResult;
        this.kruskalResult = kruskalResult;
    }
}
