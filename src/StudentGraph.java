import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Class representing a graph of students, which can be used for internship referral or pod formation
 */
public class StudentGraph {

    /**
     * Internal StudentGraph class for edges in the graph
     */
    public static class Edge {
        public UniversityStudent neighbor;
        public int weight;

        /**
         * Constructor
         * @param neighbor other student this edge connects to
         * @param weight desired edge weight
         */
        public Edge(UniversityStudent neighbor, int weight) {
            this.neighbor = neighbor;
            this.weight = weight;
        }

        @Override
        public String toString() {
            return "(" + neighbor.name + ", " + weight + ")";
        }
    }

    private Map<UniversityStudent, List<Edge>> adjacencyList;

    /**
     * Constructor
     * @param students List of UniversityStudents that should be added to the graph
     */
    public StudentGraph(List<UniversityStudent> students) {
        adjacencyList = new HashMap<>();
        for (UniversityStudent s : students) {
            adjacencyList.put(s, new ArrayList<>());
        }

        for (int i = 0; i < students.size(); i++) {
            for (int j = i + 1; j < students.size(); j++) {
                UniversityStudent s1 = students.get(i);
                UniversityStudent s2 = students.get(j);
                int weight = s1.calculateConnectionStrength(s2);
                if(weight > 0) {
                    addEdge(s1, s2, weight);
                }
            }
        }
    }

    /**
     * Adds an edge between two students with a specified weight
     * @param s1 first student
     * @param s2 other student
     * @param weight desired edge weight
     */
    public void addEdge(UniversityStudent s1, UniversityStudent s2, int weight) {
        adjacencyList.get(s1).add(new Edge(s2, weight));
        adjacencyList.get(s2).add(new Edge(s1, weight));
    }

    /**
     * Provides a list of edges going in/out of this student
     * @param s student to find all edges connecting to
     * @return list of all edges connected to s
     */
    public List<Edge> getNeighbors(UniversityStudent s) {
        return adjacencyList.get(s);
    }

    /**
     * Provides a Set of all UniversityStudents in the graph
     * @return all UniversityStudents in the graph
     */
    public Set<UniversityStudent> getAllNodes() {
        return adjacencyList.keySet();
    }

    /**
     * Outputs graph to console by printing all edges
     */
    public void displayGraph() {
        System.out.println("\nStudent Graph:");
        for(UniversityStudent s : adjacencyList.keySet()) {
            System.out.println(s.name + " -> " + adjacencyList.get(s));
        }
    }
}
